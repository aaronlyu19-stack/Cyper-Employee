import { request } from '@/utils/request';

export default {
  /**
   * 获取身份证供应商信息
   * @param params
   * @return {*}
   */
  fetchSupplierConfig(params) {
    return request('/creditpay/dataCreditPay/idCard/supplier/config', { params });
  },
  /**
   * 信息提交
   * @param params
   * @return {*}
   */
  postIdentification(body) {
    return request('/creditpay/dataCreditPay/account/saveIdInfo', { method: 'POST', body, options: { showLoading: true } });
  },
};
