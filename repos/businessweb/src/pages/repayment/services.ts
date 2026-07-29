/*
 * @Descripttion:
 * @version:
 * @Author: Asuhe
 * @Date: 2023-06-28 11:23:36
 * @LastEditors: Asuhe
 * @LastEditTime: 2024-12-06 11:25:04
 */
// /* global uid sessionId requestChannel */
import ShuheAPI from '@shuhejs/shuheapi';
import { parseUrl } from '@shuhejs/utils';

import { request } from '@/utils/repaymentRequest';

import type {
  IApiResponse,
  IMemoryResponse,
  ISendVcodeData,
  ISendVcodeParams,
  ISetMemoryParams,
  ISetMemoryResponse,
  ISoldPaypageData,
  ISoldPaypageParams,
  ISoldRepayResultData,
  ISoldSubmitParams,
  IVerifyVcodeParams,
} from './types';

const { channel } = ShuheAPI.allParams() || ShuheAPI.getUrlParams();

const queryObj = { channel };

const parseData = parseUrl(window.origin, queryObj);
const { queryString: reqParams = '' } = parseData || {};

const prefix = UI_RUNTIME_ENV === 'local' ? '/apimock/' : '/';
/**
 * [上线后向后端确认 是否需要灰度测试? 接口返回 1走新版本 0走旧版本]
 */
export const getRepayIsGray = () => {
  return request(`${prefix}hbloandeal/repay/support/check?${reqParams}`);
};

/**
 * 待还账单v2（还款优化第四期新版api）
 * @param {*} params: { repaymentType }
 */
export const getMyRepayBillV2 = (params) => {
  let extraParams = Object.keys(params).map(
    (item) => `${item}=${params[item]}`,
  );
  if (extraParams.length) {
    extraParams = reqParams
      ? `&${extraParams.join('&')}`
      : `${extraParams.join('&')}`;
  }
  return request(
    `${prefix}hbloandeal/repay/pending/v2/my?${reqParams}${extraParams}`,
  );
};

/**
 * 待还账单
 * @param {*} params: { repaymentType }
 */
export const getMyRepayBill = (params) => {
  return request(`${prefix}hbloandeal/repay/pending/my?${reqParams}`, {
    method: 'POST',
    body: params,
  });
};

/**
 * 判断是否跳转到h5, check还款接口【h5, app上不同】
 * @return {*} true: h5, false: app页
 */
export const getRepayIsH5 = () => {
  return request(
    `${prefix}hbloandeal/repay/pending/repayCheckUrl?${reqParams}`,
  );
};
/**
 * app页面，审核是否可还款，返回还款确认信息
 */
export const checkRepayNotH5 = (params) => {
  return request(
    `${prefix}hbloandeal/rewrite/repay/repayment/thirdPay/checkCanSubmit?${reqParams}`,
    {
      method: 'POST',
      body: params,
    },
  );
};

/**
 * h5页面，审核是否可还款，返回还款确认信息
 */
export const checkRepayIsH5 = (params) => {
  return request(
    `${prefix}hbloandeal/repay/pending/repayCheckSubmit?${reqParams}`,
    {
      method: 'POST',
      body: params,
    },
  );
};

/**
 * 提交提前结清审核
 * @param {*} params: { earlySettleOrderNoList, productType }
 */
export const submitRepayAudit = (params) => {
  return request(`${prefix}hbloandeal/repay/repayAudit/submit?${reqParams}`, {
    method: 'POST',
    body: params,
  });
};

/**
 * 获取用户绑定银行卡
 */
export const getCard = () => {
  return request(`${prefix}hbloandeal/card/debitCardList?${reqParams}`);
};

/**
 * 发送动码
 * POST /hbloandeal/card/vcode/send
 */
export const sendVcode = (
  params: ISendVcodeParams,
): Promise<IApiResponse<ISendVcodeData>> => {
  return request(`${prefix}hbloandeal/card/vcode/send?${reqParams}`, {
    method: 'POST',
    body: params,
  });
};

/**
 * 提交还款，返回还款结果数据
 */
export const submitRepay = (params) => {
  return request(`${prefix}hbloandeal/repay/pending/repaySubmit?${reqParams}`, {
    method: 'POST',
    body: params,
  });
};

/**
 * 还款确认页，还享花试算，获取优惠券
 */
export const getRepayTrial = (params) => {
  return request(`${prefix}hbloandeal/repay/repayTrial?${reqParams}`, {
    method: 'POST',
    body: params,
  });
};

/**
 * 提交还款，返回还款状态
 */
export const getRepayState = (id) => {
  return request(
    `${prefix}hbloandeal/repay/pending/repayResult/${id}?${reqParams}`,
  );
};

/**
 * 还款结果页失败返回返款提交页，获取提交页面信息
 */
export const getConfirmResult = (repayToken, displayReserve) => {
  return request(
    `${prefix}hbloandeal/repay/pending/repayConfirm/query/${repayToken}?displayReserve=${displayReserve}&${reqParams}`,
  );
};

/**
 * 还款结果页banner图
 * 公参需要：p_c、p_u
 */
