# Chatbot AI — Frontend

Giao diện React + TypeScript (Vite) cho backend Spring Boot `chatbot-ai` (Gemini).

## Chạy thử

```bash
npm install
cp .env.example .env     # chỉnh VITE_API_URL nếu backend không ở localhost:8080
npm run dev              # http://localhost:5173
```

Backend chỉ cho phép CORS từ `localhost:5173` và `localhost:3000`, nên Vite được cố định cổng 5173.
Tài khoản quản trị mặc định do backend tạo: `admin` / `admin`.

## Chức năng ↔ API

| Chức năng | Endpoint |
|---|---|
| Đăng nhập / đăng xuất | `POST /auth/login`, `POST /auth/logout` |
| Tự refresh token khi gặp 401 (mã 1006) | `POST /auth/refresh` |
| Đăng ký | `POST /users/create` |
| Đăng nhập Google (tùy chọn, xem lưu ý) | `POST /auth/outbound/identity?code=` |
| Hồ sơ cá nhân | `GET /users/myInfor`, `PUT /users/update` |
| Danh sách / tạo / đổi tên / xóa hội thoại | `GET/POST /conversations`, `PATCH/DELETE /conversations/{id}` |
| Xem tin nhắn (phân trang, mở ở tin mới nhất) | `GET /conversations/{id}/messages` |
| Gửi tin, nhận câu trả lời Gemini | `POST /chat` |
| Quản trị người dùng | `GET /users`, `DELETE /users/delete/{id}` |
| Quản trị vai trò | `GET /roles`, `POST /roles/create`, `DELETE /roles/delete/{name}` |
| Quản trị quyền | `GET /permission`, `POST /permission/create`, `DELETE /permission/delete/{name}` |

Điểm đáng chú ý trong cách xử lý:

- **Hội thoại tạo lười**: ở màn hình trống, hội thoại chỉ được tạo khi gửi tin đầu tiên.
- **Tin nhắn lạc quan**: tin của người dùng hiện ngay, kèm dấu "đang soạn"; khi `/chat` trả về thì thay bằng bản thật.
- **Lỗi AI (mã 1015)**: hiện khối lỗi kèm nút "Thử lại"; tin `FAILED` trong lịch sử cũng hiển thị đúng.
- **Tiêu đề tự đặt**: sau mỗi lượt chat, FE tải lại hội thoại đó để lấy tiêu đề backend vừa sinh.
- **Gõ tiếng Việt**: Enter không gửi khi đang gõ dở dấu (Telex/VNI).
- **Phân biệt 401**: chỉ mã `1006` mới coi là hết phiên; mã `1002` ("không đủ quyền") không bị đăng xuất.
- **Giao diện**: tự theo chế độ sáng/tối của hệ điều hành; có ngăn kéo trên điện thoại.

## Cấu trúc

```
src/
  api/            gọi API theo nhóm (auth, user, role, permission, conversation, chat)
  lib/http.ts     fetch wrapper: gắn token, tự refresh (single-flight), chuẩn hóa lỗi
  lib/format.ts   dịch mã lỗi backend sang tiếng Việt, helper hiển thị
  context/        Auth, Conversations (danh sách ở sidebar), Ui (toast + hộp xác nhận)
  components/     AppShell/Sidebar, MessageView, Markdown, Composer, Guards
  pages/          Chat, Login, Register, Profile, GoogleCallback, admin/*
```

## Lưu ý về backend (phát hiện khi đọc code)

1. **`AuthenticationService.verifyToken` bị đảo điều kiện.** `if (!verified || expiryTime.after(new Date()))`
   ném lỗi khi token **còn hạn**, nên `introspect` trả `valid=false`, `CustomJwtDecode` từ chối và mọi API cần đăng nhập
   trả 401. Sửa thành:
   ```java
   if (!verified || !expiryTime.after(new Date())) throw new AppException(ErrorCode.UNAUTHORIZED);
   ```
2. **`DELETE /users/delete/{id}`, `/roles/**`, `/permission/**` chỉ yêu cầu đăng nhập**, user thường cũng gọi được.
   FE đã ẩn khu quản trị với non-admin, nhưng cần chặn ở server, ví dụ trong `SecurityConfig`:
   `.requestMatchers("/roles/**", "/permission/**", "/users/delete/**").hasRole("ADMIN")`.
3. **`UserService.updateUser` không lưu** (thiếu `userRepository.save`) và luôn mã hóa lại chuỗi hash cũ.
   Trang Hồ sơ sẽ báo "Đã lưu" nhưng dữ liệu không đổi cho đến khi sửa.
4. **Đăng nhập Google** trả về `access_token` của Google, không phải JWT do hệ thống ký, nên các API sau đó sẽ bị từ chối.
   Cần tìm/tạo user theo email rồi phát JWT riêng. Nút Google chỉ hiện khi đặt `VITE_GOOGLE_CLIENT_ID`.
5. BCrypt strength 20 làm đăng nhập/đăng ký mất vài giây; FE đã hiển thị trạng thái "Đang đăng nhập…".
6. Khi Gemini lỗi, backend vẫn lưu tin nhắn của người dùng; bấm "Thử lại" sẽ tạo thêm một tin trùng trong lịch sử.
