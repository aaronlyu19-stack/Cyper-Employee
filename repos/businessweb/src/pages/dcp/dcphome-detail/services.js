import { request } from '@/utils/request';

/**
 * 获取页面详情数据
 * @param params
 * @return {*}
 */
export const getDetailData = (params) => request('/creditpay/dataCreditPay/limit/details/page', { params });
