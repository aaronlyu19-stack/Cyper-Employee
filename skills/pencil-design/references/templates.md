#模板使用指南

##配置本地模板（重要）

###第一步：放置模板文件

将你的 `.pen`模板文件放到 Skill的 assets目录：

```
.claude/skills/pencil-design/
├── assets/
│ └── templates/
│ ├── mobile_screen.pen #移动端标准屏幕
│ ├── form_page.pen #表单页面
│ ├── list_page.pen #列表页面
│ └── card_layout.pen #卡片布局
```

###第二步：获取模板根节点 ID

每个模板文件都有一个根节点 ID，需要记录并在 Skill中使用：

1.打开模板文件：`open_document("assets/templates/form_page.pen")`
2.获取编辑器状态：`get_editor_state()`
3.查看返回的根节点 ID（如 `"ed5Lu"`、`"1vJNP"`等）
4.将 ID记录在下方的模板配置表中

###第三步：更新模板配置表

在下方记录你的模板根节点 ID：

|模板文件 |用途 |根节点 ID（填写你的） |
|---------|------|---------------------|
| mobile_screen.pen |移动端标准屏幕 |待填写 |
| form_page.pen |表单页面 |待填写 |
| list_page.pen |列表页面 |待填写 |
| card_layout.pen |卡片布局 |待填写 |

---

##使用模板的工作流程

###1.读取模板结构（不编辑）

```javascript
//根据选择的模板，读取其结构
batch_get({
 filePath: "assets/templates/form_page.pen",
 nodeIds: ["模板根节点ID"],
 readDepth:3
})
```

###2.复制模板到新文档

**方式一：复制整个模板**
```javascript
//打开目标文档
open_document("new")

//复制模板根节点到目标文档
batch_design({
 operations: `
 //从模板复制到当前文档
 screen=C("模板根节点ID", document, {})
 `
})
```

**方式二：只复制需要的部分**
```javascript
//复制特定组件
batch_design({
 operations: `
 //复制状态栏
 statusBar=C("状态栏节点ID", document, {})

 //复制导航栏
 navBar=C("导航栏节点ID", document, {})

 //复制内容区并修改
 content=C("内容区节点ID", document, {
 //覆盖子元素
 descendants: {
 "titleText": { content: "新标题" }
 }
 })
 `
})
```

###3.应用设计规范

复制模板后，应用你的设计规范：

```javascript
//替换颜色变量
replace_all_matching_properties({
 parents: ["screen-id"],
 properties: {
 fill: [{ from: "#旧颜色", to: "#新颜色" }],
 fontFamily: [{ from: "旧字体", to: "新字体" }]
 }
})
```

---

##可用模板文件

###1. mobile_screen.pen -移动端页面模板
用途：手机端界面设计

**结构组成：**
- StatusBar:状态栏（时间、信号、电量）
- NavigationBar:导航栏（标题、返回按钮）
- ContentArea:内容区域（可滚动）
- BottomBar:底部操作栏/Tab栏

**使用场景：**
-首页/仪表盘
-列表页
-详情页
-表单页
-个人中心

---

###2. form_page.pen -表单页面模板
用途：数据录入和提交表单

**结构组成：**
- FormHeader:表单标题和说明
- FormBody:表单项容器
 - InputField:输入框组件
 - SelectField:选择器组件
 - DatePicker:日期选择器
 - TextArea:多行文本
- FormActions:操作按钮区（提交、取消、重置）

**使用场景：**
-登录/注册
-信息填写
-搜索筛选
-配置设置

---

###3. list_page.pen -列表页面模板
用途：数据列表展示

**结构组成：**
- ListHeader:列表标题和统计
- FilterBar:筛选条件栏
- ListContent:列表内容区
 - ListItem:列表项（可复用）
 - EmptyState:空状态提示
- Pagination:分页控件

**使用场景：**
-商品列表
-订单列表
-消息列表
-用户列表

---

###4. card_layout.pen -卡片布局模板
用途：卡片式内容展示

**结构组成：**
- CardContainer:卡片容器（网格/瀑布流）
- CardItem:单个卡片
 - CardImage:卡片图片
 - CardContent:卡片内容
 - CardActions:卡片操作

**使用场景：**
-商品卡片
-文章卡片
-图片画廊
-功能入口

---

##模板选择决策树

```
开始
 │
 ├─需要数据录入？ ──是──→ form_page.pen
 │否
 ├─展示多条数据？ ──是──→ list_page.pen
 │否
 ├─卡片式布局？ ──是──→ card_layout.pen
 │否
 └─通用页面 ───────→ mobile_screen.pen
```

---

##模板加载规范

###必须检查项
- [ ]模板文件存在且可读
- [ ]理解模板结构和命名规范
- [ ]确认模板的组件引用关系
- [ ]检查模板变量和主题设置

###模板定制原则
1. **保持结构完整性**：不删除模板的核心结构层
2. **内容替换**：将占位内容替换为实际设计内容
3. **样式继承**：优先使用模板预设的样式系统
4. **组件复用**：使用模板中定义的组件实例
