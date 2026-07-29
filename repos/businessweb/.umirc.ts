const { formatVersionForMPaaS } = require('@shuhejs/mpaas');
const routes = require('./src/routes');
const px2vw = require('postcss-px-to-viewport');
const packageJSON = require('./package.json');
const { name: packageName, version, versionKey } = packageJSON;
const path = require('path');
const { ARMS_PID } = require('./script/env');
const { webpackPlugins } = require('@shuhecli/build-tools');

const {
  UI_RUNTIME_ENV,
  PRODUCT_VERSION,
  C_STATIC_CDN_DOMAIN = '',
  MICRO_ENV,
} = process.env;
const __DEV__ = process.env.NODE_ENV === 'development';
const __PROD__ = process.env.NODE_ENV === 'production';
const buildVersion = `${version || '0.0.0'}_${PRODUCT_VERSION}`;

const appName = packageName || 'app';

const APP_VERSION_OFFLINE = formatVersionForMPaaS(version);

const cdnConfig = C_STATIC_CDN_DOMAIN
  ? {
      // 添加预连接，预解析
      links: [
        { rel: 'preconnect', href: C_STATIC_CDN_DOMAIN, crossorigin: '' },
        { rel: 'dns-prefetch', href: C_STATIC_CDN_DOMAIN },
        {
          rel: 'preconnect',
          href: 'https://static.huanbeipic.com/',
          crossorigin: '',
        },
        { rel: 'dns-prefetch', href: 'https://static.huanbeipic.com/' },
      ],
      crossorigin: {
        include: [new RegExp(`^${C_STATIC_CDN_DOMAIN}`)],
      },
    }
  : {};

let config = webpackPlugins.UploadSourceMapPlugin.applyToUmi(
  {
    antd: false,
    targets: {
      safari: 7,
      ios: 7,
      android: 4,
    },
    // mock: false,
    proxy: {
      '/api/': {
        target: 'http://c.sit.huanbeiloan.com/',
        pathRewrite: { '^/api': '' },
        changeOrigin: true,
      },
      '/apitest/': {
        target: 'http://c.sit.huanbeiloan.com/',
        pathRewrite: { '^/apitest': '' },
        changeOrigin: true,
      },
      '/apimock/': {
        target: 'http://c.sit.huanbeiloan.com/',
        pathRewrite: { '^/apimock': '' },
        changeOrigin: true,
      },
    },
    routes,
    history: {
      type: 'browser',
    },
    manifest: {},
    dynamicImport: {
      // loading: '@/layouts/loading',
      loading: '@/components/Loading/index',
    },
    dynamicImportSyntax: {},
    inlineLimit: 5000, // 默认 10KB
    hash: true,
    base: __DEV__ ? '/' : `/${appName}/`,
    publicPath: getPublicPath(),
    outputPath: getOutputPath(),
    dva: {
      immer: { enableES5: true },
      hmr: false,
      skipModelValidate: true,
    },
    // https://v3.umijs.org/config#nodemodulestransform
    // nodeModulesTransform: {
    //   type: 'none',
    // },
    define: {
      ARMS_PID,
      NODE_ENV: process.env.NODE_ENV,
      UMI_ENV: process.env.UMI_ENV,
      UI_RUNTIME_ENV: process.env.UI_RUNTIME_ENV,
      BUILD_VERSION: buildVersion,
      APP_NAME: appName,
    },
    headScripts: [
      `
window.APP_VERSION='${version}';
window.APP_VERSION_KEY='${versionKey}';
window.APP_VERSION_OFFLINE=${APP_VERSION_OFFLINE};
    `,
    ],
    // crossorigin: true,
    scripts: [getBuildVersionScripts(), ...getScripts(), ...setConsole()],
    chunks: ['vendors', 'umi', 'styles'],
    chainWebpack(config) {
      config.merge({
        optimization: {
          splitChunks: {
            chunks: 'all',
            automaticNameDelimiter: '.',
            minSize: 20000,
            cacheGroups: {
              styles: {
                chunks: 'async',
                name: 'styles',
                test: /\.(css|less)$/,
                minChunks: 1,
                minSize: 0,
                priority: 30,
              },
              vendors: {
                chunks: 'all',
                name: `vendors`,
                test: /[\\/]node_modules[\\/](@umijs\/babel-plugin-lock-core-js-3|history-with-query|react-is|react-dom|react-router|react-router-dom|react|react-helmet|whatwg-fetch|redux|react-redux|dva|connected-react-router|umi-request|dva-immer|dva-core|@umijs|scheduler|object-assign|react-side-effect|react-fast-compare|prop-types)[\\/]/,
                priority: 10,
              },
            },
          },
        },
      });
      webpackPlugins.RemoveUnusedAssetsPlugin.applyToWebpackChainConfig(config);
    },
    extraPostCSSPlugins: [
      px2vw({
        viewportWidth: 750,
        viewportHeight: 1334,
        unitPrecision: 5,
        viewportUnit: 'vw',
        selectorBlackList: [],
        minPixelValue: 1,
      }),
    ],
  },
  { armsPid: ARMS_PID },
);

