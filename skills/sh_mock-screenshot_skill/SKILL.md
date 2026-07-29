---
name: sh_mock-screenshot_skill
description: 使用前端项目的 mock 数据和源码样式，通过 Playwright 生成高保真产品页面截图。适用场景：(1) 需要快速可视化某个产品页面的 UI 效果 (2) 用 mock 数据模拟真实页面状态 (3) 给非技术同事展示产品页面效果 (4) 需要基于 mock 数据做 UI review 或演示。触发关键词：mock截图、生成页面截图、模拟页面、用mock数据渲染页面、playwright截图、可视化mock数据。
---

# Mock 数据截图技能

用前端项目的 mock 数据 + 源码组件样式，通过 Playwright 生成高保真产品页面截图。

## 核心原则

**源码才是真相。** 不要凭想象写样式——去读 `src/pages/<模块>/` 下的 `.less`、`.css` 文件和 `.jsx`/`.tsx` 组件，从里面提取真实的颜色、字号、间距、布局。

**mock 数据是骨架，样式是血肉。** mock 提供了数据结构，但如果不按源码样式渲染，出来的页面和实际产品对不上，就失去了截图的意义。

## 工作流程

### 第一步：找到 mock 数据

在 `repos/businessweb/mock/` 下搜索相关 mock 文件：

```bash
find repos/businessweb/mock -iname "*关键词*"
```

常见位置：
- `mock/json/repayment/` — 还款相关
- `mock/json/dcp/` — 还享花相关
- `mock/json/dcpBill/` — 还享花账单
- `mock/hbloandeal/` — 借款交易

读取 2-3 个最相关的 mock 文件，理解数据结构。

### 第二步：找到源码样式

在 `repos/businessweb/src/pages/<模块>/` 下查找组件文件和样式：

```bash
# 找到页面目录
find repos/businessweb/src/pages -maxdepth 1 -type d | grep -i 关键词

# 找到所有样式文件
find repos/businessweb/src/pages/<模块> -name "*.less" -o -name "*.css"
```

**必须读取的文件：**
1. 主页面的 `index.less`（整体布局、背景色等）
2. 核心子组件的 `*.less`（卡片、列表项、按钮、标签等）
3. 主页面的 `index.jsx`（了解组件结构和 DOM 层级）

**提取关键样式值：** 颜色（主色、背景、文字）、字号（标题、金额、标签）、间距（margin、padding）、圆角、按钮尺寸等。

### 第三步：构建 HTML 页面

在项目中找个合适位置存放，推荐：

```
# 开发调试用
repos/businessweb/mock/json/<模块>/index.html

# 最终交付用
docs/<模块>-mock页面.html
```

**HTML 构建要点：**

1. **样式对齐源码**——直接从 LESS 提取的数值做适当缩放。项目通常基于 750px 设计稿，在 414px 视口下大约缩放为 `设计值 / 1.81`

2. **数据结构映射**——mock JSON 的字段名可能和页面 V3 版本的字段名不同，需要做映射。比如：
   - 旧版 `pendingDetailCards[].leftAmountStr` → 新版 `billRepayInfoList[].repayAmtStr`
   - 旧版 `specialTags` → 新版分散到 `exceedDaysTag`、`rebateDesc` 等字段

3. **页面必须独立可运行**——所有 CSS 和 JS 都内联，不依赖外部文件。mock 数据作为 JS 对象直接嵌入脚本中。

4. **关键 UI 元素不能遗漏：**
   - 导航栏（标题、返回按钮）
   - 通知/警告横幅
   - Tab 切换栏
   - 顶部汇总卡片（金额、笔数、描述）
   - 账单列表（每笔含资产标识、标题、分期详情、标签、还款按钮）
   - 底部状态文字
   - 弹窗交互（确认还款等）

5. **颜色体系严格遵循源码：**
   - 主蓝色：`#1d96e5`
   - 红色（逾期）：`#e02020`
   - 页面背景：`#f8f9fd`
   - 通知栏背景：`#edf7fd`
   - 绿色（灵活还款）：`#4fb662`

### 第四步：用 Playwright 截图

**Prerequisites：**
```bash
npm install -g playwright
npx playwright install chromium
```

**截图脚本**（保存为 `/tmp/repay-shot.js`）：
```javascript
const pw = require('playwright');
(async () => {
  const browser = await pw.chromium.launch({
    headless: true,
    executablePath: '/usr/bin/google-chrome', // 如系统 Chrome 已安装
    args: ['--no-sandbox', '--disable-setuid-sandbox']
  });
  const page = await browser.newPage({ viewport: { width: 414, height: 896 } });
  await page.goto('http://127.0.0.1:9999/index.html', { waitUntil: 'networkidle', timeout: 10000 });
  await page.waitForTimeout(500);
  await page.screenshot({
    path: 'docs/<模块>-mock截图.png',
    fullPage: true
  });
  await browser.close();
  console.log('Screenshot saved!');
})();
```

**执行：**
```bash
# 确保 HTTP server 在页面目录运行
cd repos/businessweb/mock/json/<模块>
python3 -m http.server 9999 &

# 执行截图
NODE_PATH="$HOME/.npm-global/lib/node_modules" node /tmp/repay-shot.js
```

### 第五步：核对和交付

截图完成后，对照 mock 数据和源码检查：
- 金额、日期、笔数是否正确映射
- 逾期/正常/禁用等状态是否通过颜色和标签正确表达
- 是否有遗漏的 UI 元素（如协商标签、免息标签等）

最终文件放到 `docs/` 目录下，便于查找和分享。

## 已知陷阱

1. **样式单位问题**——源码 LESS 中的 `px` 值通常是基于 750px 设计稿的物理像素，在 web 视口下需要缩放。不要直接抄过来用。

2. **背景图片缺失**——源码的 `cardBg.png`、`line.png` 等背景图不在 mock 目录中，用 CSS 渐变色替代即可——只要视觉效果接近就行，不需要一模一样。

3. **Playwright 安装权限**——全局安装可能需要 sudo。如果没有，先 `npm config set prefix ~/.npm-global`，安装后用 `NODE_PATH` 指定模块路径。

4. **HTTP Server 占用端口**——截图前确保 `python3 -m http.server` 在正确的目录运行且端口没有被占用。

5. **mock 数据格式差异**——项目的 mock JSON 可能是旧版 API 格式，和当前页面使用的 V3 API 字段名不同。需要仔细对比 mock 数据和页面组件的 props，手动做字段映射。
