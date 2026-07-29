const pw = require('playwright');

/**
 * 对指定 URL 做全页截图
 * 用法: node screenshot.js <url> <outputPath> [viewportWidth]
 */
const url = process.argv[2] || 'http://127.0.0.1:9999/index.html';
const output = process.argv[3] || './screenshot.png';
const width = parseInt(process.argv[4] || '414', 10);

(async () => {
  const browser = await pw.chromium.launch({
    headless: true,
    executablePath: '/usr/bin/google-chrome',
    args: ['--no-sandbox', '--disable-setuid-sandbox']
  });
  const page = await browser.newPage({ viewport: { width, height: 896 } });
  await page.goto(url, { waitUntil: 'networkidle', timeout: 15000 });
  await page.waitForTimeout(500);
  await page.screenshot({ path: output, fullPage: true });
  await browser.close();
  console.log(`Screenshot saved to ${output} (${width}px wide)`);
})().catch(e => {
  console.error('Screenshot failed:', e.message);
  process.exit(1);
});
