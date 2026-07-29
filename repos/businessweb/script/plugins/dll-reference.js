/* eslint-disable */
const MpaasGlobal = require('@shuhejs/mpaas-global');
const path = require('path');
const fs = require('fs');

// const { getLocalDll } = require('./dll-reference-local');

const { UI_RUNTIME_ENV } = process.env;

const currentApp = process.argv.slice(-1)[0];

console.log('dll-reference  UI_RUNTIME_ENV', UI_RUNTIME_ENV, currentApp);

const getGlobalLink = ({ fileName }) => {
  if (!fileName) return {};

  if (process.env.UMI_ENV === 'offline') {
    return MpaasGlobal.getLink(currentApp, UI_RUNTIME_ENV, [fileName]);
  }
  return MpaasGlobal.getCdnLink({
    fileNameArr: [fileName],
  });
};

// vendorsV4 是移除 react-dom，升级 core-js、包含 alife-logger 的
const globalVendorName = 'vendorsV4';

const readManifesAsync = async () => {
  const fileManifestName = `${globalVendorName}-manifest.json`;
  const resGloLink = getGlobalLink({ fileName: fileManifestName }) || {};

  const link = resGloLink[fileManifestName];
  console.log('!!全局资源链接', resGloLink);

  const manifestLocalPath = './zip/';
  const filePath = await downloadFile(link, manifestLocalPath);

  const vendorsManifestStr = fs.readFileSync(`${filePath}`, 'utf8');
  const vendorsManifestObj = JSON.parse(vendorsManifestStr);
  return vendorsManifestObj;
};

const readLocalManifes = async () => {
  const filePath = path.join(
    __dirname,
    `../../dll/${globalVendorName}-manifest.json`,
  );

  const vendorsManifestStr = await fs.readFileSync(`${filePath}`, 'utf8');
  const vendorsManifestObj = JSON.parse(vendorsManifestStr);
  return vendorsManifestObj;
};

export default async (api) => {
  if (process.env.UMI_ENV === 'dll') return; // 执行dll命令，后续操作无需执行
  const vendorsManifestObj = await readManifesAsync();
  // const vendorsManifestObj = await readLocalManifes();
  addDllReference(api, vendorsManifestObj);
  try {
    const resGloLink = getGlobalLink({ fileName: globalVendorName }) || {};
    // const resGloLink = getLocalDll(); // 测试本地dll文件

    const resourceList = Object.values(resGloLink);
    const scriptsArr = resourceList.filter((resFileLink) => {
      return resFileLink.endsWith('.js');
    });
    const styleArr = resourceList.filter((resFileLink) => {
      return resFileLink.endsWith('.css');
    });

    scriptsArr.length > 0 &&
      api.addHTMLScripts(() => {
        return scriptsArr.map((sub) => {
          if (process.env.UMI_ENV === 'offline') {
            return { src: sub }; // 离线包环境下报错文件已经在相对路径下的js文件中，无需设置 crossorigin: anonymous
          }

          return { src: sub }; // 小程序环境不能设置 crossorigin，由于域名未设置跨域，添加 crossorigin: anonymous 会导致页面空白
        });
      });
    styleArr.length > 0 &&
      api.addHTMLLinks(() => {
        return styleArr.map((itm) => {
          return {
            rel: 'stylesheet',
            href: itm,
          };
        });
      });
  } catch (err) {
    console.log('err', err);
  }
};

/**
 * @description: 下载文件至本地
 * @param {*} fileUrl
 * @param {*} destination
 * @return {*} fileLocalPath
 */
const downloadFile = async (fileUrl, destination) => {
  const download = require('download');
  const fileName = fileUrl.split('/').slice(-1)[0];
  await download(fileUrl, destination);
  return `${destination}${fileName}`;
};

const addDllReference = (api, vendorsManifestObj) => {
  // 添加dll-reference，加快构建速度，减小体积
  api.chainWebpack((config, { webpack }) => {
    config.plugin('dllReferencePlugin').use(webpack.DllReferencePlugin, [
      {
        context: path.join(__dirname, '../../'), // manifest中文件请求的上下文
        manifest: vendorsManifestObj,
        // manifest: path.join(__dirname, '../../dll/vendors-manifest.json'),
      },
    ]);
  });
};
