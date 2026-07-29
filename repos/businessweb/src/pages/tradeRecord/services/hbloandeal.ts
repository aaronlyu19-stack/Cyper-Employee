import { request } from '@/utils/repaymentRequest';

import type {
  IFetchEarlySettlementSurveyReq,
  IFetchEarlySettlementSurveyRes,
  ISkipEarlySettlementSurveyReq,
  ISkipEarlySettlementSurveyRes,
  ISubmitEarlySettlementSurveyReq,
  ISubmitEarlySettlementSurveyRes,
} from './type/earlySettlementSurveyTypes';
import type {
  IRepayCheckSubmitParams,
  IRepayCheckSubmitResponse,
} from './type/repayCheckSubmitTypes';

const hbloandealPrefix = UI_RUNTIME_ENV === 'local' ? '/apimock/' : '/';

// ---------------------新UI接口---------------------
// 接口文档：https://wiki.caijj.net/pages/viewpage.action?pageId=277026387

export interface IQueryRepayLogParams {
  orderNo: string;
  lastId: string;
  pageIndex: number;
  extendInfo: string;
}

/**
 * @description: 查询借款记录
 * @param {Object} params
 * @return {*}
 */
export const queryLoanRecord = () => {
  return request(`${hbloandealPrefix}hbloandeal/repay/detail/lend/v2`);
};

/**
 * @description: 查询还款记录
 * @param {Object} params
 * @return {*}
 */
export const queryRepayRecord = (params: {
  lastId: string;
  pageIndex: number;
  extendInfo: string;
}) => {
  return request(`${hbloandealPrefix}hbloandeal/repay/detail/repay/v2`, {
    params,
  });
};

/**
 * @description: 查询还款记录tab数据
 * @param {Object} params
 * @return {*}
 */
export const queryRepayLog = (params: IQueryRepayLogParams) => {
  return request(`${hbloandealPrefix}hbloandeal/lend/detail/repayLog`, {
    params,
  });
};

export interface IQueryLoanDetailParams {
  repayType?: string;
}

/**
 * @description: 查询借款详情
 * @param {string} orderNo - 订单号
 * @param {IQueryLoanDetailParams} params - 可选参数
 * @return {*}
 */
export const queryLoanDetail = (
  orderNo: string,
  params?: IQueryLoanDetailParams,
) => {
  return request(
    `${hbloandealPrefix}hbloandeal/repay/order/detail/${orderNo}/v2`,
    {
      params,
    },
  );
};

/**
 * @description: 查询借款明细
 * @param {string} orderNo
 * @return {*}
 */
export const queryLoanInfo = (orderNo: string) => {
  return request(`${hbloandealPrefix}hbloandeal/lend/order/detail/${orderNo}`);
};

/**
 * @description: 查询还款详情
 * @param {string} repayApplyId
 * @return {*}
 */
export const queryRepayDetail = (repayApplyId: string) => {
  return request(
    `${hbloandealPrefix}hbloandeal/repay/detail/${repayApplyId}/v2`,
  );
};

/**
 * @description: 查询借款已使用优惠券列表
 * @param {Object} params
 * @return {*}
 */
export const queryCouponInfo = (params: { couponIds: string[] }) => {
  return request(`${hbloandealPrefix}hbloandeal/used/coupon/info`, { params });
};

/**
 * @description: 标记该用户还款提醒设置成功
 * @param {Object} params
 * @return {*}
 */
export const markUserSettingCalendarSuccess = (params: {
  uid: string;
  settingType: string;
  orderNo: string;
}) => {
  return request(`${hbloandealPrefix}hbloandeal/repay/setting/log`, {
    method: 'POST',
    body: params,
  });
};

/**
 * @description: 还享花订单列表详情
 * @param {*} params
 * @return {*}
 */
export const queryEnjoypayOrderList = (params: {
  pageIndex: number;
  billMonth: string;
}) => {
  return request(`${hbloandealPrefix}hbloandeal/enjoypay/repay/trans/details`, {
    params,
  });
};

/**
 * @description: 还款提醒设置信息
 * @return {*}
 */
export const getCalendarSettingInfo = (params: { orderNo: string }) => {
  return request(`${hbloandealPrefix}hbloandeal/repay/setting/info`, {
    params,
  });
};

/**
 * @description: 获取逾期待还订单详情
 * @return {*}
 */
export const queryOverdueOrderInfo = (params: { orderNo: string }) => {
  return request(`${hbloandealPrefix}hbloandeal/repay/order/overdue/info`, {
    method: 'POST',
    body: params,
  });
};

// --------------以下是旧界面接口-----------------------------

