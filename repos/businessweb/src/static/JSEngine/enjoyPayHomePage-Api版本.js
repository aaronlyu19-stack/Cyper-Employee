import { api } from './index';
(function () {
  return (params, callack) => {
    var reqParams = { openAcctChannel: params.channel || '', openAcctScene: params.scene || '' };
    api.request('/creditpay/enjoyPay/app/home/unified/jumpUrl', 'get', reqParams, { showLoading: true }, ({ success, data }) => {
      if (success) {
        api.openUrl(data.jumpUrl);
        api.exit();
      } else {
        api.toast(data.message);
        api.exit();
      }
    });
    return;
  };
})();
