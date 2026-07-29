import { request } from '@/utils/request';

/**
 * 获取页面跳转URL
 * @param params（layoutCode 布局code）
 * @return {*}
 */
export const getJumpUrl = (params) => request('/creditpay/enjoyPay/app/home/unified/jumpUrl', { params });

/**
 * 获取页面的下个跳转URL
 * @param params（layoutCode 布局code）
 * @return {*}
 */
export const getNextJumpUrl = (params) => request('/creditpay/dataCreditPay/mianPage/url/change', { params });
