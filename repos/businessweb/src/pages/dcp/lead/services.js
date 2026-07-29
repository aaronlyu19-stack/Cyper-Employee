import { request } from '@/utils/request';

export default {
  getLeadPage(params) {
    return request('/creditpay/dataCreditPay/account/guide', { params, options: { showLoading: true } });
  },
  getLeadBtn(body) {
    return request('/creditpay/dataCreditPay/account/preOpen', { method: 'POST', body, options: { showLoading: true } });
  },
};
