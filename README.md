# Spring AI has repository use java spring boot to create Chatbot AI has been using Api-key of llm Google Gemini AI

## Clone repo

```bash
git clone https://github.com/HUU7911/spring-ai.git
```

```bash
cd spring-ai
```

## Running backend

```bash
cd chatbot-ai
mvn spring-boot:run
```

## Running frontend

```bash
cd chatbot-ui
npm install
npm run dev
```

# Hướng dẫn deploy bằng Docker

Dự án gồm 4 container chạy bằng Docker Compose:

| Service | Image / Build | Vai trò | Cổng (host) |
|---|---|---|---|
| `frontend` | build từ `chatbot-ui/` (Node 22 → nginx) | Giao diện React | **5173** |
| `backend` | build từ `chatbot-ai/` (Maven + Java 25) | Spring Boot + Spring AI (Gemini) | **8080** |
| `postgres` | `postgres:17-alpine` | Dữ liệu user, role, hội thoại (JPA) | không mở |
| `mongodb` | `mongo:8` | Lưu trữ MongoDB của backend | không mở |

```
Trình duyệt ──► frontend (nginx :5173) 
     │
     └────────► backend (:8080/api/v1) ──► postgres (chat_ai)
                                      └─► mongodb  (chat_ai)
```

## 1. Yêu cầu

- Docker Engine 24+ và Docker Compose v2 (`docker compose version`)
- Kết nối internet khi build lần đầu (tải image, thư viện Maven và npm)
- Tối thiểu khoảng 2 GB RAM trống
- **Gemini API key**: lấy tại https://aistudio.google.com/apikey

## 2. Cấu trúc file

```
spring-ai/
├── docker-compose.yaml
├── .env.example          # copy thành .env
├── chatbot-ai/
│   ├── Dockerfile
│   └── .dockerignore
└── chatbot-ui/
    ├── Dockerfile
    ├── nginx.conf
    └── .dockerignore
```

## 3. Cấu hình

```bash
cp .env.example .env
```

Mở `.env` và điền các giá trị:

| Biến | Bắt buộc | Mô tả |
|---|---|---|
| `GEMINI_API_KEY` | Có | API key của Google Gemini |
| `POSTGRES_PASSWORD` | Có | Mật khẩu user `postgres` |
| `SIGNER_KEY` | Có | Khóa ký JWT (HS256), tối thiểu 32 ký tự. Tạo nhanh: `openssl rand -base64 48` |
| `VALID` | Không | Thời hạn access token (mặc định `1`) |
| `REFRESHABLE` | Không | Thời hạn refresh token (mặc định `120`) |
| `CLIENT_ID`, `CLIENT_SECRET`, `REDIRECT_URL` | Không | Đăng nhập Google. Bỏ trống nếu không dùng |
| `VITE_API_URL` | Không | URL backend mà **trình duyệt** truy cập được. Mặc định `http://localhost:8080/api/v1` |
| `VITE_GOOGLE_CLIENT_ID`, `VITE_GOOGLE_REDIRECT_URI` | Không | Hiện nút "Tiếp tục với Google". Bỏ trống thì ẩn nút |

Lưu ý:

- `MONGO_URL` và địa chỉ Postgres **không cần** đặt trong `.env`, compose đã cấu hình sẵn để trỏ tới các container.
- Các biến `VITE_*` được nhúng vào bundle lúc build. Đổi chúng thì phải build lại frontend.
- **Không commit file `.env`** lên Git.

### Đăng nhập Google (tùy chọn)

1. Tạo OAuth client (Web application) trong Google Cloud Console.
2. Thêm Authorized redirect URI: `http://localhost:5173/authenticate`.
3. Điền vào `.env`:

   ```
   CLIENT_ID=<client-id>
   CLIENT_SECRET=<client-secret>
   REDIRECT_URL=http://localhost:5173/authenticate
   VITE_GOOGLE_CLIENT_ID=<client-id>
   VITE_GOOGLE_REDIRECT_URI=http://localhost:5173/authenticate
   ```

## 4. Chạy

```bash
docker compose up -d --build
```

Lần build đầu mất vài phút (tải thư viện Maven và npm). Các lần sau nhanh hơn nhờ cache.

Kiểm tra trạng thái:

```bash
docker compose ps
docker compose logs -f backend
```

Khi log backend hiển thị `Started ChatbotAiApplication`, mở:

- Giao diện: http://localhost:5173
- API: http://localhost:8080/api/v1