/**
 * @description: 确认提交借款凭证接口
 * @param {Object} body
 * @return {*}
 */
export function credentialConfirm(body: Object) {
  return request(`${hbloandealPrefix}hbloandeal/lend/evidence/confirm`, {
    method: 'POST',
    body,
  });
}

/**
 * @description: 借款凭证上传接口
 * @param {Object} body
 * @return {*}
 */
export function credentialUpload(body: Object) {
  return request(`${hbloandealPrefix}hbloandeal/lend/evidence/upload`, {
    method: 'POST',
    body,
  });
}

/**
 * @description: 还款规则内容获取弹窗
 * @param {Object} body
 * @return {*}
 */
export const getRepayRuleDialogContent = (body: Object) => {
  return request(`${hbloandealPrefix}hbloandeal/repay/detail/repay/rule`, {
    method: 'POST',
    body,
  });
};

/**
 * @description: 获取借还详情数据
 * @param {string} olderNo
 * @return {*}
 */
export function getBorrowedDetailData(olderNo: string) {
  return request(
    `${hbloandealPrefix}hbloandeal/repay/detail/repay/order/${olderNo}`,
  );
}

/**
 * @description: 还款详情页面数据接口
 * @param {string} repayApplyNo
 * @return {*}
 */
export function getRepayDetailData(repayApplyNo: string) {
  return request(
    `${hbloandealPrefix}hbloandeal/repay/detail/repay/${repayApplyNo}`,
  );
}

/**
 * @description: 提交还款前的预检查
 * @param {Object} body - 还款参数
 * @return {Promise<IRepayCheckSubmitResponse>} 还款预检查结果
 */
export function repaymentPendingCheckSubmit(
  body: IRepayCheckSubmitParams,
): Promise<IRepayCheckSubmitResponse> {
  return request(
    `${hbloandealPrefix}hbloandeal/repay/pending/repayCheckSubmit`,
    {
      method: 'POST',
      body,
    },
  );
}

/**
 * @description: 提前结清还款预校验
 * @param {Object} body - 还款参数，与 repayCheckSubmit 入参一致
 * @return {Promise<void>} 接口不抛异常即代表校验通过
 */
export function repaymentPendingPreCheck(
  body: IRepayCheckSubmitParams,
): Promise<void> {
  return request(`${hbloandealPrefix}hbloandeal/repay/pending/repayPreCheck`, {
    method: 'POST',
    body,
  });
}

/**
 * @description: 获取提前结清问卷展示决策与问卷内容
 * @param {IFetchEarlySettlementSurveyReq} body - 问卷获取参数
 * @return {Promise<IFetchEarlySettlementSurveyRes>} 问卷展示决策
 */
export function fetchEarlySettlementSurvey(
  body: IFetchEarlySettlementSurveyReq,
): Promise<IFetchEarlySettlementSurveyRes> {
  return request(`${hbloandealPrefix}hbloandeal/survey/fetch`, {
    method: 'POST',
    body,
  });
}

/**
 * @description: 提交提前结清问卷答案
 * @param {ISubmitEarlySettlementSurveyReq} body - 问卷答案
 * @return {Promise<ISubmitEarlySettlementSurveyRes>} 问卷提交结果
 */
export function submitEarlySettlementSurvey(
  body: ISubmitEarlySettlementSurveyReq,
): Promise<ISubmitEarlySettlementSurveyRes> {
  return request(`${hbloandealPrefix}hbloandeal/survey/submit`, {
    method: 'POST',
    body,
  });
}

/**
 * @description: 记录用户主动跳过提前结清问卷
 * @param {ISkipEarlySettlementSurveyReq} body - 问卷跳过参数
 * @return {Promise<ISkipEarlySettlementSurveyRes>} 跳过记录结果
 */
export function skipEarlySettlementSurvey(
  body: ISkipEarlySettlementSurveyReq,
): Promise<ISkipEarlySettlementSurveyRes> {
  return request(`${hbloandealPrefix}hbloandeal/survey/skip`, {
    method: 'POST',
    body,
  });
}

/**
 * @description: 还款提交接口 返回拦截弹窗 再次提交接口
 * @param {Object} body
 * @return {*}
 */
export function repaymentSubmitToAuditWithOrderNoList(body: Object) {
  return request(`${hbloandealPrefix}hbloandeal/repay/repayAudit/submit`, {
    method: 'POST',
    body,
  });
}

/**
 * 还款预查缓存数据
 */
export const setMemory = (params: any) => {
  return request(
    `${hbloandealPrefix}hbloandeal/repay/support/storage?type=repayment`,
    {
      method: 'POST',
      body: params,
    },
  );
};
