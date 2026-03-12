# 智能文献调研助手

基于 Spring Boot 的文献检索与调研报告生成系统，帮助研究人员快速完成文献调研工作。

## 功能特性

- **F1 主题解析**：输入调研主题，自动解析生成 3-10 个检索关键词
- **F2 文献检索**：基于 arXiv 学术库检索文献，支持分页
- **F3 筛选排序**：按时间范围、相关性、发表日期等筛选和排序
- **F4 报告生成**：生成 Markdown 或 Word 格式的调研报告
- **F5 检索历史**：保存最近 10 次检索记录，支持快速重新检索
- **F6 文献收藏**：收藏文献，支持分类和导出

## 技术栈

- Java 17
- Spring Boot 3.2
- Spring Data JPA
- Spring Security
- H2 数据库（开发）
- WebFlux（调用 arXiv API）
- Apache POI（Word 导出）

## 快速开始

### 运行应用

```bash
mvn spring-boot:run
```

或指定 profile：

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### 访问

- API 基础路径：`http://localhost:8080/api`
- H2 控制台：`http://localhost:8080/h2-console`（开发环境）

## API 说明

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/topic/parse` | POST | 解析主题，提取关键词 |
| `/api/search` | POST | 按关键词检索文献 |
| `/api/search/by-topic` | POST | 按主题检索（自动解析+检索） |
| `/api/report/generate` | POST | 生成调研报告 |
| `/api/history` | GET | 获取检索历史 |
| `/api/favorites` | GET/POST/DELETE | 收藏管理 |

### 典型流程示例

1. **按主题检索**：
```bash
curl -X POST http://localhost:8080/api/search/by-topic \
  -H "Content-Type: application/json" \
  -d '{"topic": "大语言模型在医疗诊断中的应用", "page": 0, "size": 20}'
```

2. **生成报告**：
```bash
curl -X POST http://localhost:8080/api/report/generate \
  -H "Content-Type: application/json" \
  -d '{"paperIds": ["2401.12345", "2312.09876"], "format": "MARKDOWN"}'
```

## 项目结构

```
src/main/java/com/literatureresearch/
├── config/           # 配置类
├── common/           # 公共组件、异常处理
├── topic/            # F1 主题解析
├── search/           # F2/F3 文献检索
├── report/           # F4 报告生成
├── history/          # F5 检索历史
├── favorite/         # F6 文献收藏
├── paper/            # 文献实体
└── user/             # 用户（简化）
```

## 配置说明

`application.yml` 主要配置：

- `app.arxiv.base-url`：arXiv API 地址
- `app.arxiv.max-results-per-request`：单次请求最大返回数
- `app.history.max-records-per-user`：每用户最大历史记录数（默认 10）
- `app.report.max-papers`：报告最大文献数

## 后续迭代方向

- 支持更多学术数据库（知网、PubMed）
- 引入 AI 辅助摘要和归纳
- 完整用户认证与授权
- 与文献管理工具（如 Zotero）集成
