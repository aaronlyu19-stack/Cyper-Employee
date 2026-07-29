#设计规范详情

##如何使用本地设计规范

###方式一：直接编辑本文档（推荐）

将此文件内容替换为你团队的设计规范，包括：
1.色彩系统 -替换为品牌色值
2.字体系统 -替换为品牌字体
3.间距系统 -根据设计稿调整
4.组件规范 -定义按钮、输入框等样式

###方式二：引用外部规范文档

如果你有现有的设计规范文档（如 VI手册），可以：

1.**放置 PDF/图片到 assets目录：**
```
assets/
├── design-system/
│ ├── color-palette.pdf #色彩规范
│ ├── typography.pdf #字体规范
│ └── components.pdf #组件规范
```

2.**在 Skill中读取：**
```javascript
//使用 Read工具读取 PDF内容
Read({ file_path: "assets/design-system/color-palette.pdf" })
```

###方式三：使用 Pencil变量系统

如果你的模板使用了 Pencil变量，可以直接设置：
```javascript
set_variables({
 variables: {
 "$primary-color": { value: "#6366F1" },
 "$font-family": { value: "Outfit" },
 "$spacing-unit": { value:8 }
 }
})
```

---

##默认设计规范参考

以下内容作为通用规范参考，请根据你的实际需求修改：

##一、布局系统

###1.1响应式断点

|设备类型 |断点范围 |目标设备 |
|---------|---------|---------|
|移动端 |375px -428px | iPhone SE/12/14 Pro Max |
|平板端 |768px -1024px | iPad Mini/Air/Pro |
|桌面端 |1280px -1920px |笔记本/显示器 |

###1.2间距系统

**基础单位**:8px

| Token |数值 |使用场景 |
|-------|------|---------|
| space-xs |4px |图标与文字间距、紧凑内联元素 |
| space-sm |8px |小组件间距、列表项间距 |
| space-md |16px |卡片内边距、表单字段间距 |
| space-lg |24px |区块间距、模块分隔 |
| space-xl |32px |大模块间距、页面级分隔 |
| space-2xl |48px | Section间距、重要内容分隔 |
| space-3xl |64px |页面Section大间距 |

###1.3网格系统

**12列网格**
- Gutter:16px (移动端) /24px (桌面端)
- Margin:16px (移动端) /24px (平板) /32px (桌面)
- Column:流体宽度，基于百分比

**常用布局模式**
```
全宽:12列 (100%)
半宽:6列 (50%)
三分之一:4列 (33.33%)
四分之一:3列 (25%)
三分之二:8列 (66.67%)
```

##二、色彩系统

###2.1主色调

| Token |色值 |用途 |
|-------|------|------|
| primary-50 | #EEF2FF |最浅背景 |
| primary-100 | #E0E7FF |浅色背景 |
| primary-200 | #C7D2FE |边框高亮 |
| primary-300 | #A5B4FC |禁用状态 |
| primary-400 | #818CF8 |次要强调 |
| primary-500 | #6366F1 |主按钮、链接 |
| primary-600 | #4F46E5 |悬停状态 |
| primary-700 | #4338CA |按下状态 |
| primary-800 | #3730A3 |深色强调 |
| primary-900 | #312E81 |最深色 |

###2.2中性色

| Token |色值 |用途 |
|-------|------|------|
| gray-50 | #F9FAFB |页面背景 |
| gray-100 | #F3F4F6 |卡片背景 |
| gray-200 | #E5E7EB |分割线、边框 |
| gray-300 | #D1D5DB |禁用边框 |
| gray-400 | #9CA3AF |占位符文字 |
| gray-500 | #6B7280 |次要文字 |
| gray-600 | #4B5563 |正文文字 |
| gray-700 | #374151 |标题文字 |
| gray-800 | #1F2937 |深色标题 |
| gray-900 | #111827 |最深文字 |

###2.3功能色

| Token |色值 |用途 |
|-------|------|------|
| success-500 | #10B981 |成功状态 |
| warning-500 | #F59E0B |警告状态 |
| error-500 | #EF4444 |错误状态 |
| info-500 | #3B82F6 |信息提示 |

##三、字体系统

###3.1字体族

**中文优先栈**
```css
font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, "Noto Sans SC", "PingFang SC", "Microsoft YaHei", sans-serif;
```

###3.2字号规范

