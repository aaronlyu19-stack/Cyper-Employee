import { request } from '@/utils/request';

export default {
  getLeadBtn(body) {
    return request('/creditpay/dataCreditPay/account/preOpen', {
      method: 'POST',
      body,
      options: { showLoading: true },
    });
  },
};
