const fs = require('fs-extra');
const path = require('path');

// 用于本地测试 dll： 拷贝的dll资源到public目录，页面访问时，即可追加script
const getLocalDll = () => {
  const dllFolderPath = path.resolve(__dirname, `../../dll`);

  const isExists = fs.pathExistsSync(dllFolderPath);
  if (!isExists) {
    // 不存在dll目录，表示未更新依赖，无需更改dll
    console.log('目录不存在', dllFolderPath);
    return {};
  }
  onCopyDistDirectorySync(dllFolderPath, 'public');

  return fs.readJsonSync(`${dllFolderPath}/asset-manifest.json`);
};

/**
 * @description: 清空目标路径，新建目标目录，将源目录拷贝至目标目录
 */
const onCopyDistDirectorySync = (sourcePath, destPath) => {
  fs.removeSync(destPath);
  fs.ensureDirSync(destPath);
  fs.copySync(sourcePath, destPath);
};

const clearTestFolderSync = () => {
  fs.removeSync('public');
};

module.exports = {
  getLocalDll,
  onCopyDistDirectorySync,
  clearTestFolderSync,
};
