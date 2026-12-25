# ZhuaTech PLM · 知华科技产品生命周期管理系统


## 导入核算台账并核对覆盖范围

入口：登录 /operations.html，打开「台账导入与校验」。本项目字段：记录编号、每成品净用量、工艺良率%、获批替代比例%、主料单位成本、替代料单位成本、替代料已批准。

1. 下载空白模板或填写示例。保存为 UTF-8 CSV，首行为表头，可重新排序。编号和数值务必按文本保存，日期用 YYYY-MM-DD，枚举用字段格式中列出的编码。最多 100 条，1 MiB。现有结果 CSV 与导入模板用途不同。
2. 仅追加会拒绝已有编号；按编号更新并新增会保留未提到的明细；替换全部可能移出旧记录。编号忽略大小写。点击「校验并预览」，核对新增、更新、相同与移出，查看调整前后值。有错误时可下载错误清单，修正原文件后再选取，整批不改动原表。
3. 涉及覆盖时先勾选确认。导入后执行核算；如已设基线可继续对照两期。仍在同一会话、未改变录入或核对日期时可撤销最近一次导入。切换账号、结束本次核算或刷新会清除预览和撤销缓存。

文件解析在当前浏览器完成，只有主动执行核算才向当前服务提交业务字段。此操作不向业务数据库写单，不执行审批或过账。导出文件需自行妥善保管。实现：[ledger-import.js](frontend/public/ledger-import.js)。

## 工程变更：申请、评审、实施与验证

1. 工程师登录后进入「工程变更」，新建草稿并选择产品。填好责任人、原因、风险和日期，保存后核对关联 BOM 和文档。提交评审会固定产品版本。创建账号决定草稿归属，责任人文本不等同授权。
2. 评审员在「技术评审」打开变更，填写意见。高风险批准须提供凭据编号；不通过时退回草稿。创建人、提交人、实施人和单上责任人不得代为核准，管理员也不能自批。
3. 工程师填写实施凭据送验证；评审员填写验证依据关闭，或退回实施。产品已换版时退回重审。可在详情中复核最近 100 条处理记录及当时的内容，关闭后不再流转。
4. 总览可直接定位高风险未关闭单。按产品、风险、阶段、关键词和逾期条件筛选，导出范围包含所有命中页。移动端旧工作台链接转到实际工程变更列表。

**升级**：先备份 MySQL，再用 Flyway 执行 V2__engineering_audit.sql。历史单据从版本 0 开始，不补造审批人，缺少前序审批记录时请退回重新提交。旧的无参数推进接口已停用。GET /api/plm/changes/{id} 获取详情和可用操作；PUT 同一路径带 expectedRevision 查询参数修订草稿；PATCH /api/plm/changes/{id}/advance 提交 {"action":"SUBMIT","opinion":"设计复核完成","reference":"DV-201","expectedRevision":0}。遇 409 重新读取，再决定是否处理。公开示例账号仅供隔离试用，实际部署需移除初始化示例、替换密钥。

## BOM损耗与替代料成本情景 · 两期差异复核

**共用电脑交接：** 点击「结束本次核算」清除本页凭据、输入、基线和结果。接口返回 401 或 403 时也会清除。此操作不退出原业务系统；交接前请另行退出原系统并妥善处理已下载文件。

登录 [专项业务核算](/operations.html)，核算后点击「设为基线」，调整本期明细或日期，重新核算并点击「对照两期」。同一编号忽略大小写，按结论定位恶化、改善及持续异常，展开指标即可核对含损耗单位投入、额外损耗投入、混合单价、单位成品材料成本。支持按变化类型筛选、导出带原值和新值的 CSV。缺失不等于整改完成，改善也可能仍待复核。

登录后 POST `/api/operations-review/movement`，提交 `{"baseline":原核算输入,"current":本期核算输入}`（两份均使用 evaluate 的请求格式，整体 256 KiB 及原解析预算）。服务端独立重算，不接受外部指定结论；无审批或业务写入。页面基线只在本次会话中暂存，重新加载后清除。

**追溯录入变化：** 对照两期时，可按编号、核算变化、录入变化联合筛选。录入对照按编号匹配，数值按十进制比较，1.00 与 1 视为相同。核对日期单列，新增和缺失不推算输入差值。CSV 按当前筛选分别列出输入和输出，差值为本期减基线。指标未变化不代表原始输入相同。

## 本次升级：BOM损耗与替代料成本情景

核对主料替代比例、单位耗用及工艺良率，计算单位成品投入和候选材料成本，不发布BOM或替代料。

新增已认证的结构化录入工作台（`/operations.html`），支持批量核算、逐条结果依据、分级复核和CSV/完整JSON导出。结果由真实后端算法计算，不是预置演示数字。所有数值精确传递，不调用外部模型。

这是**只读核算**：不写库、不审批、不自动执行财务、签署、销毁或设备控制。输入条件满足不是执行授权。[算法、输入边界与接口说明](docs/OPERATIONS-REVIEW.md)。
## 本次升级：BOM用量与自引用预检

