import { Loading, Toast } from '@shuhecomp/polyfill-js';
import action from '@shuhejs/action';
import ShuheAPI from '@shuhejs/shuheapi';

import { request } from '@/utils/request';

const httpReq = (reqConfig = {}) => {
  // 和_loanTradeRecords.loanTradeRecords、_huanbeiApply.huanbeiApply里的request请求方式保持一致
  // 这两个函数在action.getRouterConfig()返回的数组映射里
  const { url = '', ...config } = reqConfig;
  return request(url, { ...config });
};

const showToast = (message) => {
  Toast.info(message);
};

const showLoading = () => {
  Loading.show();
};

const hideLoading = () => {
  Loading.hide();
};

const openUrl = (url, params) => {
  // head.bridge('openWebModule', url, params);
  ShuheAPI.openUrl(url, params);
};

action.config({
  request: httpReq,
  showToast,
  showLoading,
  hideLoading,
  openUrl,
});

const actionConfig = action
  .getRouterConfig()
  .filter((itm) => !itm.includes('huanbei://loanTradeRecords'));

export default actionConfig;
