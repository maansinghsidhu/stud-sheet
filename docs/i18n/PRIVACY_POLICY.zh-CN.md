# 隐私政策 — StudSheet (`com.northfield.studsheet`)

**生效日期:** 2026年12月27日  
**开发者:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**地址:** 89 Queens Head Road, Birmingham, UK  
**在线政策链接:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#stud-sheet

## 1. 本地优先离线运行
StudSheet 默认 100% 离线运行。所有石膏板估算、洞口尺寸、骨架计算、自定义价目表及项目历史均本地存储在您设备的 Room SQLite 和 Android DataStore 中。我们不要求注册账号，StudSheet 也不包含任何广告 SDK 或第三方分析跟踪器。

## 2. 可选 Google 登录与云端团队同步 (Pro)
如果您选择通过 Google Credential Manager 登录以在多台设备间同步项目，StudSheet 将使用 Firebase Identity Platform（租户 `stud-sheet-wo23f`）进行身份验证，并将您同步的估算记录仅存储在 Cloud Firestore (`stud-sheet`) 中您私有的 `users/{uid}` 路径下。您可以随时退出登录，本地数据保持完整。

## 3. 可选 AI 平面图与墙面照片提取 (Pro)
当您通过零权限 Android 照片选择器 (`PickVisualMedia`) 选择平面图或龙骨墙照片时，StudSheet 仅将该选定图像发送至 Firebase AI Logic (`gemini-2.5-flash`) 以提取房间尺寸和洞口。StudSheet 不会请求广泛的 `READ_MEDIA_IMAGES` 或 `CAMERA` 权限。

## 4. Google Play 计费
应用内订阅和永久解锁均由 Google Play 计费独家处理。Northfield Software LTD 绝不会接收或存储您的支付卡详细信息。

## 5. 联系方式与数据删除
如需请求删除已同步的云端数据或询问隐私相关问题，请联系 `maanindersinghsidhu@gmail.com`。
