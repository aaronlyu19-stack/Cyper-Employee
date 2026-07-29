import device from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';

import mPaaSUrlMapping from '../constant/mPaaSUrlMapping';

const MPAAS_TRANSFER_REG = /^huanbei:\/\/(lc\/)?wm\?.*relativeUrl=(.+)/;
const MPAAS_MAPPING_REG = /^huanbei:\/\/([\w/]+)\??(.*)/;

const handleQuery = (url, query) => {
  const openAcctChannel = sessionStorage.getItem('dcp_openAcctChannel');

  const finalQuery = { ...query };

  // 接口需要根据openAcctChannel区分开户渠道，在H5环境中，后端要求在入口处如果获取到此值的话就一直带下去
  if (openAcctChannel) {
    finalQuery.openAcctChannel = openAcctChannel;
  }

  // H5版在线客服地址，需要携带上p_u和p_s参数
  if (/^huanbei:\/\/onlineConsult/.test(url)) {
    const p_u = localStorage.getItem('p_u');
    const p_s = localStorage.getItem('p_s');

    finalQuery.p_u = p_u;
    finalQuery.p_s = p_s;
  }

  return finalQuery;
};

const checkAvailable = (url) => {
  // TODO 我的账单、优惠券等几个页面App中的页面在H5端没做过适配，跳过去后不可用。和产品讨论决定先在H5端禁用这几个入口，
  // 先跳转到统一安全页。接口不方便下发跳到安全页指令，只能先由前端控制，后续可用后再放开。
  const unavailableUrls = [
    '/loanweb/bill/index',
    '/hbcoupon/dcp-coupons',
    '/loanweb/repayment/v2/confirm',
    '/cmscommon/identification',
  ];

  return unavailableUrls.reduce(
    (prev, current) => prev && url.indexOf(current) === -1,
    true,
  );
};

const h5Jump = (url, params, options, callback) => {
  let h5Url = url;

  let finalParams = params;
  let match = MPAAS_TRANSFER_REG.exec(url);

  if (match) {
    // 这类地址：
    //   huanbei://lc/wm?relativeUrl=http%3a%2f%2fc.sit.lattebank.com%2fhbcoupon%2fcoupons-v2
    //   huanbei://wm?relativeUrl=http%3a%2f%2fc.sit.lattebank.com%2fhbcoupon%2fcoupons-v2
    // 获取relativeUrl参数后跳转
    h5Url = decodeURIComponent(match[2]);
  } else {
    match = MPAAS_MAPPING_REG.exec(url);

    if (match) {
      // 这类地址：huanbei://mPaaS/enjoyPayHomeMPaaS
      // 映射H5页面跳转
      const mPaasUrlName = match[1];
      const searchStr = match[2];
      let query = searchStr ? ShuheAPI.getUrlParams(url) : {};
      const h5MappingUrl = mPaaSUrlMapping[mPaasUrlName] || '';
      const h5MappingUrlIndex = h5MappingUrl.indexOf('?');
      let h5MappingQuery = {};

      query = handleQuery(url, query);

      if (h5MappingUrlIndex > -1) {
        h5Url = h5MappingUrl.slice(0, h5MappingUrlIndex);
        h5MappingQuery = ShuheAPI.getUrlParams(h5MappingUrl);
      } else {
        h5Url = h5MappingUrl;
      }

      finalParams = Object.assign(h5MappingQuery, query, params);
    }
  }

  if (!checkAvailable(h5Url)) {
    // H5中页面不可用时，跳转到统一安全页
    h5Url = '/businessweb/dcp-fallback';
  }

  if (h5Url) {
    ShuheAPI.openUrl(h5Url, finalParams, options, callback);
  }
};

/**
 * 跨平台跳转（有些页面在App内跳转Native页面，H5内跳转H5页面，两端URL不同，通过此方法屏蔽差异）
 * @param {String} url 跳转地址
 * @param {Object?} params
 * @param {Object?} options
 * @param {Function?} callback
 * @returns
 */
export const jump = (url, params, options, callback) => {
  if (!url) {
    return;
  }

  const { isApp } = ShuheAPI.detectEnv();

  if (isApp) {
    ShuheAPI.openUrl(url, params, options, callback);
  } else if (device.weWebview) {
    let URL = url;
    const match = MPAAS_TRANSFER_REG.exec(URL);
    if (match) {
      // 这类地址：
      //   huanbei://lc/wm?relativeUrl=http%3a%2f%2fc.sit.lattebank.com%2fhbcoupon%2fcoupons-v2
      //   huanbei://wm?relativeUrl=http%3a%2f%2fc.sit.lattebank.com%2fhbcoupon%2fcoupons-v2
      // 获取relativeUrl参数后跳转
      URL = decodeURIComponent(match[2]);
    }
    // 当在微信小程序环境时，且跳转链接为微信链接则用window.open打开,且将链接替换为微信首页链接
    if (/^weixin:\/\//.test(URL)) {
      return window.open('weixin://');
    }
    console.log('params:', params);
    console.log('options:', options);
    console.log('URL:', URL);
    const urlData =
      ShuheAPI.allParams()?.sh_bizParams || ShuheAPI.getUrlParams();
    const { openAcctChannel } = urlData;
    const _params = { openAcctChannel, ...params };
    console.log('_params:', _params);
    ShuheAPI.openUrl(URL, _params, options, callback);
  } else {
    // 非App环境，根据映射转换成H5的地址跳转
    h5Jump(url, params, options, callback);
  }
};

// 跳转到首页
export const jumpHome = () => {
  const { isApp } = ShuheAPI.detectEnv();

  if (isApp) {
    ShuheAPI.openUrl('huanbei://enjoyPayHomeNew?__popToRoot=1');
  } else {
    // 获取中转页跳转地址跳转
    const url = sessionStorage.getItem('dcp_homepage');
    if (url) {
      location.replace(url);
    } else {
      history.back();
    }
  }
};