支持 UTF-8 CSV 文件/粘贴预检、物理行定位、批次重复业务键检查、模板下载和安全 CSV 导出。

- 父项与子项不能相同（不代表已做完整多层环检测）。

入口：`/preflight.html`（沿用现有后端认证）。预检不写库、不执行审批，也不替代主数据存在性、库存/余额锁定及正式入库事务校验。[规则、接口与边界说明](docs/BATCH-PREFLIGHT.md)。

[简体中文](README.md) | [English](README.en.md)

<p align="center">
  <img alt="Java 21" src="https://img.shields.io/badge/Java-21-315d7d?style=flat-square">
  <img alt="Spring Boot 4" src="https://img.shields.io/badge/Spring%20Boot-4.0-4d8069?style=flat-square">
  <img alt="Vue 3" src="https://img.shields.io/badge/Vue-3.5-3d789f?style=flat-square">
  <img alt="MySQL 8" src="https://img.shields.io/badge/MySQL-8.4-c97835?style=flat-square">
  <img alt="License" src="https://img.shields.io/badge/license-Non--Commercial-b45b36?style=flat-square">
</p>

ZhuaTech PLM 是由 **知华科技（上海如静知华信息科技有限公司）** 发布的产品生命周期管理系统社区源码版。项目采用 Java、Spring Boot、Vue 和 MySQL 构建，把产品、物料、BOM、技术文档、工程变更与研发任务放进同一条可追溯的数据链。

