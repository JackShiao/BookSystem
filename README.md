# 📚 BookSystem — 線上圖書借閱系統

一套前後端分離的線上圖書借閱管理系統，提供使用者註冊 / 登入、瀏覽書籍、借閱與歸還等核心功能。

---

## 技術棧

| 層級 | 技術 |
|------|------|
| **前端** | Vue 3 + Vue Router 5 + Axios，使用 Vite 8 建置 |
| **後端** | Spring Boot 4.1（Java 21）+ Spring Security + Spring JDBC |
| **資料庫** | MySQL 8（使用 Stored Procedure 封裝業務邏輯） |
| **認證** | JWT（jjwt 0.13） |
| **反向代理** | Nginx（生產環境用） |

---

## 目錄結構

```
BookSystem/
├── DB/                          # 資料庫腳本
│   ├── ddl.sql                  #   結構定義 & 預存程序
│   └── dml.sql                  #   初始測試資料
├── backend/
│   └── booksystem/              # Spring Boot 專案
│       ├── pom.xml
│       └── src/main/java/com/jackshiao/booksystem/
│           ├── BooksystemApplication.java
│           ├── common/          #   通用元件（ApiResponse、JWT、Security Config）
│           ├── controller/      #   REST 控制器
│           ├── dao/             #   資料存取層（JDBC + Stored Procedure）
│           ├── dto/             #   資料傳輸物件
│           └── service/         #   業務邏輯層（介面 + impl）
├── frontend/                    # Vue 3 前端專案
│   ├── package.json
│   ├── vite.config.js
│   └── src/
│       ├── App.vue              #   根元件（含導覽列）
│       ├── main.js
│       ├── api/index.js         #   Axios API 封裝
│       ├── router/index.js      #   路由設定
│       └── views/               #   頁面元件
│           ├── LoginView.vue
│           ├── RegisterView.vue
│           ├── BookListView.vue
│           └── MyBorrowingsView.vue
├── nginx/
│   └── nginx.conf               # Nginx 反向代理設定
└── .gitignore
```

---

## 環境需求

- **Java** 21+
- **Maven** 3.9+（或使用專案內建的 `mvnw`）
- **Node.js** 18+
- **MySQL** 8.0+

---

## 快速啟動

### 1. 初始化資料庫

```bash
# 登入 MySQL 後依序執行
mysql -u root -p < DB/ddl.sql
mysql -u root -p < DB/dml.sql
```

> 預設資料庫名稱為 `book_system`，DDL 會自動建立 Database、資料表與所有預存程序。

### 2. 啟動後端

```bash
cd backend/booksystem

# 使用 Maven Wrapper
./mvnw spring-boot:run

# 或在 Windows 上
mvnw.cmd spring-boot:run
```

預設監聽 `http://localhost:8080`。

可透過環境變數覆蓋預設設定：

| 環境變數 | 說明 | 預設值 |
|----------|------|--------|
| `DB_USERNAME` | MySQL 帳號 | `root` |
| `DB_PASSWORD` | MySQL 密碼 | `root` |
| `JWT_SECRET` | JWT 簽章密鑰 | 內建預設值 |

### 3. 啟動前端

```bash
cd frontend
npm install
npm run dev
```

開發伺服器預設在 `http://localhost:5173`，已設定 `/api` 路徑的反向代理指向後端 `http://localhost:8080`。

---

## API 文件

所有 API 均以 `/api` 為前綴，回應格式統一為：

```json
{
  "success": true,
  "message": "操作成功",
  "data": { ... }
}
```

### 使用者（User）

| 方法 | 路徑 | 說明 | 認證 |
|------|------|------|------|
| `POST` | `/api/users/register` | 註冊新使用者 | ✗ |
| `POST` | `/api/users/login` | 登入（回傳 JWT Token） | ✗ |

**註冊 Request Body：**
```json
{
  "phoneNumber": "0912345678",
  "password": "your_password",
  "userName": "使用者名稱"
}
```