| Token |大小 |行高 |字重 |用途 |
|-------|------|------|------|------|
| text-xs |12px |16px |400 |标签、辅助说明 |
| text-sm |14px |20px |400 |次要文字、按钮 |
| text-base |16px |24px |400 |正文默认 |
| text-lg |18px |28px |500 |小标题 |
| text-xl |20px |28px |600 |卡片标题 |
| text-2xl |24px |32px |600 |区块标题 |
| text-3xl |30px |36px |700 |页面标题 |
| text-4xl |36px |40px |700 |大标题 |

###3.3字重规范

| Token |数值 |用途 |
|-------|------|------|
| font-normal |400 |正文 |
| font-medium |500 |强调文字 |
| font-semibold |600 |小标题、按钮 |
| font-bold |700 |大标题 |

##四、圆角系统

| Token |数值 |用途 |
|-------|------|------|
| radius-none |0 |无圆角 |
| radius-sm |4px |小标签、紧凑元素 |
| radius-md |8px |按钮、输入框 |
| radius-lg |12px |卡片、弹窗 |
| radius-xl |16px |大卡片、模态框 |
| radius-2xl |24px |特殊容器 |
| radius-full |9999px |圆形、胶囊形 |

##五、阴影系统

| Token |阴影值 |用途 |
|-------|--------|------|
| shadow-sm |01px2px rgba(0,0,0,0.05) |轻微提升 |
| shadow-md |04px6px rgba(0,0,0,0.1) |卡片默认 |
| shadow-lg |010px15px rgba(0,0,0,0.1) |悬浮元素 |
| shadow-xl |020px25px rgba(0,0,0,0.15) |下拉菜单 |
| shadow-2xl |025px50px rgba(0,0,0,0.25) |模态框 |

##六、组件规范

###6.1按钮 (Button)

**尺寸规范**
|尺寸 |高度 |水平内边距 |字号 |
|------|------|-----------|------|
| sm |32px |12px |14px |
| md |40px |16px |14px |
| lg |48px |24px |16px |

**变体规范**
- **Primary**:填充主色背景，白色文字
- **Secondary**:白色背景，主色边框和文字
- **Ghost**:透明背景，悬停时显示背景
- **Danger**:红色系，用于删除操作

###6.2输入框 (Input)

**基础样式**
-高度:40px (标准) /48px (大号)
-内边距:12px16px
-边框:1px solid gray-300
-圆角: radius-md (8px)
-聚焦边框: primary-500
-错误边框: error-500

**状态样式**
-默认: gray-300边框
-聚焦: primary-500边框 +轻微阴影
-禁用: gray-100背景 + gray-400文字
-错误: error-500边框 + error-50背景

###6.3卡片 (Card)

**基础样式**
-背景: white
-圆角: radius-lg (12px)
-阴影: shadow-md
-内边距: space-lg (24px)

**变体**
- **Default**:白色背景 +阴影
- **Outlined**:透明背景 +边框
- **Elevated**:更强的阴影

###6.4导航栏 (Navbar)

**顶部导航**
-高度:64px
-背景: white /半透明毛玻璃
-阴影: shadow-sm (滚动后)
- Logo区域:左对齐
-导航链接:居中或右对齐
-操作按钮:右对齐

**底部导航 (移动端)**
-高度:56px + safe-area-inset-bottom
-背景: white
-上边框:1px solid gray-200
-图标 +文字组合
-选中状态: primary-500

###6.5列表 (List)

**基础列表项**
-高度:56px (单行) /72px (双行)
-内边距:16px horizontal
-分隔线:1px solid gray-200 (可选)
-悬停背景: gray-50

**复杂列表项**
-左侧:图标/头像 (40px)
-中间:主标题 +副标题
-右侧:操作按钮/时间/状态

##七、动效规范

###7.1过渡时长

| Token |时长 |用途 |
|-------|------|------|
| duration-fast |150ms |微交互、按钮反馈 |
| duration-normal |200ms |标准过渡 |
| duration-slow |300ms |较大元素变化 |
| duration-slower |500ms |页面切换 |

###7.2缓动函数

| Token |曲线 |用途 |
|-------|------|------|
| ease-default | ease-in-out |标准过渡 |
| ease-in | ease-in |元素退出 |
| ease-out | ease-out |元素进入 |
| ease-bounce | cubic-bezier(0.68, -0.55,0.265,1.55) |弹性效果 |

###7.3常用动画

**淡入淡出**
```css
opacity:0 →1
duration:200ms
easing: ease-out
```

**滑入**
```css
transform: translateY(10px) → translateY(0)
opacity:0 →1
duration:300ms
easing: ease-out
```

**缩放弹出**
```css
transform: scale(0.95) → scale(1)
opacity:0 →1
duration:200ms
easing: ease-bounce
```
