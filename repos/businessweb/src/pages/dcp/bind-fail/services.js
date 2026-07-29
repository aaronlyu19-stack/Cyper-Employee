import { request } from '@/utils/request';

export default {
  getBindFail(params) {
    return request('/creditpay/dataCreditPay/account/bind/fail/query', { params });
  },
};
