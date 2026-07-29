import { request } from '@/utils/request';

export default {
  /**
   * 人脸识别配置
   * @param params
   * @return {*}
   */
  getConfig(params, url) {
    return request('/creditpay/dataCreditPay/liveness/supplier/config', {
      params,
    });
  },
  /**
   * 供应商参数
   * @param params
   * @return {*}
   */
  getSupplierParams(url, params) {
    return request(url, { params });
  },
  /**
   * 信息提交
   * @param params
   * @return {*}
   */
  submitFace(body) {
    return request('/creditpay/dataCreditPay/face/info/supplement', {
      method: 'POST',
      body,
    });
  },
  /**
   * @description: 获取人脸Token
   */
  getFaceToken(body) {
    return request('/commonbff/supplier/liveness/api/token', {
      method: 'POST',
      body,
      options: { showLoading: true },
    });
  },
};
