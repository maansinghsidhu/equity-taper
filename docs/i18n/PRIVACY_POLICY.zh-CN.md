# EquityTaper 隐私政策

**生效日期：** 2026 年 12 月 27 日  
**开发者：** Northfield Software LTD (`89 Queens Head Road, Birmingham, UK`)  
**联系邮箱：** `maanindersinghsidhu@gmail.com`

## 1. 核心隐私架构（离线优先）
EquityTaper 旨在作为一个**离线优先的房贷摊销、削减和再融资盈亏平衡工作台**。核心财务计算、摊销计划、一次性还款重构、PMI 取消预测、CSV 导出和品牌化 PDF 报告均在您的**设备本地 100% 执行**。

- 我们**不**要求创建账户或提供银行凭证即可使用 EquityTaper。
- 所有房贷档案、一次性还款事件和再融资方案均安全地存储在您设备内部的加密 Room 数据库和 Jetpack DataStore 首选项中。
- 未加密的 Android 自动备份（Android Auto Backup）不包含您的本地 Room 房贷数据库。

## 2. 可选云端功能与第三方服务
网络请求仅在您主动调用可选的在线功能时发生：

1. **可选的多设备云同步（Pro）：** 如果您选择使用 Google 凭据管理器（`Google 登录`）登录并点击**同步云端**，EquityTaper 将通过隔离的 Firebase Identity Platform 租户（`equity-taper-56ejh`）进行身份验证，并将加密的用户范围房贷 JSON 文档存储在我们的命名的 Cloud Firestore 数据库（`equity-taper`）中。只有您认证的账户才能读取或删除您的租户隔离记录。
2. **可选的 Gemini 2.5 Flash 结算单解析器（Pro）：** 如果您点击**提取条款**或**选择照片**，文本或所选图片将通过 Firebase AI Logic 通过 TLS 传输至谷歌的 Gemini 2.5 Flash 模型，其唯一目的是将结构化的本金、APR、托管、PMI、发起费和过户费数据解析并返回到您的设备。
3. **Google Play 计费：** 应用内订阅（`equitytaper_pro_monthly`、`equitytaper_pro_yearly`）和终身买断（`equitytaper_pro_lifetime`）严格由 Google Play 计费处理。Northfield Software LTD 绝不会接收或存储您的支付卡详细信息。

## 3. 零广告与零行为追踪
EquityTaper 包含**零第三方广告 SDK**、零跨应用追踪标识符以及零隐藏遥测收集器。

## 4. 数据导出、保留与删除
- **导出：** 您可以随时将摊销计划导出为 CSV/PDF，或将您的工作台备份为本地 JSON。
- **删除：** 在本地删除贷款会立即清除其计划和再融资报价。卸载 EquityTaper 将擦除所有本地 Room 和 DataStore 数据。如需请求删除可选的云同步记录，请发送电子邮件至 `maanindersinghsidhu@gmail.com`。

## 5. 联系我们
如果您有关于隐私的问题，请联系 **Northfield Software LTD**（`89 Queens Head Road, Birmingham, UK`），邮箱：`maanindersinghsidhu@gmail.com`。
