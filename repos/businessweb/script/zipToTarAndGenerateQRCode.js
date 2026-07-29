// http://wiki.caijj.net/pages/viewpage.action?pageId=341400129
// 引入所需的模块
const fs = require('fs');
const path = require('path');
const AdmZip = require('adm-zip'); // 用于解压zip文件
const tar = require('tar'); // 用于打包成tar文件
const qrcode = require('qrcode'); // 用于生成二维码

// 获取当前路径
const currentDir = process.cwd();

// 获取zip目录路径（假设它与当前目录同级）
const zipDir = path.join(currentDir, 'zip');

// 读取当前目录下的package.json
const packageJson = require(path.join(currentDir, 'package.json'));

// 获取appId
const { appId } = packageJson;

// 检查zip目录是否存在
if (!fs.existsSync(zipDir)) {
  console.error('zip目录不存在');
  process.exit(1);
}

// 查找zip目录下的所有zip文件
const zipFiles = fs.readdirSync(zipDir).filter((file) => file.endsWith('.zip'));

const decompressZipFile = (zipFilePath, outputPath) => {
  // 解压zip文件
  const zip = new AdmZip(zipFilePath);

  if (!fs.existsSync(outputPath)) {
    fs.mkdirSync(outputPath);
  }

  zip.extractAllTo(outputPath, true);
};

const deleteDSStoreFiles = (dir) => {
  // 删除 .DS_Store 文件
  fs.readdirSync(dir).forEach((file) => {
    const filePath = path.join(dir, file);
    if (fs.statSync(filePath).isDirectory()) {
      deleteDSStoreFiles(filePath); // 递归删除
    } else if (file === '.DS_Store') {
      fs.unlinkSync(filePath); // 删除文件
    }
  });
};

const compressDirToTar = (targetFileName, tarOutputPath, workspaceDirPath) => {
  // 打包成 tar 文件
  tar
    .c(
      {
        gzip: false, // 不使用gzip压缩
        file: tarOutputPath, // 输出的tar文件路径
        cwd: workspaceDirPath, // 使用 workspaceDirPath 作为当前工作目录
      },
      ['.'], // 将解压后的文件夹打包成tar
    )
    .then(() => {
      console.log(
        `转换成功: ${targetFileName} -> ${path.basename(tarOutputPath)}`,
      );
      fs.rmSync(workspaceDirPath, { recursive: true, force: true });
    })
    .catch((err) => {
      console.error(`转换失败: ${targetFileName}`, err);
    })
    .finally(() => {
      // 删除临时目录
      fs.rmSync(workspaceDirPath, { recursive: true, force: true });
    });
};

const convertZipToTar = (file) => {
  const zipPath = path.join(zipDir, file);
  const tarPath = path.join(zipDir, file.replace('.zip', '.tar'));

  const tempDir = path.join(zipDir, 'temp'); // 临时文件夹来存放解压内容

  decompressZipFile(zipPath, tempDir);

  deleteDSStoreFiles(tempDir);

  compressDirToTar(file, tarPath, tempDir);
};

// 转换每个zip文件为tar文件
zipFiles.forEach(convertZipToTar);

const generateQRCode = (
  qrCodeContent,
  imgFileName = 'replaceZipQRCode.png',
  saveImagePath,
) => {
  // 在控制台打印二维码
  qrcode.toString(
    qrCodeContent,
    { type: 'terminal', small: true },
    (err, code) => {
      if (err) {
        console.error('二维码打印失败:', err);
        return;
      }
      console.log('二维码内容: ', qrCodeContent);
      console.log('控制台二维码: \n', code);
    },
  );

  if (saveImagePath) {
    // 生成二维码并保存为图片
    qrcode.toFile(
      path.join(saveImagePath, imgFileName),
      qrCodeContent,
      (err) => {
        if (err) {
          console.error('二维码生成失败:', err);
          return;
        }

        console.log('二维码已保存到:', path.join(saveImagePath, imgFileName));
      },
    );
  }
};

generateQRCode(
  JSON.stringify({
    m_n: 'replaceZip',
    params: {
      appId, // 从package.json中读取appId
    },
  }),
  'mpaasInfo.png',
  zipDir,
);

generateQRCode(
  JSON.stringify({
    m_n: 'replaceZip',
    params: {
      type: 'clean', // 默认为清除本地已替换的全部离线包
    },
  }),
);
