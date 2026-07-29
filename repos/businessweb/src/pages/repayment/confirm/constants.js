import { REPAY_WAY } from '../contant';
/**
 * 第三方支付相关变量及函数
 */
// 扣款单状态
const REPAY_ORDER_STATUS = {
  INIT: 'INIT', // 已创建
  PRE_DEDUCT: 'PRE_DEDUCT', // 待扣款
  DEDUCTING: 'DEDUCTING', // 扣款中
  DEDUCT_SUCCESS: 'DEDUCT_SUCCESS', // 扣款成功
  DEDUCT_FAILED: 'DEDUCT_FAILED', // 扣款失败
  RECORD_SUCCESS: 'RECORD_SUCCESS', // 入账成功
  RECORD_FAILED: 'RECORD_FAILED', // 入账失败
  ABORTED: 'ABORTED', // 已作废
};

// 还款状态
const REPAY_STATUS = {
  INIT: 'INIT', // 还款处理中
  INIT_ABORT: 'INIT_ABORT', // 还款提交失败
  PRE_LOCK: 'PRE_LOCK', // 还款待扣款
  PROCESSING: 'PROCESSING', // 还款扣款中
  SUCCESS: 'SUCCESS', // 还款成功
  PART_SUCCESS: 'PART_SUCCESS', // 部分还款成功
  FAILURE: 'FAILURE', // 还款失败
};
// 支付成功状态
const SUCCESSED_MAP = [
  REPAY_ORDER_STATUS.RECORD_SUCCESS,
  REPAY_ORDER_STATUS.DEDUCT_SUCCESS,
];
// 支付失败/取消状态
const FAILED_MAP = [
  REPAY_ORDER_STATUS.RECORD_FAILED,
  REPAY_ORDER_STATUS.DEDUCT_FAILED,
  REPAY_ORDER_STATUS.ABORTED,
];
// 未支付状态
const UNDONE_MAP = [
  REPAY_ORDER_STATUS.INIT,
  REPAY_ORDER_STATUS.PRE_DEDUCT,
  REPAY_ORDER_STATUS.DEDUCTING,
];
// 订单解锁状态
const ORDER_UNLOCKED = [REPAY_STATUS.INIT_ABORT, REPAY_STATUS.FAILURE];

// 默认兜底的支付方式列表
const defaultPayWayList = [
  {
    type: 'debit',
    order: 1,
    fold: false,
  },
  {
    type: 'ALIPAY',
    order: 2,
    fold: false,
  },
  {
    type: 'WECHAT',
    order: 3,
    fold: false,
  },
  {
    type: 'reverseRepay',
    order: 4,
    fold: true,
  },
];

// 通过此hash标识来控制从输入金额视图返回时可回到还款确认视图
const INPUT_AMOUNT_HASH_FLAG = '__input_amount_view_hash_flag__';
// 页面视图（同一时刻只会展示一个）
const ViewNames = {
  LOADING: 'LOADING', // 显示loading
  FREE_REPAY: 'FREE_REPAY', // 显示灵活还款视图（输入还款金额）
  EXCEED_REPAY: 'EXCEED_REPAY', // 显示逾期还款视图（输入还款金额）
  CONFIRM: 'CONFIRM', // 显示确认还款视图
};

// 前端的repayway和服务端数据repaytool不对应，通过下面的MAP进行映射
const TYPE_MAP = {
  [REPAY_WAY.debit]: 'debit',
  [REPAY_WAY.alipay]: 'ALIPAY',
  [REPAY_WAY.wechat]: 'WECHAT',
  [REPAY_WAY.public]: 'reverseRepay',
};

export {
  defaultPayWayList,
  FAILED_MAP,
  INPUT_AMOUNT_HASH_FLAG,
  ORDER_UNLOCKED,
  SUCCESSED_MAP,
  TYPE_MAP,
  UNDONE_MAP,
  ViewNames,
};