**登入 Response Data：**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "userId": 1,
  "userName": "使用者名稱"
}
```

### 書籍（Book）

| 方法 | 路徑 | 說明 | 認證 |
|------|------|------|------|
| `GET` | `/api/books` | 取得所有書籍（含庫存數量） | ✗ |
| `GET` | `/api/books/{isbn}` | 依 ISBN 查詢單本書籍 | ✗ |

### 借閱（Borrow）

| 方法 | 路徑 | 說明 | 認證 |
|------|------|------|------|
| `POST` | `/api/borrow` | 借閱書籍 | ✓ |
| `POST` | `/api/borrow/return/{recordId}` | 歸還書籍 | ✓ |
| `GET` | `/api/borrow/mine` | 查詢自己的借閱紀錄 | ✓ |

> 需認證的 API 請在 Header 附帶 `Authorization: Bearer <token>`。

---

## 資料庫結構

```
book_system
├── user               # 使用者（手機號碼為唯一識別）
├── book               # 書籍（以 ISBN 為主鍵）
├── inventory          # 庫存（每本實體書一筆，含狀態追蹤）
└── borrowing_record   # 借閱紀錄（關聯 user ↔ inventory）
```

**庫存狀態（inventory.status）列舉值：**

`在庫` · `出借中` · `整理中(歸還後未入庫)` · `遺失` · `損毀` · `廢棄`

### 預存程序

| 名稱 | 說明 |
|------|------|
| `sp_register_user` | 使用者註冊（含手機號碼重複檢查） |
| `sp_get_user_by_phone` | 依手機號碼查詢使用者 |
| `sp_update_last_login` | 更新最後登入時間 |
| `sp_get_books_with_availability` | 取得所有書籍及其可借數量 |
| `sp_get_book_by_isbn` | 依 ISBN 查詢書籍及庫存 |
| `sp_borrow_book` | 借閱（交易控制 + 行鎖定） |
| `sp_return_book` | 歸還（交易控制 + 行鎖定） |
| `sp_get_user_borrowings` | 查詢使用者借閱紀錄 |

---

## 資安設計

| 面向 | 措施 |
|------|------|
| **SQL Injection 防護** | 全部透過 `CallableStatement` 參數化呼叫 Stored Procedure，不拼接 SQL 字串 |
| **XSS 防護** | Vue `{{ }}` 自動 HTML Escape；Nginx 設定 `X-Content-Type-Options`、`X-Frame-Options`、`X-XSS-Protection` 安全 Header |
| **密碼安全** | 使用 `BCryptPasswordEncoder` 進行雜湊（BCrypt 自帶 Salt），資料庫不存明碼 |
| **敏感資訊管理** | JWT 密鑰與資料庫帳密皆透過環境變數注入，不寫死在程式碼中 |

---

## 前端頁面

| 路由 | 頁面 | 說明 |
|------|------|------|
| `/login` | LoginView | 使用者登入 |
| `/register` | RegisterView | 使用者註冊 |
| `/books` | BookListView | 書籍列表（含可借數量 & 借閱按鈕） |
| `/my-borrowings` | MyBorrowingsView | 個人借閱紀錄（需登入） |

> 根路徑 `/` 自動導向 `/books`。未登入狀態下存取需認證頁面會自動跳轉至登入頁。

---

## 生產部署（Nginx）

專案內附 `nginx/nginx.conf`，設定包含：

- 前端靜態檔案由 Nginx 提供服務
- `/api/` 路徑反向代理到 Spring Boot（`http://localhost:8080`）
- Vue Router History Mode 的 fallback（`try_files → /index.html`）
- 基本安全 Headers（`X-Content-Type-Options`、`X-Frame-Options`、`X-XSS-Protection`）

```bash
# 建置前端
cd frontend && npm run build

# 將 dist/ 內容複製到 Nginx 的 /usr/share/nginx/html/
```