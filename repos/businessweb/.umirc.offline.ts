import { webpackPlugins } from '@shuhecli/build-tools';
import { defineConfig } from 'umi';
import { name as packageName } from './package.json';
import { ARMS_PID } from './script/env';

// const { NODE_ENV } = process.env;
// const __DEV__ = process.env.NODE_ENV === 'development';
// const __PROD__ = process.env.NODE_ENV === 'production';

const appName = packageName;

export default defineConfig(
  webpackPlugins.UploadSourceMapPlugin.applyToUmi(
    {
      // mpa: {},
      history: {
        type: 'hash',
      },
      // fastRefresh: {},
      exportStatic: {},
      dynamicImport: false,
      base: `/${appName}/`,
      publicPath: `/${appName}/`,
      plugins: ['./script/plugins/dll-reference'],
      chainWebpack(config) {
        config.merge({
          resolve: {
            alias: {
              '@shuhejs/shuheapi': '@shuhejs/shuheapi/lib/index.mpaas',
            },
          },
        });
        webpackPlugins.RemoveUnusedAssetsPlugin.applyToWebpackChainConfig(
          config,
        );
      },
    },
    { armsPid: ARMS_PID },
  ),
);
