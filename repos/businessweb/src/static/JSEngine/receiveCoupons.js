import { api } from './index';

(function () {
  return (params, callack) => {
    api.trackWithBehavior(
      'jsengine_receiveCoupons_开始接口调用：/campaignview/mktlimit/coupon/use',
      {},
      '',
      '$result_return',
    );
    api.request(
      '/campaignview/mktlimit/coupon/use',
      'get',
      params,
      { showLoading: true },
      ({ success, data }) => {
        const { message, data: { jumpUrl } = {} } = data || {};

        api.trackWithBehavior(
          'jsengine_receiveCoupons_结束接口调用：/campaignview/mktlimit/coupon/use',
          { success, message },
          '',
          '$result_return',
        );

        if (success) {
          if (message) {
            api.toast(message, () => {
              jumpUrl && api.openUrl(jumpUrl);
            });
          } else {
            jumpUrl && api.openUrl(jumpUrl);
          }
          api.exit();
        } else {
          message && api.toast(message);
          api.exit();
        }
      },
    );
  };
})();
