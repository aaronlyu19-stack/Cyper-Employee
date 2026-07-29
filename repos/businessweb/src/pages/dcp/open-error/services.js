import { request } from '@/utils/request';

export default {
  getOpenError(params) {
    return request('/creditpay/dataCreditPay/account/open/result/fail', { params });
  },
  getLeadBtn(body) {
    return request('/creditpay/dataCreditPay/account/preOpen', { method: 'POST', body, options: { showLoading: true } });
  },
};