function getScripts() {
  if (process.env.UMI_ENV === 'offline') return [`window.h5a = function(){};`];
  return [
    // { src: 'https://res.wx.qq.com/open/js/jweixin-1.6.0.js', async: true },
    `/* h5a-tracking 0.1.0  */
    !function(e,t,n,a,c,s,i){e.H5AnalyticsObject=c,e[c]=e[c]||function(){
      e[c].q.push([].slice.call(arguments))},e[c].q=e[c].q||[],e[c].l=1*new Date,s=t.createElement(n),
      i=t.getElementsByTagName(n)[0],s.async=1,s.src=a,i.parentNode.insertBefore(s,i);
    }(window,document,"script","https://static.huanbeipic.com/web/h5a/1-0-22/analytics.js","h5a");

    window.LATTE_BANK_STATS_GIF = '${
      ['pre', 'prod'].includes(process.env.UI_RUNTIME_ENV)
        ? 'https://stats.api.lattebank.com/stats/shoot'
        : 'https://stats.sit.lattebank.com/stats/shoot'
    }';

    `,
  ];
}

function setConsole() {
  // local、dev、sit 环境判断 userAgent 是否含mpaas，如果是则有vconsole, 否则无
  // 数组元素如果是字符串 当作js代码 直接执行
  // 如是对象 content是js代码 其余属性参照 HTMLScriptElement
  // 参考链接 https://developer.mozilla.org/zh-CN/docs/Web/API/HTMLScriptElement
  if (['sit', 'dev', 'local'].includes(UI_RUNTIME_ENV || '')) {
    return [
      {
        src: 'https://static.huanbeiloan.com/libs/vConsole/3.2.0/vconsole.min.js',
      },
      `
        if (window.VConsole) {
          new window.VConsole();
        }
      `,
    ];
  }
  return [];
}

function getPublicPath() {
  if (__DEV__) return '/';

  if (process.env.UMI_ENV === 'offline') return `/${appName}/`;

  return `${C_STATIC_CDN_DOMAIN}/${
    MICRO_ENV ? MICRO_ENV + '/' : ''
  }${appName}/${buildVersion}/`;
}
function getOutputPath() {
  if (__DEV__) return 'dist/';

  if (process.env.UMI_ENV === 'offline') return `dist/`;

  return `dist/${buildVersion}`;
}

function getBuildVersionScripts() {
  return `window.buildVersion_${appName} = '${buildVersion}'`;
}

if (process.env.UMI_ENV === 'offline') {
  delete config.chunks;
  delete config.chainWebpack;
} else {
  Object.assign(config, cdnConfig);
}

if (process.env.UMI_ENV === 'dll') {
  config = {}; // 减少umi 对dll 参数的影响
}

module.exports = config;
