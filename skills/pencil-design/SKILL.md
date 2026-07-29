---
name: pencil-design
description:自动化 Pencil设计流程，用于将用户需求转化为高质量的 UI设计稿。当用户需要创建移动端页面、表单、列表页、卡片布局等设计时使用。支持需求确认、模板驱动设计、组件库复用和设计质量检查。
---

# Pencil设计自动化 Skill

##触发条件

当用户提出以下类型的请求时激活：
- "设计一个XX页面/界面"
- "帮我出个图"
- "创建一个移动端页面"
- "设计表单/列表/卡片"
-任何涉及 UI设计、界面设计的请求

##核心工作流程

###第一步：需求澄清与确认

在开始设计前，必须完成需求确认清单：

**必答问题：**
1. **目标平台**：移动端优先（默认）还是桌面端？
2. **页面类型**：表单页 /列表页 /详情页 /仪表盘 /其他？
3. **核心功能**：这个页面主要用来做什么？
4. **关键字段/内容**：需要展示哪些信息？

**选答问题（如适用）：**
5. **品牌色调**：有特定颜色要求吗？（默认使用蓝色系）
6. **设计风格**：简约现代 /活泼生动 /专业商务？
7. **参考案例**：有类似产品或竞品参考吗？

**输出格式：**
```
📋设计需求确认单
━━━━━━━━━━━━━━━━━━━━━
目标平台：[移动端/桌面端]
页面类型：[表单/列表/详情/仪表盘]
核心功能：[一句话描述]
关键字段：[列出所有字段]
设计偏好：[颜色/风格/参考]
━━━━━━━━━━━━━━━━━━━━━
请确认以上需求是否正确？[Y/N]
```

###第二步：执行设计流程

需求确认后，按以下步骤执行：

####2.1读取你的设计规范

Skill已配置你的本地规范文档，位于：
- `references/设计规范文档-全局样式.md`
- `references/设计规范文档-布局与间距.md`
- `references/按钮组件设计规范.md`
- `references/导航栏组件设计规范.md`
- `references/列表组件设计规范.md`
- `references/分割线组件设计规范.md`

**操作：**根据页面类型，读取对应的规范文档。

####2.2确定并加载模板

Skill已配置你的本地模板，根节点 ID如下：

|模板 |根节点 ID |适用场景 |
|------|----------|---------|
| mobile_screen.pen | ed5Lu |首页/仪表盘/自定义页面 |
| form_page.pen |1vJNP |登录页/注册页/表单页 |
| list_page.pen | h9f43 |列表页/订单页/消息页 |
| card_layout.pen | VegRe |卡片布局/功能入口 |

**操作流程：**
```javascript
//1.打开目标文档（新建或现有）
open_document("new")

//2.复制模板到新文档
batch_design({
 operations: `
 //从模板复制整个屏幕结构
 screen=C("模板根节点ID", document, {})
 `
})

//3.读取模板结构以了解可定制部分
batch_get({
 nodeIds: ["screen-id"],
 readDepth:3
})
```

####2.3应用设计规范并填充内容

基于你的规范修改模板：
```javascript
//修改标题
U(screen+"/titleText", {content: "页面标题"})

//修改颜色（基于你的色彩规范）
U(screen+"/primaryButton", {fill: "#你的主色"})

//添加表单字段
formItem=I(screen+"/formContainer", {type: "ref", ref: "输入框组件ID"})
```

####2.4质量检查与验证

-对照 `references/checklist.md`进行检查
-生成截图验证最终效果

###第三步：交付与迭代

-展示设计截图供用户确认
-收集反馈并记录修改点
-执行修改后重新验证

##可用资源

|文件 |用途 |何时读取 |
|------|------|----------|
| [references/workflow.md](references/workflow.md) |详细工作流程指南 |需要深入了解步骤时 |
| [references/design-specs.md](references/design-specs.md) |设计规范详解 |开始设计前 |
| [references/templates.md](references/templates.md) |模板选择指南 |确定页面类型后 |
| [references/checklist.md](references/checklist.md) |质量检查清单 |设计完成后 |

##快速参考

**常用工具调用：**
```javascript
//获取编辑器状态
get_editor_state()

//打开模板
open_document("/path/to/template.pen")

//批量设计操作
batch_design({
 operations: `
 header=I("parent", {type: "frame", layout: "vertical"})
 title=I(header, {type: "text", content: "标题"})
 `
})

//生成截图验证
get_screenshot({ nodeId: "screen-id" })
```

**模板路径：**
-移动端页面：`assets/templates/mobile_screen.pen`
-表单页：`assets/templates/form_page.pen`
-列表页：`assets/templates/list_page.pen`
-卡片布局：`assets/templates/card_layout.pen`
