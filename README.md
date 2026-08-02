# LinkHub_2

[關於](#關於)

[功能說明](#功能說明)

[快速啟動（Docker）](#quick-start-docker)

[開始使用（本機開發模式）](#get-started-native-development)

[技術堆疊](#技術堆疊)

[專案結構](#專案結構)

[資料庫設計](#資料庫設計)

[API 規格](#api-space)

[AI 輔助開發聲明](#api-assisted-development)

---

## 關於
LinkHub_2 是一個用於管理 URL 連結的 Web 應用程式，提供連結記錄的新增、編輯、刪除、查詢、標籤篩選、時間排序與分頁等功能。

※該專案目前為透過瀏覽器使用的單機應用。
## 功能說明

### 前端功能

- 顯示 URL 連結記錄列表（標題、建立時間、標籤、閱讀狀態）
- 新增連結記錄（自動擷取 URL 標題）
- 編輯連結記錄
- 刪除連結記錄
- 標籤篩選（下拉式選單）
- 依建立時間排序（由新到舊 / 由舊到新）
- 分頁瀏覽（每頁 10 筆）

### 後端功能

- RESTful API 設計
- URL 連結的增刪改查（CRUD）
- 自動發送 `/url/metadata` 請求獲取 URL 元數據
- 根據 Tag 過濾連結記錄
- 根據創建時間排序
- 分頁查詢（每頁 10 筆）
- SHA-256 URL 雜湊確保連結唯一性

## <a id="quick-start-docker"></a>快速啟動（Docker）

###  prerequisites

- Docker
- Docker Compose

### 啟動服務

```bash
docker-compose up -d --build
```

啟動後，在瀏覽器中訪問 `http://localhost:8080/pages/linkRecord.html`。

### 停止運行中的服務（不刪除容器）

```bash
docker-compose stop
```

### 啟動已停止的服務

```bash
docker-compose start
```

### 停止並移除服務

```bash
docker-compose down
```

### 停止並移除服務 (一併刪除資料庫資料)

```bash
docker-compose down -v
```

## <a id="get-started-native-development"></a>開始使用（本機開發模式）

###  prerequisites

- Java 17+
- Maven 3.8+
- MySQL 8.0+

### 步驟

1. 建立資料庫並執行 `docs/database.sql`
2. 設定資料庫連線（可透過環境變數或修改 `application.yml`）
3. 執行 Maven 編譯與啟動：

```bash
mvnw spring-boot:run
```

4. 在瀏覽器中訪問 `http://localhost:8080/pages/linkRecord.html`

## 技術堆疊

### 後端

- Java 17
- Spring Boot 3.5.3
- MyBatis 3.0.4
- MySQL
- Maven

### 前端

- HTML5
- CSS3
- JavaScript (ES6+)
- Vue 3 (CDN)
- Bootstrap 5.3.3
- Fetch API

## 專案結構

```
link_hub_2/
├── docs/                              # 設計文件
│   ├── system_structural_diagram.txt  # 系統架構圖
│   ├── sequence_diagram.txt           # 循序圖
│   ├── class_diagram.txt              # 類別圖
│   ├── openapi.yaml                   # API 規格
│   └── database.sql                   # 資料表結構
├── src/main/
│   ├── java/com/lyh/linkhub_2/
│   │   ├── controll/                  # 控制器
│   │   │   └── HttpRestController.java
│   │   ├── mapper/                    # MyBatis Mapper
│   │   │   ├── LinkRecordMapper.java
│   │   │   ├── TagMapper.java
│   │   │   └── LinkRecordTagMapper.java
│   │   ├── pojo/                      # 資料模型
│   │   │   ├── LinkRecord.java
│   │   │   ├── Tag.java
│   │   │   ├── LinkStatus.java
│   │   │   └── LinkRecordTag.java
│   │   ├── service/                   # 業務邏輯
│   │   │   ├── IRecordManagement.java
│   │   │   └── RecordManagement.java
│   │   ├── util/                      # 工具類別
│   │   │   ├── URLUtil.java
│   │   │   └── SHA256Util.java
│   │   └── LinkhubApplication.java    # 應用程式進入點
│   └── resources/
│       ├── application.yml            # Spring Boot 設定
│       ├── mapper/                    # MyBatis XML 映射
│       │   ├── LinkRecordMapper.xml
│       │   ├── TagMapper.xml
│       │   └── LinkRecordTagMapper.xml
│       └── static/                    # 靜態資源
│           ├── pages/                 # HTML 頁面
│           │   └── linkRecord.html
│           ├── scripts/               # JavaScript
│           │   └── linkRecord.js
│           └── styles/                # CSS
│               └── linkRecord.css
├── pom.xml
└── README.md
```

## 資料庫設計

詳細資料表結構請參閱 [`docs/database.sql`](./docs/database.sql)。

### 資料表清單

- `link_status`：閱讀狀態表（未讀、閱讀中、已讀）
- `link_record`：連結記錄表
- `tag`：標籤表
- `link_record_tag`：連結與標籤關聯表

## <a id="api-space"></a>API 規格

詳細 API 規格請參閱 [`docs/openapi.yaml`](./docs/openapi.yaml)。

### 主要端點

- `GET /pages/linkRecord.html`：訪問前端頁面
- `GET /linkRecord`：查詢連結記錄
- `POST /linkRecord`：新增連結記錄
- `PUT /linkRecord/{id}`：更新連結記錄
- `DELETE /linkRecord/{id}`：刪除連結記錄
- `POST /url/metadata`：從 URL 取得元數據
- `GET /tags`：取得所有標籤

## <a id="api-assisted-development"></a>AI 輔助開發聲明

本專案由 **AI 輔助開發** 完成。開發過程中使用了 AI 工具來加速程式碼撰寫、架構設計與除錯。

### 使用的 AI 工具與模型

- **AI 工具**：Kilo（kilo.ai）
- **模型**：Kilo Auto（kilo/kilo-auto/free）

### 貢獻說明

#### 使用者貢獻

- 提供完整的專案需求與功能規格
- 提供 UML 系統架構圖、循序圖、類別圖、API 規格（OpenAPI）、資料表結構等設計文件
- 釐清開發過程中的各項疑問與需求細節
- 定義專案目錄結構與技術約束
- 確認開發方案後，監督開發過程

#### AI 貢獻

- 根據設計文件與需求，規劃整體開發步驟
- 撰寫所有後端程式碼，包含：
  - POJO 類別（`LinkRecord`、`Tag`、`LinkStatus`、`LinkRecordTag`）
  - MyBatis Mapper 介面與 XML 映射檔案
  - Service 層（`URLUtil`、`RecordManagement`）
  - REST Controller（`HttpRestController`）
  - 工具類別（`SHA256Util`）
- 開發所有前端頁面，包含：
  - HTML 主頁面（`linkRecord.html`）
  - Vue 3 應用程式（`linkRecord.js`）
  - 樣式表（`linkRecord.css`）
- 設定與配置：
  - 更新 `application.yml` 資料庫連線設定
  - 確保 Spring Boot、MyBatis、MySQL 整合正常運作
- 除錯與修正：
  - 修正編譯錯誤（import 路徑、套件結構等）
  - 確保 Maven 編譯通過
- 撰寫本 README.md 說明文件
