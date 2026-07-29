import { defineConfig } from 'umi';
const webpack = require('webpack');
const path = require('path');

const { CleanWebpackPlugin } = require('clean-webpack-plugin');

const { clearTestFolderSync } = require('./script/plugins/dll-reference-local');
clearTestFolderSync(); // dll-reference 中测试本地dll时，会将文件拷贝到public目录，打包dll时，需要先删除现有的public

const DLL_PUBLIC_PATH = '/';

const library = '[name]_lib';

export default defineConfig({
  manifest: {}, // 用于生成 dll 目录的 asset-manifest.json
  chunks: [],
  publicPath: DLL_PUBLIC_PATH, // 用于设置asset-manifest.json文件的value值
  chainWebpack(config) {
    config.entryPoints.clear();
    config
      .entry('vendorsV4')
      .add('alife-logger')
      .add('core-js')
      // .add('react-dom')  //  移除react-dom，是为了解决离线包环境上报 script error 问题
      // .add('elliptic')  // 移除elliptic，是因为4个离线包都没有使用elliptic
      .end()
      .output.path(path.join(__dirname, 'dll/'))
      .filename('[name].[chunkhash:4].js')
      .library(library);
    config.plugin('cleanWebpackPlugin').use(CleanWebpackPlugin, [
      {
        verbose: true,
      },
    ]);
    config.plugin('dllPlugin').use(webpack.DllPlugin, [
      {
        path: path.join(__dirname, 'dll/[name]-manifest.json'),
        name: library,
      },
    ]);

    // console.log('config.', config.toConfig());
  },
});
