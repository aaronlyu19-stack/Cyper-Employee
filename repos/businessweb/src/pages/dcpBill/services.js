// /* global uid sessionId requestChannel */
import ShuheAPI from '@shuhejs/shuheapi';
import { parseUrl } from '@shuhejs/utils';

import { request } from '@/utils/repaymentRequest';

const { channel } = ShuheAPI.allParams() || ShuheAPI.getUrlParams();

const queryObj = { channel };

const parseData = parseUrl(window.origin, queryObj);
const { queryString: reqParams = '' } = parseData || {};

const prefix = UI_RUNTIME_ENV === 'local' ? 'apimock/' : '/';
// 我的账单
export const getMyBillData = (params) =>
  request(`${prefix}creditpay/enjoyPayBill/getMyBill?${reqParams}`, { params });

// 历史账单
export const getMyHistoryBillData = (params) =>
  request(`${prefix}creditpay/enjoyPayBill/getMyBillList?${reqParams}`, {
    params,
  });

// 账单明细
export const getBillDetail = (params) =>
  request(`${prefix}creditpay/enjoyPayBill/getMyBillDetail?${reqParams}`, {
    params,
  });

// 月度账单
export const getMyBillMouthlData = (params) =>
  request(`${prefix}creditpay/enjoyPayBill/getMyMonthBill?${reqParams}`, {
    params,
  });

/**
 * 全部结清按钮(带提交类型)
 */
export const fastRepayCheckWithtype = (params) =>
  request(`${prefix}hbloandeal/enjoypay/repay/repayCheck?${reqParams}`, {
    method: 'POST',
    body: params,
  });
/**
 * 还款列表页缓存数据
 */
export const setMemory = (params) =>
  request(
    `${prefix}hbloandeal/repay/support/storage?type=repayment&${reqParams}`,
    {
      method: 'POST',
      body: params,
    },
  );

/**
 * 还享花交易流水
 * by 月份获取
 * {queryMonth: 202312, pageIndex: 1}
 */
export const getDcpBillRecord = (params) =>
  request(`${prefix}creditpay/enjoyPay/trans/details`, {
    params,
  });
/**
 * 还享花交易流水详情
 * by billId获取
 * {billId: EP20131401500000 }
 */
export const getBillRecordDetail = (params) =>
  request(`${prefix}creditpay/enjoyPay/trans/info`, {
    params,
  });

/**
 * 还享花月账单信息
 * by 月份获取
 * {month: 202312}
 */
export const getDcpBillByMonth = (params) =>
  request(`${prefix}creditpay/enjoyPay/month/bill/page`, {
    params,
  });

/**
 * @description: 月度账单明细V2
 * @return {*}
 */
export const getMyBillMonthDetailDataV2 = (params) =>
  request(`${prefix}creditpay/enjoyPay/getMyBill/v2`, {
    params,
  });

/**
 * @description: 提交还款账单信息
 * @param {*} params
 * @return {*}
 */
export const submitRepayBill = (body) =>
  request(`${prefix}hbloandeal/repay/pending/repayCheckSubmit`, {
    method: 'POST',
    body,
  });
