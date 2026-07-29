import { request } from '@/utils/request';

export default {
  /**
   * 获取用户确认信息
   * @param params
   * @return {*}
   */
  getCardList(params) {
    return request('/creditpay/dataCreditPay/account/card/debit', { params });
  },
};
