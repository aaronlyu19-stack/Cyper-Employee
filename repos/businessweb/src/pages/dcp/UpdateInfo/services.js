import { request } from '@/utils/request';

export default {
  /**
   * 获取用户信息
   * @param params
   * @return {*}
   */
  getDcpInfo(params) {
    return request('/creditpay/dataCreditPay/account/debit/query', { params, options: { showLoading: true } });
  },
  /**
   * 修改提交
   * @param params
   * @return {*}
   */
  saveDcpInfo(body) {
    return request('/creditpay/dataCreditPay/account/debit/modify', { method: 'POST', body, options: { showLoading: true } });
  },
  //获取动码
  getCode(body) {
    return request('/creditpay/dataCreditPay/account/vcode', { method: 'POST', body, options: { showLoading: true } });
  },
  //获取动码
  getCodeV2(body) {
    return request('/creditpay/dataCreditPay/account/vcode/v2', { method: 'POST', body, options: { showLoading: true } });
  },
};
