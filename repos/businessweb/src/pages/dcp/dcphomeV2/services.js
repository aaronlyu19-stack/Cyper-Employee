import { request } from '@/utils/request';

/**
 * 获取页面布局（组件列表）
 * @param params（layoutCode 布局code）
 * @return {*}
 */
export const getLayout = (params) =>
  request('/clientview/h5/layouts', { params });

/**
 * 组件详情接口
 * @param params （componentDataUrl：接口地址）
 * @return {*}
 */
export const getComponentURL = (componentDataUrl) => request(componentDataUrl);

/**
 * 组件频次上报
 * @param body
 * @return {*}
 */
export const reportFrequency = (body) =>
  request('/advertiseview/component/frequency', { method: 'POST', body });

/**
 * 获取金融卡片详情
 * @param params
 * @return {*}
 */
export const getFinancialCard = (params) =>
  request('/creditpay/dataCreditPay/mainPage', { params });

/**
 * 获取分期设置弹窗内容
 * @param params
 * @return {*}
 */
export const getStageDetais = (params, options) =>
  request(`/creditpay/enjoyPayBill/query/tradeStage${location.search}`, {
    params,
    options,
  });

/**
 * 修改分期设置
 * @param body
 * @return {*}
 */
export const updateTradeStage = (body) =>
  request(`/creditpay/enjoyPayBill/update/tradeStage${location.search}`, {
    method: 'POST',
    body,
  });

/**
 * 获取还款确认页需要数据
 */
export const getConfirmPageData = (body) =>
  request(`/hbloandeal/enjoypay/repay/repayCheck${location.search}`, {
    method: 'POST',
    body,
  });

/**
 * 获取提交页面数据存缓存
 */
export const setMemory = (body) =>
  request(`/hbloandeal/repay/support/storage?type=repayment`, {
    method: 'POST',
    body,
  });

/**
 * 身份证补件落数
 */
export const popUpRecord = (params) =>
  request('/creditpay/dataCreditPay/popUp/record', { params });

/**
 * @description: 发送动码获取手机号信息
 * @param {*} params
 * @return {*}
 */
export const sendVcode = (body) =>
  request('/creditpay/dataCreditPay/vcode/send', {
    method: 'POST',
    body,
  });

/**
 * @description: 获取需要复制的手机号
 * @param {*} params
 * @return {*}
 */
export const copyCardNo = (body) =>
  request('/creditpay/dataCreditPay/cardNo/copy', {
    method: 'POST',
    body,
  });
