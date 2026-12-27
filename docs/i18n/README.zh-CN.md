# EquityTaper

**EquityTaper** 是由 **Northfield Software LTD** 开发的专业级按揭分期偿还（Amortization）、双周压减（Biweekly Curtailment）和再融资盈亏平衡工作台。

## 概述

EquityTaper 专为希望缩短房贷分期年限、模拟 lump-sum 提前还款、追踪 PMI（房贷保险）取消时间以及计算准确再融资盈亏平衡点的房主设计，所有操作均在本地完全私密地进行，无需任何银行凭证。

## 核心功能

- **精确到分的摊销引擎**：精确的 BigDecimal 摊销计划建模，支持固定利率和调整利率按揭。
- **双周及一次性还款模拟器**：通过可选的付款重构模拟双周削减和一次性本金偿还，直观查看缩短的月数和节省的利息。
- **自动 PMI 取消追踪**：自动追踪和通知 78% 和 80% LTV（贷款价值比）阈值，以便取消房贷保险。
- **NPV 再融资盈亏平衡分析仪**：计算考虑了过户费、折扣点数和新 APR 的真实净现值盈亏平衡点。
- **Gemini 2.5 Flash 文档解析器**：利用 AI 将贷款估算表（Loan Estimate）和最终结算单（Closing Disclosure）直接解析为结构化分期输入。
- **Glance 小部件与快捷方式**：主屏幕小部件和应用快捷方式，可即时访问分期计算器。
- **隐私第一**：100% 离线优先执行，无强制登录，支持通过 Firebase 进行可选的安全多设备同步。
- **零广告**：纯净、无干扰的专业级工作台体验。

## 功能对照表

| 功能 | 免费版 (Free) | 专业版 (Pro) |
| :--- | :---: | :---: |
| 精确到分的摊销及双周计算器 | ✅ | ✅ |
| 双曲线本金与利息图表 | ✅ | ✅ |
| 单贷款一次性还款重构与 PMI 估算器 | ✅ | ✅ |
| 30 年逐月摊销 CSV 导出 | ✅ | ✅ |
| Gemini 2.5 Flash 贷款估算与结算单解析器 | ❌ | ✅ |
| 多设备安全云同步（Firebase Auth + Firestore） | ❌ | ✅ |
| 多出借人再融资与点数盈亏平衡矩阵 | ❌ | ✅ |
| 品牌化客户/经纪人 PDF 计划导出 | ❌ | ✅ |

## 隐私政策

有关数据收集和隐私的详细信息，请查阅[隐私政策](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#equity-taper)。

## 构建说明

在本地构建调试版 APK：

```bash
./gradlew assembleDebug
```

## 许可证

Copyright © 2026 Northfield Software LTD. 根据 Apache-2.0 许可证授权。
