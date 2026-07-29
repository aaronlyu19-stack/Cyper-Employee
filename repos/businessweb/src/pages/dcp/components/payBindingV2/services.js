import { request } from '@/utils/request';

export default {
  getPayButton(params) {
    return request('/creditpay/dataCreditPay/account/button/pay', {
      params,
      options: { showLoading: true },
    });
  },
  oneClickBind(body) {
    // 一键绑卡
    return request('/creditpay/dataCreditPay/account/oneClick/bind', {
      method: 'POST',
      body,
      options: { showLoading: true },
    });
  },
  noTip(params) {
    // 不再提示
    return request('/creditpay/dataCreditPay/popUp/record', {
      params,
      options: { showLoading: true },
    });
  },
  bindQuery(params) {
    // 绑定页面查询
    return request('/creditpay/dataCreditPay/account/bind/query', { params });
  },
  getLeadBtn(body) {
    return request('/creditpay/dataCreditPay/account/preOpen', {
      method: 'POST',
      body,
      options: { showLoading: true },
    });
  },
};
