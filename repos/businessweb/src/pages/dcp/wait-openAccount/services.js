import { request } from '@/utils/request';

export default {
  getWait(params) {
    return request('/creditpay/dataCreditPay/account/open/result', { params });
  },
};
