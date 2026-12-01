![banner.png](.gitee/banner.png)

<p align="center">
 <img src="https://img.shields.io/badge/JDK-17+-brightgreen.svg" alt="JDK">
 <img src="https://img.shields.io/badge/Spring%20Boot-3.x-blue.svg" alt="Spring Boot">
 <img src="https://img.shields.io/badge/Vue-3.x-blue.svg" alt="Vue">
 <img src="https://img.shields.io/badge/license-Apache--2.0-green" alt="License">
 <img src="https://img.shields.io/badge/qKnow-Agent%20Platform-blue.svg" alt="qKnow">
 <img src="https://gitee.com/qiantongtech/qKnow/badge/star.svg" alt=""/>
 <img src="https://img.shields.io/github/stars/qiantongtech/qKnow?label=Github%20Stars" alt=""/>
 <img src="https://atomgit.com/qiantongtech/qKnow/star/badge.svg" alt="AtomGit Star"/>
</p>

<p align="center">
  📖简体中文 | <a href="README.md">📖English</a>
</p>

## 平台简介

**用自己的知识和工具，构建可复用的 AI 应用。**

**qKnow 是一款以知识增强为特色的开源智能体构建平台。** 融合知识库、知识图谱与可视化编排，帮助开发者基于业务知识和工具能力，构建、配置和复用 AI 应用。

你可以把手册、制度和业务数据整理成知识库与知识图谱，在画布上把模型、知识和工具编排成 Bot，再为不同团队绑定各自的知识资源，生成可以直接使用的应用。

✨✨✨**在线文档**✨✨✨ <a href="https://docs.qknow.tech" target="_blank">https://docs.qknow.tech</a>

✨✨✨**开源版演示地址**✨✨✨ <a href="https://demo.qknow.tech" target="_blank">https://demo.qknow.tech</a> ，账号：`qKnow` 密码：`qKnow123`

✨✨✨**专业版演示地址**✨✨✨ <a href="https://pro3-demo.qknow.tech" target="_blank">https://pro3-demo.qknow.tech</a> ，演示账号请 [联系客服获取](https://docs.qknow.tech/business/policy.html)

> 如果 qKnow 对您有帮助，请点个 **Star ⭐️**，这是我们持续更新的最大动力！ 🚀

