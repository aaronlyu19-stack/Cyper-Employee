import { request } from '@/utils/request';

export default {
  /**
   * 获取用户确认信息
   * @param params
   * @return {*}
   */
  getDcpInfo(params) {
    return request('/creditpay/dataCreditPay/account/card', {
      params,
      options: { showLoading: true },
    });
  },
  /**
   * 信息提交
   * @param params
   * @return {*}
   */
  saveDcpInfo(body) {
    return request('/creditpay/dataCreditPay/account/open', {
      method: 'POST',
      body,
      options: { showLoading: true },
    });
  },
  // 获取动码
  getCode(body) {
    return request('/creditpay/dataCreditPay/account/vcode', {
      method: 'POST',
      body,
      options: { showLoading: true },
    });
  },
  // 获取动码
  getCodeV2(body) {
    return request('/creditpay/dataCreditPay/account/vcode/v2', {
      method: 'POST',
      body,
      options: { showLoading: true },
    });
  },
};