export const getBannerInfo = (surveyPageId) => {
  return request(
    `${prefix}clientview/advertise/getAdvertisement?pageId=${surveyPageId}&${reqParams}`,
  );
};

/**
 * 还款列表页缓存数据
 * POST /hbloandeal/repay/support/storage
 */
export const setMemory = (
  params: ISetMemoryParams,
): Promise<IApiResponse<ISetMemoryResponse>> => {
  return request(`${prefix}hbloandeal/repay/support/storage?type=repayment`, {
    method: 'POST',
    body: params,
  });
};

/**
 * 提交还款页取缓存数据
 * GET /hbloandeal/repay/support/storage
 */
export const getMemory = (
  id: string,
): Promise<IApiResponse<IMemoryResponse>> => {
  return request(`${prefix}hbloandeal/repay/support/storage?key=${id}`);
};

/**
 * 极速还款->中转页获取请求参数
 */
export const fastRepayCheck = () => {
  return request(
    `${prefix}hbloandeal/repay/pending/fastRepayCheck?${reqParams}`,
    {
      method: 'POST',
    },
  );
};

/**
 * 查询客户信息
 */
export const getCustomer = () => {
  return request(`${prefix}commonbff/common/customer/maininfo?${reqParams}`);
};

/**
 * 线下还款保存
 */
export const savePublic = (params) => {
  return request(
    `${prefix}hbloandeal/repay/support/offline/reserve?${reqParams}`,
    {
      method: 'POST',
      body: params,
    },
  );
};

/**
 * 线下还款页面配置文案
 */
export const getPublicDescription = () => {
  return request(
    `${prefix}hbloandeal/repay/support/offline/reserve/description`,
  );
};

/**
 * 关单
 */
export const cancelOrder = (param) => {
  return request(`${prefix}hbloandeal/repay/pending/payNotify?${reqParams}`, {
    method: 'POST',
    body: param,
  });
};

/**
 * 还款风险埋点
 */
export const fetchClientCollectPageName = (pageName, params) => {
  return request(`${prefix}clientface/client/collect${pageName}?${reqParams}`, {
    method: 'POST',
    body: params,
  });
};

/**
 * * 查询第三方是否已支付
 */
export const repayStatus = (repayToken) => {
  return request(
    `${prefix}hbloandeal/repay/pending/alipay/repayStatus?repayToken=${repayToken}`,
  );
};

/**
 * 获取用户绑定银行卡的URL，是客户端还是H5
 */
export const getCardUrl = () => {
  return request(`/loanweb/api/repayment/getAddCardUrl?${reqParams}`);
};
/**
 * * 还款提交页面金额试算
 */
export const freePayRetrial = (params) => {
  return request(`${prefix}hbloandeal/repay/pending/retrial`, {
    method: 'POST',
    body: params,
  });
};

/**
 * @description: 获取协商还款详情页信息
 * @param {*} params
 * @return {*}
 */
export const getNegotiateDetailBillList = (params) => {
  return request(`${prefix}hbloandeal/repay/negotiate/plan`, {
    params,
  });
};

/**
 * @description: 协商还款获取展期信息接口。获取协商还款确认页信息，看是否需要进入还款信息确认页
 * @param {*} params
 * @return {*}
 */
export const getNegotiateSignContractStatus = (params) => {
  return request(`${prefix}hbloandeal/repay/negotiate/info`, {
    params,
  });
};

/**
 * @description: 获取协商还款确认页的协议列表
 * @param {*} params
 * @return {*}
 */
export const getNegotiateRepayContractInfo = (params) => {
  return request(`${prefix}hbloandeal/repay/negotiate/getContractInfo`, {
    params,
  });
};

/**
 * @description: 协商还款签署协议接口。提交人脸结果看是否需要赋强公证
 * @param {*} params
 * @return {*}
 */
export const submitNegotiateRepayFaceResult = (params) => {
  return request(`${prefix}hbloandeal/repay/negotiate/signContract`, {
    method: 'POST',
    body: params,
  });
};

/**
 * @description: 获取协商还款协议的富文本内容
 * @param {*} params
 * @return {*}
 */
export const getNegotiateProtocolContent = (params) => {
  return request(`${prefix}hbloandeal/repay/negotiate/getContractContent`, {
    method: 'POST',
    body: params,
  });
};

/**
 * 获取贷后减免信息
 * @see http://wiki.caijj.net/pages/viewpage.action?pageId=276097883
 */
export const getReductionInfo = (reductionNo) => {
  return request(`${prefix}hbloandeal/repay/reduction/info`, {
    params: {
      reductionNo,
    },
  });
};

/**
 * 获取贷后减免协议内容
 * @see http://wiki.caijj.net/pages/viewpage.action?pageId=276097883
 */
export const getReductionContracts = ({
  reductionNo,
  contractCodeList,
  orderNo,
}) => {
  return request(`${prefix}hbloandeal/repay/reduction/contract/info`, {
    method: 'POST',
    body: {
      reductionNo,
      contractCodeList,
      orderNo,
    },
  });
};

/**
 * 记录签署贷后减免协议日志
 * @see http://wiki.caijj.net/pages/viewpage.action?pageId=276097883
 */
