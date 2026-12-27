# StudSheet (`com.northfield.studsheet`)

**几秒钟内完成石膏板、腻子、胶带及木质/轻钢龙骨骨架估算。**

StudSheet 是一款为干墙施工人员、批灰工、木工和总承包商量身定制的商用级 Android 估算应用，采用 Kotlin、Jetpack Compose、Material 3、Room、DataStore、Jetpack Glance、Google Play Billing v8、Firebase AI Logic (`gemini-2.5-flash`) 以及基于租户隔离的 Cloud Firestore 同步构建。

## 核心功能

- **100% 离线免费版**：无登录门槛、无广告，支持按房间进行石膏板数量统计（`4x8`, `4x9`, `4x10`, `4x12`），具备横贴与竖贴排布优化及洞口扣除功能。
- **交互式墙面立面图画布**：直接点击按比例缩放的蓝图网格来放置或检查门窗，支持 `16英寸`/`24英寸` 中到中龙骨间距及错缝排布。
- **USG 1-5 级饰面计算**：腻子膏桶（`4.5 gal`）、纸带/网格带、`8/10/12英尺` 护角条及粗/细自攻螺丝用量统计（`~1.25/sq ft`）。
- **木质与轻钢龙骨骨架**：`2x4`/`2x6` 木方及 `3-5/8英寸`/`6英寸` (`25ga`/`20ga`) 轻钢骨架计算（含顶底轨/板、主/侧/短龙骨及过梁木方）。
- **原生 Android 超能力**：静态应用快捷方式（*新建石膏板房间*、*轻钢龙骨墙*、*腻子与胶带检查*）、CSV 共享导入以及 Jetpack Glance 桌面小组件。
- **专业版 (Google Play Billing v8)**：多模态 AI 平面图与龙骨墙照片提取器 (`gemini-2.5-flash`)、品牌化客户报价 PDF 提案书、自定义建材价目表，以及可选的多设备 Google 登录 + Firestore 同步。

## 云端构建与发布

所有构建、Spotless、Detekt、Android Lint、Robolectric Compose UI 测试、R8 全模式混淆裁剪、16 KB 对齐检查、KVM Maestro E2E 流程以及签名 Play AAB 验证均在 GitHub Actions 上运行。

- **隐私政策**: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#stud-sheet
- **开发者**: Northfield Software LTD (`maanindersinghsidhu@gmail.com`)
