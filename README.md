# HXCS 玩家互传插件

一个基于 Paper 1.21 的 Minecraft 玩家互相传送（TPA）插件。配备精美直观的 GUI 菜单、聊天框可点击交互与音效反馈，为玩家提供舒适、流畅的互传体验。

---

## 截图展示
<img width="407" height="269" alt="Image" src="https://github.com/user-attachments/assets/066baa6a-98c7-461e-bc99-f3b5eff27155" />

<img width="389" height="78" alt="Image" src="https://github.com/user-attachments/assets/872ad6c7-0f4e-46d0-a9ac-25f20fb89f8f" />

<img width="468" height="75" alt="Image" src="https://github.com/user-attachments/assets/fde4830d-75cc-409b-a1b2-986805e3978e" />

---

## ✨ 主要功能

- **可视化 GUI 菜单**：采用箱子菜单，使用灰色玻璃板进行美观分隔与装饰。
- **玩家头颅列表**：首页实时列出所有在线玩家的专属头颅：
  - **左键点击**：请求传送到该玩家身边 (`TPA`)。
  - **右键点击**：请求将该玩家传送到你身边 (`TPAHERE`)。
- **便捷翻页功能**：使用弓箭纹理作为翻页键，支持多页玩家列表流畅浏览。
- **限时请求机制**：传送请求在 60 秒内有效，超时将自动失效并通知双方。
- **可点击聊天交互**：收到请求时，目标玩家的聊天框会显示带格式的提示音效，可直接点击高亮的 `[✔ 同意]` 或 `[✖ 拒绝]` 按钮。
- **完善的反馈与音效**：拒绝请求后向发起者发送失败提示与音效，成功后执行异步安全传送并播放传送音效。
- **异步安全传送**：利用 Paper 1.21 原生的异步传送 API，有效防止服务器卡顿。

---

## 📋 命令与权限

| 命令 | 说明 | 别名 | 权限 |
| :--- | :--- | :--- | :--- |
| `/hxcs` | 打开玩家互传菜单 | `/tpa`、`/tpmenu` | 默认所有玩家可用 |

---

## 🔧 依赖与兼容

* **服务端**：Paper 1.21.x（或兼容分支）
* **Java**：21

---

## 📬 反馈与贡献

如有问题或建议，欢迎访问 [HXCS GitHub 仓库](https://github.com/Ether-Cats/HXCS) 提交 [Issue](https://github.com/Ether-Cats/HXCS/issues) 或 Pull Request。