export const noteContractLog = ({
  reductionNo,
  type = 'STRONG_EVIDENCE_AFTER_LOANING',
  otp,
}) => {
  return request(`${prefix}hbloandeal/repay/reduction/noteContractLog`, {
    method: 'POST',
    body: {
      reductionNo,
      type,
      otp,
    },
  });
};

/**
 * 获取意愿核身供应商列表
 * @see http://wiki.caijj.net/pages/viewpage.action?pageId=277050759
 */
export const getIntentionSupplierList = ({
  scene = 'STRONG_EVIDENCE_AFTER_LOANING',
} = {}) => {
  return request(`${prefix}userauth/intention/supplierList`, {
    method: 'POST',
    body: { scene },
  });
};

/**
 * 获取意愿核身Token
 * @see http://wiki.caijj.net/pages/viewpage.action?pageId=277050759
 */
export const getIntentionToken = ({
  scene = 'STRONG_EVIDENCE_AFTER_LOANING',
  bizSerialNo,
  supplier,
}) => {
  return request(`${prefix}userauth/intention/token`, {
    method: 'POST',
    body: { scene, bizSerialNo, supplier },
  });
};

/**
 * 获取意愿核身结果
 * @see http://wiki.caijj.net/pages/viewpage.action?pageId=277050759
 */
export const getIntentionResult = ({
  scene = 'STRONG_EVIDENCE_AFTER_LOANING',
  bizSerialNo,
  supplier,
  faceAuthLogSerialNo,
  token,
}) => {
  return request(`${prefix}userauth/intention/result`, {
    method: 'POST',
    body: { scene, bizSerialNo, supplier, faceAuthLogSerialNo, token },
  });
};

/**
 * @description: 待还账单v3
 * @param {*} params
 * @return {*}
 */
export const getMyRepayBillV3 = (params) => {
  return request(`${prefix}hbloandeal/repay/pending/v3/my`, {
    params,
  });
};

/**
 * @description: 查询全部账单
 * @return {*}
 */
export const queryAllBill = () => {
  return request(`${prefix}hbloandeal/repay/pending/total`);
};

/**
 * @description: 查询x月账单
 * @param {*} params
 * @return {*}
 */
export const queryMonthBill = (params) => {
  return request(`${prefix}hbloandeal/repay/pending/month`, {
    params,
  });
};

/**
 * @description: 查询逾期订单详情
 * @param {*} body
 * @return {*}
 */
export const queryOverdueBillInfo = (body) => {
  return request(`${prefix}hbloandeal/repay/order/overdue/info`, {
    method: 'POST',
    body,
  });
};
// 获取第三方支付订单状态
export const getRepayStateByApplyNo = (params) => {
  return request(`${prefix}hbloandeal/repay/pending/repayApplyStatus`, {
    params,
  });
};

/**
 * 出让订单-支付页银行卡选择
 * POST /repay/pending/sold/paypage
 */
export const getSoldPaypage = (
  params: ISoldPaypageParams,
): Promise<IApiResponse<ISoldPaypageData>> => {
  return request(`${prefix}hbloandeal/repay/pending/sold/paypage`, {
    method: 'POST',
    body: params,
  });
};

/**
 * 出让订单-还款提交
 * POST /repay/pending/sold/submit
 */
export const submitSoldRepay = (
  params: ISoldSubmitParams,
): Promise<IApiResponse<ISoldRepayResultData>> => {
  return request(`${prefix}hbloandeal/repay/pending/sold/submit`, {
    method: 'POST',
    body: params,
  });
};

/**
 * 出让订单-还款结果轮询
 * GET /repay/pending/sold/result
 */
export const getSoldRepayResult = (params: {
  repayLogId: string;
}): Promise<IApiResponse<ISoldRepayResultData>> => {
  return request(`${prefix}hbloandeal/repay/pending/sold/result`, {
    params,
  });
};

/**
 * 查询出让订单合作机构详情
 * POST /repay/pending/sold/detail
 */
export const querySoldOrderDetail = (body: { stageOrderNo: string }) => {
  return request(`${prefix}hbloandeal/repay/pending/sold/detail`, {
    method: 'POST',
    body,
  });
};

/**
 * @description: 百融资方还款动码验证接口
 * @param {*} params
 * @return {*}
 */
export const verifyRepayVcode = (params) => {
  return request(`${prefix}hbloandeal/repay/pending/repayPostVcodeVerify`, {
    method: 'POST',
    body: params,
  });
};

/**
 * @description: 关闭还款订单
 * @param {*} params
 * @return {*}
 */
export const closeRepayOrder = (params) => {
  return request(`${prefix}hbloandeal/repay/pending/repayCancel`, {
    method: 'POST',
    body: params,
  });
};

/**
 * 出让订单-协议支付验码
 * POST /hbloandeal/card/vcode/verify
 */
export const verifySoldVcode = (
  params: IVerifyVcodeParams,
): Promise<IApiResponse> => {
  return request(`${prefix}hbloandeal/card/vcode/verify`, {
    method: 'POST',
    body: params,
  });
};
