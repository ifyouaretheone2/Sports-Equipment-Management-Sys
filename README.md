# 体育器材管理系统（Vue3 + Spring Boot，无数据库）

一个**体量小**的器材管理 Demo：前端 Vue3（Vite）+ 后端 Spring Boot（REST API）。  
数据默认只存**内存**（不使用数据库）；可选开启写入本地 JSON 文件以便重启保留数据。

## 目录结构

- `backend/`：Spring Boot 后端
- `frontend/`：Vue3 前端
- `backend/`：Spring Boot 后端
- `frontend/`：Vue3 前端- `backend/`：Spring Boot 后端
- `frontend/`：Vue3 前端- `backend/`：Spring Boot 后端
- `frontend/`：Vue3 前端- `backend/`：Spring Boot 后端
- `frontend/`：Vue3 前端- `backend/`：Spring Boot 后端
- `frontend/`：Vue3 前端- `backend/`：Spring Boot 后端
- `frontend/`：Vue3 前端
## 启动后端

要求：JDK 17、Maven。

```bash
cd backend
mvn spring-boot:run
```

后端默认地址：`http://localhost:8080`

### 可选：开启 JSON 文件持久化（仍然不使用数据库）

修改 `backend/src/main/resources/application.yml`：

- `app.storage.enableFilePersistence: true`
- `app.storage.filePath: ./data/equipment.json`

## 启动前端

```bash
cd frontend
npm install
npm run dev
```

Vite 会输出本地访问地址（通常是 `http://localhost:5173`，若端口被占用会自动换成 `5174` 等）。

前端默认通过 `.env` 里的 `VITE_API_BASE=http://localhost:8080` 连接后端。

## 后端 API（简表）

- `GET /api/equipment?q=&category=&page=1&size=10`：列表（支持搜索/分类/分页）
- `GET /api/equipment/{id}`：详情
- `POST /api/equipment`：新增
- `PUT /api/equipment/{id}`：更新
- `DELETE /api/equipment/{id}`：删除

