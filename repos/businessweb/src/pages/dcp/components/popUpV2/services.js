import { request } from '@/utils/request';

export default {
  getPayButton(params) {
    return request('/creditpay/dataCreditPay/account/button/pay', { params });
  },
  noTip(params) {
    // 不再提示
    return request('/creditpay/dataCreditPay/popUp/record', { params });
  },
};