## 5. Lệnh thường dùng

```bash
docker compose logs -f <service>     # xem log (backend, frontend, postgres, mongodb)
docker compose restart backend       # khởi động lại một service
docker compose down                  # dừng và xóa container (GIỮ dữ liệu)
docker compose down -v               # dừng và XÓA CẢ DỮ LIỆU (volume)
```

### Cập nhật phiên bản mới

```bash
git pull
docker compose up -d --build
```

Chỉ rebuild riêng một phần:

```bash
docker compose up -d --build backend
docker compose up -d --build frontend
```

## 6. Sao lưu và khôi phục dữ liệu

```bash
# Sao lưu
docker exec chatbot-postgres pg_dump -U postgres chat_ai > chat_ai.sql
docker exec chatbot-mongodb mongodump --db chat_ai --archive > mongo.archive

# Khôi phục
docker exec -i chatbot-postgres psql -U postgres chat_ai < chat_ai.sql
docker exec -i chatbot-mongodb mongorestore --archive < mongo.archive
```

Dữ liệu nằm trong hai volume `postgres_data` và `mongodb_data`.

## 7. Deploy lên server / domain thật

Cấu hình mặc định dành cho chạy ở `localhost`. Khi đưa lên domain (ví dụ `https://chat.example.com`), cần làm thêm:

1. **Sửa CORS trong code.** Backend hiện chỉ cho phép origin `http://localhost:5173` và `http://localhost:3000` (file `chatbot-ai/src/main/java/com/huumod/ai/configuration/SecurityConfig.java`). Thêm domain frontend của bạn vào danh sách `addAllowedOrigin(...)`, hoặc đưa danh sách này ra biến môi trường.
2. **Đổi `VITE_API_URL`** trong `.env` thành URL công khai của backend, ví dụ `https://api.example.com/api/v1`, rồi build lại frontend.
3. **Cập nhật URL Google OAuth** (`REDIRECT_URL`, `VITE_GOOGLE_REDIRECT_URI` và Authorized redirect URI trong Google Cloud Console) sang domain thật.
4. **Bật HTTPS** bằng reverse proxy (Nginx, Caddy, Traefik...) đặt phía trước hai cổng 5173 và 8080.
5. **Mở firewall** chỉ cho các cổng cần thiết. Hai database không mở cổng ra ngoài, nên giữ nguyên như vậy.
6. Dùng `SIGNER_KEY` và `POSTGRES_PASSWORD` riêng, mạnh, khác môi trường dev.

## 8. Xử lý sự cố

| Triệu chứng | Nguyên nhân / cách xử lý |
|---|---|
| `Hãy đặt GEMINI_API_KEY trong file .env` | Thiếu biến bắt buộc. Kiểm tra file `.env` nằm cùng thư mục với `docker-compose.yaml`. |
| Frontend báo lỗi CORS | Origin truy cập không nằm trong danh sách CORS. Truy cập bằng `http://localhost:5173` hoặc xem mục 7. |
| Frontend gọi API sai địa chỉ | `VITE_API_URL` được nhúng lúc build. Sửa `.env` rồi chạy `docker compose up -d --build frontend`. |
| Backend lỗi `password authentication failed` | Postgres chỉ đọc `POSTGRES_PASSWORD` lần khởi tạo đầu tiên. Nếu đã đổi mật khẩu sau đó, hoặc dùng lại volume cũ, hãy chạy `docker compose down -v` (xóa dữ liệu) hoặc đổi mật khẩu bằng `ALTER USER`. |
| Backend lỗi JWT `secret must contain at least 32 bytes` | `SIGNER_KEY` quá ngắn. |
| Lỗi gọi AI (401/403/429) | `GEMINI_API_KEY` sai, hết hạn hoặc vượt hạn mức. |
| `port is already allocated` | Cổng 5173 hoặc 8080 đang bị chiếm. Sửa mapping `ports` trong `docker-compose.yaml` (lưu ý CORS chỉ cho phép cổng 5173 và 3000). |
| Không tải được image `maven:3.9-eclipse-temurin-25` hoặc `eclipse-temurin:25-jre` | Kiểm tra mạng và `docker pull` thủ công. Nếu tag chưa có ở registry của bạn, cập nhật tag Java 25 mới nhất tương ứng. |
| Build backend hết bộ nhớ | Tăng RAM cho Docker (Docker Desktop → Settings → Resources). |

Xem log chi tiết khi có lỗi:

```bash
docker compose logs --tail=200 backend
```