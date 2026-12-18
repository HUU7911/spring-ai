package com.huumod.ai.identity.service;

import com.huumod.ai.constant.RoleDefine;
import com.huumod.ai.identity.dto.request.*;
import com.huumod.ai.identity.dto.response.AuthenticationResponse;
import com.huumod.ai.identity.dto.response.IntrospectResponse;
import com.huumod.ai.identity.dto.response.OutboundUserResponse;
import com.huumod.ai.identity.entity.InvalidateToken;
import com.huumod.ai.identity.entity.Role;
import com.huumod.ai.identity.entity.User;
import com.huumod.ai.exception.AppException;
import com.huumod.ai.exception.ErrorCode;
import com.huumod.ai.identity.repository.InvalidateTokenRepository;
import com.huumod.ai.identity.repository.RoleRepository;
import com.huumod.ai.identity.repository.UserRepository;
import com.huumod.ai.identity.repository.httpclient.OutboundIdentityClient;
import com.huumod.ai.identity.repository.httpclient.OutboundUserClient;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AuthenticationService {

    private final UserRepository userRepository;
    private final InvalidateTokenRepository invalidateTokenRepository;
    private final OutboundIdentityClient outboundIdentityClient;
    private final OutboundUserClient outboundUserClient;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${jwt.signerKey}")
    String SIGNER_KEY;

    @Value("${jwt.valid-duration}")
    int VALID_DURATION;

    @Value("${jwt.refreshable-duration}")
    int REFRESHABLE_DURATION;

    @Value("${app.config.client-id}")
    String CLIENT_ID;

    @Value("${app.config.client-secret}")
    String CLIENT_SECRET;

    @Value("${app.config.redirect-url}")
    String REDIRECT_URL;

    @NonFinal
    static final String GRANT_TYPE = "authorization_code";

    public IntrospectResponse introspect(IntrospectRequest request) {
        String token = request.getToken();

        boolean valid = true;

        try {
            verifyToken(token, false);
        }catch (AppException | JOSEException | ParseException e) {
            valid = false;
        }

        return IntrospectResponse.builder()
                .valid(valid)
                .build();
    }

    public AuthenticationResponse authenticate(AuthenticationRequest request) {
        var user = (request.getUsername().contains("@"))
                ? userRepository.findByEmail(request.getUsername())
                    .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTS))
                : userRepository.findByUsername(request.getUsername())
                    .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTS));

        boolean authenticated = passwordEncoder.matches(request.getPassword(), user.getPassword());

        if (!authenticated) {
            throw new AppException(ErrorCode.USER_NOT_EXISTS);
        }

        var token = generateToken(user);

        return AuthenticationResponse.builder()
                .token(token)
                .authenticated(true)
                .build();
    }

    public AuthenticationResponse outboundAuthenticate(String code) {
        var response = outboundIdentityClient.token(ExchangeTokenRequest.builder()
                .code(code)
                .clientId(CLIENT_ID)
                .clientSecret(CLIENT_SECRET)
                .redirectUri(REDIRECT_URL)
                .grantType(GRANT_TYPE)
                .build());

        var userInfo = outboundUserClient.getUserInfo("json", response.getAccessToken());

        var user = userRepository.findByEmail(userInfo.getEmail()).orElse(null);

        if (Objects.isNull(user)) {
            user = toUser(userInfo);
        }

        String token = generateToken(user);

        return AuthenticationResponse.builder()
                .token(token)
                .authenticated(true)
                .build();
    }

    private User toUser(OutboundUserResponse response) {
        Set<Role> roles = new HashSet<>();
        roleRepository.findById(RoleDefine.USER.name()).ifPresent(roles::add);
        return userRepository.save(User.builder()
                        .id(response.getId())
                        .username(response.getName())
                        .password(passwordEncoder.encode(response.getName()))
                        .firstName(response.getGivenName())
                        .lastName(response.getFamilyName())
                        .email(response.getEmail())
                        .roles(roles)
                .build());
    }
    
    private SignedJWT verifyToken(String token, boolean isRefresh)
            throws JOSEException, ParseException {

        JWSVerifier verifier = new MACVerifier(SIGNER_KEY.getBytes(StandardCharsets.UTF_8));

        SignedJWT signedJWT = SignedJWT.parse(token);

        JWTClaimsSet claims = signedJWT.getJWTClaimsSet();

        if (!signedJWT.verify(verifier)) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        Date expiryTime = isRefresh
                ? new Date(claims.getIssueTime().toInstant()
                    .plus(REFRESHABLE_DURATION, ChronoUnit.SECONDS)
                    .toEpochMilli())
                : claims.getExpirationTime();

        if (expiryTime == null || !expiryTime.after(new Date())) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        if (!"huumod.com".equals(claims.getIssuer())) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        if (claims.getJWTID() == null
                || invalidateTokenRepository.existsById(claims.getJWTID())) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        return signedJWT;
    }

    public void logout(LogoutRequest request) {
        try {
            var sigToken = verifyToken(request.getToken(), true);

            String jti = sigToken.getJWTClaimsSet().getJWTID();
            Date expiryTime = sigToken.getJWTClaimsSet().getExpirationTime();

            InvalidateToken invalidateToken = InvalidateToken.builder()
                    .Id(jti)
                    .expiryTime(expiryTime)
                    .build();
            invalidateTokenRepository.save(invalidateToken);
        } catch (ParseException | JOSEException e) {
            throw new RuntimeException("Logout failed", e);
        }
    }

    public AuthenticationResponse refreshToken(RefreshTokenRequest request) throws ParseException, JOSEException {
        var sigJWT = verifyToken(request.getToken(), true);

        var jti = sigJWT.getJWTClaimsSet().getJWTID();
        var expiryTime = sigJWT.getJWTClaimsSet().getExpirationTime();

        InvalidateToken validate = InvalidateToken.builder()
                .Id(jti)
                .expiryTime(expiryTime)
                .build();
        invalidateTokenRepository.save(validate);

        var id = sigJWT.getJWTClaimsSet().getSubject();

        var user = userRepository.findById(id).orElseThrow(
                () -> new AppException(ErrorCode.UNAUTHENTICATED)
        );

        var generatedToken = generateToken(user);

        return AuthenticationResponse.builder()
                .token(generatedToken)
                .authenticated(true)
                .build();
    }

    private String generateToken(User user) {

        JWSHeader jwsHeader = new JWSHeader(JWSAlgorithm.HS256);

        JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder()
                .subject(user.getId())
                .issuer("huumod.com")
                .issueTime(new Date())
                .expirationTime(new Date(Instant.now()
                        .plus(VALID_DURATION, ChronoUnit.SECONDS).toEpochMilli())
                ).jwtID(UUID.randomUUID().toString())
                .claim("scope", buildScope(user))
                .build();

        Payload payload = new Payload(jwtClaimsSet.toJSONObject());

        JWSObject jwsObject = new JWSObject(jwsHeader, payload);

        try {
            jwsObject.sign(new MACSigner(SIGNER_KEY.getBytes()));
            return jwsObject.serialize();
        }catch (Exception e) {
            log.info("can't create token: {}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    private String buildScope(User user) {
        StringJoiner stringJoiner = new StringJoiner(" ");
        if (!CollectionUtils.isEmpty(user.getRoles())) {
            user.getRoles().forEach(role -> {
                stringJoiner.add("ROLE_" + role.getName());
                if (!CollectionUtils.isEmpty(role.getPermissions())) {
                    role.getPermissions().forEach(permission ->
                            stringJoiner.add(permission.getName()));
                }
            });
        }
        return stringJoiner.toString();
    }
}
