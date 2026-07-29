// script/serveTar.js

const http = require('http');
const fs = require('fs');
const path = require('path');
const os = require('os');
const qrcode = require('qrcode');
const packageJson = require('../package.json');

const PORT = 8080; // 您可以根据需要更改端口
const zipDir = path.join(process.cwd(), 'zip');

function getLocalIp() {
  const interfaces = os.networkInterfaces();
  for (const name of Object.keys(interfaces)) {
    for (const iface of interfaces[name]) {
      // 跳过内部地址 (i.e. 127.0.0.1) 和非 IPv4 地址
      if (iface.family === 'IPv4' && !iface.internal) {
        return iface.address;
      }
    }
  }
  return '127.0.0.1'; // 备用地址
}

const ip = getLocalIp();

// 检查 zip 目录是否存在
if (!fs.existsSync(zipDir)) {
  console.error(`错误: 'zip' 目录在 ${zipDir} 未找到。`);
  console.error('请先运行 `npm run tar` 或相关命令生成 .tar 文件。');
  process.exit(1);
}

// 查找 .tar 文件
const tarFiles = fs.readdirSync(zipDir).filter((file) => file.endsWith('.tar'));

if (tarFiles.length === 0) {
  console.log('在 zip 目录下没有找到 .tar 文件。');
  console.log('请先运行 `npm run tar` 或相关命令生成 .tar 文件。');
  process.exit(0);
}

// 创建 HTTP 服务器
const server = http.createServer((req, res) => {
  const fileName = decodeURIComponent(req.url.slice(1));
  const filePath = path.join(zipDir, fileName);

  // 安全性检查，防止路径遍历
  if (
    !filePath.startsWith(zipDir) ||
    !fs.existsSync(filePath) ||
    !fs.statSync(filePath).isFile()
  ) {
    res.writeHead(404, { 'Content-Type': 'text/plain; charset=utf-8' });
    res.end('文件未找到。');
    return;
  }

  const stat = fs.statSync(filePath);

  res.writeHead(200, {
    'Content-Type': 'application/x-tar',
    'Content-Disposition': `attachment; filename="${path.basename(filePath)}"`,
    'Content-Length': stat.size,
  });
  fs.createReadStream(filePath).pipe(res);
});

server.listen(PORT, () => {
  console.log(`\nHTTP 服务已启动...`);
  console.log(`请确保您的手机和电脑在同一个局域网中。\n`);

  const serverAddress = `http://${ip}:${PORT}`;
  console.log(
    `服务地址 (如果IP识别不正确，请手动访问): http://<你的IP地址>:${PORT}`,
  );

  tarFiles.forEach((file) => {
    const fileUrl = `${serverAddress}/${encodeURIComponent(file)}`;
    console.log(`\n--------------------------------------------------`);
    console.log(`文件: ${file}`);
    console.log(`下载地址: \x1b[36m${fileUrl}\x1b[0m`);
    console.log(`扫描下方二维码下载:`);
    const qrCodeContent = JSON.stringify({
      m_n: 'replaceZip',
      params: {
        appId: packageJson.appId, // 从package.json中读取appId
        url: fileUrl,
      },
    });
    qrcode.toString(
      qrCodeContent,
      { type: 'terminal', small: true },
      (err, code) => {
        if (err) {
          console.error(`为 ${file} 生成二维码失败:`, err);
          return;
        }
        console.log('二维码内容: ', qrCodeContent);
        console.log('控制台二维码: \n', code);
      },
    );
  });
});
