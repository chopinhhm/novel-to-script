# novel-to-script

将小说文本智能转换为剧本格式的 Web 应用，基于 Spring Boot 3 + 通义千问大模型。

## 功能特性

- 📝 **小说转剧本**：输入小说片段，自动识别人物、场景、对话，输出标准剧本格式
- 🤖 **大模型驱动**：接入通义千问 API，智能分析文本结构
- 📚 **历史记录**：转换记录自动保存到 H2 数据库，支持查看历史
- 📄 **导出下载**：转换结果支持下载为文本文件
- 🔄 **兜底引擎**：大模型不可用时自动降级为本地规则引擎

## 技术栈

| 组件 | 技术 |
|------|------|
| 框架 | Spring Boot 3.2.12 |
| JDK | Java 17+ |
| 视图 | Thymeleaf + Bootstrap 5 |
| 数据库 | H2 (内存模式) |
| 构建 | Maven |
| 大模型 | 通义千问 (OpenAI 兼容接口) |

## 快速开始

### 1. 克隆项目

```bash
git clone https://github.com/chopinhhm/novel-to-script.git
cd novel-to-script
```

### 2. 配置大模型 API Key

在 `src/main/resources/application.yml` 中填入你的通义千问 API Key：

```yaml
ai:
  llm:
    enabled: true
    api-key: sk-xxxxxxxxxxxxxxxxxxxxxxxxxxxxx
    api-url: https://xxx.cn-beijing.maas.aliyuncs.com/compatible-mode/v1/chat/completions
    model: qwen-plus
```

> 💡 也可以直接修改 `application.yml` 中的配置，无需通过环境变量注入。

### 3. 启动应用

```bash
mvn spring-boot:run
```

浏览器访问 👉 http://localhost:8080

## 使用说明

1. 打开首页，输入小说文本（支持【场景名】前缀和 `角色名：对话` 格式）
2. 点击「转换」，等待大模型处理
3. 查看转换结果，可导出下载
4. 点击「历史记录」查看过往转换

### 输入格式示例

```
【雨夜咖啡馆】
林月：你终于来了。
陈川：路上堵车。
雨水顺着玻璃窗蜿蜒流下，爵士乐低回。
```

## API 接口

| 接口 | 方法 | 说明 |
|------|------|------|
| `/script/api/convert` | POST | 转换小说为剧本 |
| `/script/api/history` | GET | 获取转换历史 |

## 项目结构

```
src/main/java/com/example/novelscript/
├── config/          # 配置类 (LlmProperties, WebConfig...)
├── controller/      # 控制器 (IndexController, ScriptController)
├── service/         # 业务逻辑
│   ├── AiScriptEngine.java         # 引擎接口
│   ├── LocalAiScriptEngine.java    # 本地兜底引擎
│   └── OpenAiCompatibleLargeModelClient.java  # 大模型客户端
├── entity/          # 实体类
└── util/            # 工具类
```

## 许可证

MIT License

## 作者

[chopinhhm](https://github.com/chopinhhm)
