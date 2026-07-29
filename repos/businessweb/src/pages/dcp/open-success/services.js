import { request } from '@/utils/request';

export default {
  getOpenSuccess(params) {
    return request('/creditpay/dataCreditPay/account/open/result', { params, options: { showLoading: true } });
  },
  getButtonPay(params) {
    return request('/creditpay/dataCreditPay/account/button/pay', { params });
  },
};