许可：Apache License 2.0 及 qKnow 附加条件，详见 [LICENSE](LICENSE) 与[商用说明](#license-and-services)。

## 核心特点

### 知识增强，让回答用上文档和业务关系

产品手册适合按段检索，“产品包含哪些模块、每个模块由谁负责”则适合用图谱表达。qKnow 支持从文档构建用于检索增强生成（RAG）的知识库，也支持从文本或数据库抽取实体和关系。发起知识问答时，可以选择相关知识库与图谱作为回答依据。

如果回答漏掉了一条规定，可以先用同一个问题做**召回测试**，查看命中了哪些原文段落，再切换全文、向量或混合检索，调整返回段落数（Top-K）和相似度阈值。在问答结果中，点击引用即可回到对应的原文段落。

### 可视化编排，把知识、工具和 MCP 服务接入同一个 Bot

在 AI 工作台创建工作流（Workflow）、对话流（Chatflow）或 Agent，通过拖拽和连线，将模型、知识、工具与逻辑节点编排成业务流程。接入 MCP 服务、调用内置工具或已有业务接口，让 Bot 既能基于知识回答问题，也能调用工具完成任务。例如，产品支持 Bot 可以检索产品手册，再调用工单查询工具获取处理进度，由模型整理成完整答复，让知识解答与业务查询一步衔接。发布前，用实际问题在线调试、实时预览并查看运行结果，让每一步效果可验证，让业务想法更快落地。

### 应用复用，一套 Bot 可以生成多个业务应用

Bot 定义“这个任务怎么做”，应用实例决定“这次用哪个 Bot、读哪份资料”。在应用中心选择预置的知识问答应用，绑定知识库和适配的 Bot，为实例命名后，就能从「我的应用」进入使用。两个团队可以沿用同一套问答逻辑，分别使用自己的资料。如果其中一个团队需要调整流程，可以复制预置 Bot、修改调试后，再换绑到对应实例。

## 快速开始

### 在线体验

访问 [qKnow 开源版演示环境](https://demo.qknow.ai/)，无需安装即可了解产品。

**账号：`qKnow`　密码：`qKnow123`**

登录开源演示，进入「应用中心」查看知识问答的详情和关联资源，再到「AI 工作台」查看 Bot 的类型与编排流程。

### 选择部署方式

- **[Docker Compose 部署](https://community.qknow.ai/docs/deploy/docker-compose-deployment.html)**：按文档配置并启动本地环境，适合快速体验与部署。
- **[源码启动](https://community.qknow.ai/docs/deploy/manual-deployment/)**：启动前后端开发环境，开展二次开发与功能扩展。

## 产品功能架构

![framework.png](.gitee/framework.png)

## 系统配图

<table>
    <tr>
        <td><img alt="" src=".gitee/system/login.png"/></td>
        <td><img alt="" src=".gitee/system/workbench.png"/></td>
    </tr>
    <tr>
        <td><img alt="" src=".gitee/system/bot.png"/></td>
        <td><img alt="" src=".gitee/system/kmcDocument.png"/></td>
    </tr>
    <tr>
        <td><img alt="" src=".gitee/system/extSchema.png"/></td>
        <td><img alt="" src=".gitee/system/extRelation.png"/></td>
    </tr>
    <tr>
        <td><img alt="" src=".gitee/system/extTask.png"/></td>
        <td><img alt="" src=".gitee/system/extResult.png"/></td>
    </tr>
    <tr>
        <td><img alt="" src=".gitee/system/ragSetting.png"/></td>
        <td><img alt="" src=".gitee/system/graph.png"/></td>
    </tr>
</table>

## 能力概览
| 功能模块    | 描述                                                           |
|---------|--------------------------------------------------------------|
| 模型接入    | 基于 Spring AI 统一接入和管理多厂商大模型，让应用和智能体按场景选用模型，减少重复对接。            |
| Bot 管理  | 支持 Bot 创建、编辑、复制、调试、发布和运行状态管理，让团队以成熟 Bot 为起点，更快交付新场景。         |
| 可视化编排中心 | 通过拖拽画布编排 Workflow、Chatflow 与 Agent，把模型、知识和工具组合成可运行的业务流程。     |
| 资产中心    | 集中管理工具、MCP、插件、提示词、知识组件和可复用智能体，让一次开发的成果持续服务多个项目。              |
| 应用中心    | 集中展示、访问和管理内置与自建应用，让员工更容易找到业务所需的智能工具。                         |
| 应用配置    | 按需绑定知识库、知识图谱、Bot 和运行参数，为不同部门和业务场景配置专属应用。                     |
| 知识问答    | 将制度、手册和业务资料变成员工可直接提问的知识服务。统一插件架构支持知识问答及后续智能应用标准接入、独立扩展和集中管理。 |
| 知识中心    | 对文档、资料和知识资产进行分类管理，让分散的业务资料成为团队可以持续维护和复用的企业知识。                |
| 概念配置    | 自定义实体、概念和抽取规则，把企业自己的业务术语沉淀为图谱构建标准。                           |
| 关系配置    | 定义概念之间的关系类型及抽取规则，把分散在资料里的业务关联显式表达出来。                         |
| 非结构化抽取  | 从文档、文本中自动提取实体、关系和三元组，让沉淀在文字里的业务信息进入知识图谱。                     |
| 结构化抽取   | 从数据库、表格等数据源提取知识元素并构建图谱，串联分散在不同系统中的业务记录。                      |
| 图谱可视化   | 在图谱上可视化浏览、检索对象并追踪关系，帮助业务人员从一条线索展开关联分析。                       |
| 知识库管理   | 支持创建、配置和持续更新知识库，为业务问答和语义检索提供可持续维护的 RAG 知识来源。                 |
| 文件解析    | 支持多格式文件解析、文本清洗、内容切分和语义片段生成，把原始资料转为可检索的知识内容。                  |
| 召回测试    | 用真实业务问题模拟检索，检查关键知识片段能否被召回，为上线验收和参数优化提供依据。                    |

> 注：核心功能将随版本持续迭代，更多智能应用、行业插件与知识增强能力将基于统一插件架构逐步接入，欢迎社区参与共建。

## 开发与扩展

qKnow 采用前后端分离与模块化设计，便于开发者理解代码、接入业务系统和扩展功能。

| 层次 | 主要技术 |
| --- | --- |
| 后端 | JDK 17、Spring Boot 3、Spring Security、MyBatis-Plus、Spring AI |
| 前端 | Vue 3、Element Plus、Vite |
| 平台运行存储与缓存 | MySQL、Redis、Neo4j、Weaviate |

源码开发环境的配置步骤见[后端运行指南](https://community.qknow.ai/docs/deploy/manual-deployment/system.html)和[前端运行指南](https://community.qknow.ai/docs/deploy/manual-deployment/vue.html)。

## 千桐科技的其他开源项目

- [qData](https://gitee.com/qiantongtech/qData) - 轻量易用、AI 原生的开源数据中台
- [qData-mdm](https://gitee.com/qiantongtech/qData-mdm) - 统一编码、跨系统共享的开源主数据管理平台
- [qOntology](https://gitee.com/qiantongtech/qOntology) - 面向业务语义建模的开源本体工程平台
- [qModel](https://gitee.com/qiantongtech/qModel) - 让已有算法变成 API 的开源模型管理平台

## QQ交流群
欢迎加入 qKnow 官方 QQ 交流群，获取最新动态、技术支持与使用交流。 **👉 <a href="https://community.qknow.ai/discuss.html">点击加入 QQ 交流群</a>**

<a id="license-and-services"></a>

## 许可与商业服务

qKnow 按 **Apache License 2.0 及项目附加条件**提供，支持商业使用。使用时需遵守 [LICENSE](LICENSE)，保留其中要求的 Logo、版权、许可与署名信息。

如需去除或修改相关标识、白标、OEM 或重新包装为其他产品，请取得相应商业授权。品牌定制授权、专业版与技术服务咨询，请查看[商业合作说明](https://community.qknow.ai/business/policy.html)。
