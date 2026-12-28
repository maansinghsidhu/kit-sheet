# 隐私政策 — KitSheet

**开发者:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**地址:** 89 Queens Head Road, Birmingham, UK  
**软件包名:** `com.northfield.kitsheet`  
**生效日期:** 2026年12月28日

## 1. 离线优先存储
KitSheet 使用 Android Room 和 DataStore 将您的派力肯箱库存、装备序列号、日薪费率以及拍摄通告单本地存储在您的设备上。使用核心功能无需创建账户或登录。

## 2. 相机权限
`android.permission.CAMERA` 仅在您打开应用内的序列号与箱子扫描仪拍摄装备标签或箱内物品时使用。除非您在 Pro 模式下显式触发 Gemini AI 分析，否则照片绝不会被上传。

## 3. 可选云同步与 Gemini AI (Pro)
如果您选择在 Pro 设置中登录 Google，您的数据将通过 Firebase Identity Platform (`kit-sheet-mjbgx`) 进行身份验证，并仅同步至您在 Cloud Firestore (`kit-sheet`) 中的私有用户记录中。使用 Gemini AI 简报或箱子照片提取时，提交的文本或图片将通过 Firebase AI Logic (`gemini-2.5-flash`) 进行处理，其目的仅为返回结构化的通告单或序列号数据。

## 4. 购买与广告
应用内订阅和终身买断均通过 Google Play 计费（Google Play Billing）安全处理。KitSheet **不包含任何第三方广告 SDK**，也 **无任何行为追踪**。

## 5. 联系方式与数据删除
如需请求删除云同步记录或咨询隐私相关问题，请发送电子邮件至 `maanindersinghsidhu@gmail.com`。