官网：[https://www.zhuatech.cn/](https://www.zhuatech.cn/)

> [!IMPORTANT]
> 本工程仅限个人学习、技术研究和非商业交流，**不得商用**。企业内部使用、交付、SaaS、培训收费、投标、咨询实施、二次销售等商业用途，均须事先取得上海如静知华信息科技有限公司书面授权。详细条款见 [LICENSE](LICENSE)。本许可含非商业限制，因此本项目准确定位为“社区源码版”，并非 OSI 认定的开源软件。

## 一张图理解这套系统

```text
市场需求 / 产品规划
          │
          ▼
  产品主数据 ───── 物料与分类编码
      │                   │
      ├──── EBOM / 版本基线 ──── 技术图文档
      │              │                 │
      └──────── 工程变更 ECR / ECN ────┘
                         │
                         ▼
               评审 → 实施 → 验证 → 关闭
```

这套项目适合作为 **PLM 开源项目、Java 产品生命周期管理系统、BOM 管理系统、工程变更管理、图文档管理、研发项目管理、Vue 企业后台、Spring Boot 前后端分离项目** 的学习与非商业研究样例。

## 界面档案

所有下列图片都来自本仓库前端的真实运行页面。

### 01 · 产品生命周期驾驶舱

从在管产品、受控物料、变更风险、文档发布率和数据健康度切入，帮助产品负责人快速定位研发数据问题。

![知华科技 PLM 产品生命周期驾驶舱](docs/images/plm-lifecycle-dashboard.png)

### 02 · 产品结构与多层级 BOM

产品基线、物料树和 BOM 明细在同一页面呈现，包含层级、版本、用量、来源、生效版本与替代评估状态。

![知华科技 PLM 产品结构与 BOM 管理](docs/images/plm-product-bom.png)

### 03 · 工程变更中心

覆盖草稿、技术评审、实施、验证和关闭过程，以风险和期限驱动 ECR/ECN 闭环。

![知华科技 PLM 工程变更中心](docs/images/plm-change-center.png)

### 04 · 工程师 H5 工作台

移动端聚焦个人待办、技术评审、文档校审、研发项目进度和扫码查询，适配手机与现场手持终端。

<p align="center"><img src="docs/images/plm-engineer-workbench.png" width="430" alt="知华科技 PLM 工程师 H5 工作台"></p>

## 能力地图

| 领域 | 当前社区版能力 | 使用角色 |
|---|---|---|
| 产品主数据 | 产品编码、型号、版本、生命周期阶段、负责人、发布状态 | 产品经理、产品工程师 |
| 物料中心 | 物料编码、分类、规格、单位、版本与受控状态 | 结构/电子工程师 |
| 产品结构 | 多层级 EBOM、父子物料、用量、来源、生效版本 | BOM 工程师 |
| 技术文档 | 规格书、图纸、测试规范、验证文件及版本状态 | 文控、研发工程师 |
| 工程变更 | ECR/ECN、变更类型、原因、风险、负责人、期限与状态推进 | 变更委员会、研发团队 |
| 移动工作台 | 个人待办、评审、项目进度、文档任务和扫码入口 | 研发工程师 |
| 身份权限 | JWT 登录；管理员、产品工程师、技术评审员角色 | 系统管理员 |
| 数据看板 | 生命周期分布、数据健康度、变更风险与文档动态 | 研发管理者 |

## 工程目录

```text
zhuatech-plm/
├── backend/                    # cn.zhuatech.plm · Spring Boot REST API
│   └── src/main/
│       ├── java/.../model      # 产品、物料、BOM、文档、工程变更
│       ├── java/.../service    # 领域查询与变更状态规则
│       └── resources/db        # Flyway MySQL 数据库版本
├── frontend/                   # Vue 3 + Vite 响应式前端
│   └── src/views/
│       ├── admin               # 产品数据管理后台
│       └── engineer            # 工程师 H5 工作台
├── docs/                       # 架构、接口、数据库和实机截图
├── compose.yaml                # MySQL + Java + Nginx 一键编排
├── LICENSE                     # 社区源码非商业许可
└── NOTICE                      # 公司署名与使用边界
```

## 启动方式

### Docker Compose（推荐）

```bash
cp .env.example .env
# 请先修改 .env 内的数据库密码和 JWT 密钥
docker compose up --build
```

打开 `http://localhost:8090`，后端接口位于 `http://localhost:8080/api`。

### 本地开发

环境要求：JDK 21、Maven 3.9+、Node.js 20+、MySQL 8.0+。

```bash
# 后端
cd backend
mvn spring-boot:run

# 前端（另开终端）
cd frontend
npm install
npm run dev
```

本地页面：

- 管理驾驶舱：`http://localhost:5173/admin/dashboard`
- 产品与 BOM：`http://localhost:5173/admin/products`
- 工程变更中心：`http://localhost:5173/admin/changes`
- 工程师 H5：`http://localhost:5173/engineer/workbench`

演示账号只用于本地示例，请勿用于生产：

| 角色 | 账号 | 密码 |
|---|---|---|
| 产品平台主管 | `admin` | `admin123` |
| 产品工程师 | `engineer` | `engineer123` |
| 技术评审员 | `reviewer` | `review123` |

接口设计见 [docs/api.md](docs/api.md)，数据库设计见 [docs/database.md](docs/database.md)，架构说明见 [docs/architecture.md](docs/architecture.md)。

## 版本边界

当前版本是一套可运行、可阅读、可继续研究的第一版，已实现核心领域模型、JWT 权限、Flyway 建表、演示数据、管理端/H5 和集成测试。生产化落地通常还需要：

- CAD 文件在线预览、签审、圈阅、水印和细粒度权限；
- MBOM/工艺路线、配置 BOM、选配规则和替代料生效策略；
- 变更委员会、电子签名、通知、超期升级和全量审计；
- 与 ERP、MES、SRM、QMS、CAD/CAE/EDA 软件的主数据及流程集成；
- 企业 SSO、对象存储、搜索引擎、消息队列、高可用和数据备份。

## 参与共建

提交代码前请阅读 [CONTRIBUTING.md](CONTRIBUTING.md) 和 [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md)。请勿在 Issue、日志、截图或提交中包含真实客户、产品、BOM、图纸、人员、密码、Token 或生产环境信息。

## 商业授权与深度定制

如需 PLM 私有化部署、产品数据治理、流程咨询、系统集成、国产化适配或深度开发定制，请联系 **知华科技（上海如静知华信息科技有限公司）**。

- 官网：[https://www.zhuatech.cn/](https://www.zhuatech.cn/)
- 也可扫描下方任一微信二维码咨询：

<p align="center">
  <img src="docs/images/zhuatech-wechat-consulting.png" width="300" alt="知华科技微信咨询二维码一">
  &nbsp;&nbsp;&nbsp;&nbsp;
  <img src="docs/images/zhuatech-wechat-consulting-2.png" width="300" alt="知华科技微信咨询二维码二">
</p>

---

<p align="center"><b>知华科技 · 让产品数据可靠，让研发协同有据可循</b><br><sub>Copyright © 2026 上海如静知华信息科技有限公司</sub></p>

## 工程变更影响闸门

`POST /api/plm/change-impact` 会把受影响零件、供应商、在制订单、安全关键属性和回退准备度汇总为风险分，给出 `PASS / REVIEW / BLOCK` 决策，并列出必须参与的工程、供应链、生产交付及质量安全评审。

安全关键且没有回退方案的变更会被阻断；该高风险路径已经写入集成测试。

## BOM 发布准备度

新增 `POST /api/plm/insights/bom-release`，检查物料批准、失效料替代、工程变更、成本偏差和合规文件，输出 `READY`、`REVIEW` 或 `BLOCK`。

## 设计成熟度阶段门

新增 `POST /api/plm/insights/design-maturity`，以设计交付物批准率、严重问题、样机通过率、需求覆盖率和供应商冻结状态形成可量化的成熟度评分，输出 `READY / REVIEW / BLOCK`。研发团队可在试制、定型和量产前统一识别缺口，并获得补齐交付物、关闭严重问题和冻结供应商设计等行动建议。

## 企业级工程变更发布阶段门

新增 `POST /api/enterprise/plm/engineering-change-release`，覆盖影响分析、BOM 校验、图纸基线、法规审批、严重偏差、供应商确认和回退方案，输出可审计的 `RELEASE / REVIEW / BLOCKED`。详见 [工程变更控制说明](docs/ENTERPRISE_ENGINEERING_CHANGE.md)。
