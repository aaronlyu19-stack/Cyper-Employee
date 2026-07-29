export const TAB_ITEM_KEYS = {
  PLAN: 'PLAN', // 计划
  RECORD: 'RECORD', // 记录
};
export const TAB_ITEMS = [
  { label: '还款计划', value: TAB_ITEM_KEYS.PLAN },
  { label: '还款记录', value: TAB_ITEM_KEYS.RECORD },
];

export const BUTTON_TYPES = {
  EARLY_REPAY: 'EARLY_REPAY', // 提前还款
  CUSTOMER: 'CUSTOMER', // 联系客服
  NEGOTIATE_REPAY: 'NEGOTIATE_REPAY', // 协商还款
  REPAY_PROCESSING: 'REPAY_PROCESSING', // 还款处理中
  SOLD_REPAY: 'SOLD_REPAY', // 前往合作机构处理
  SOLD_QUERY: 'SOLD_QUERY', // 前往合作机构查询
};

// 按钮执行动作类型列表
export const NOTICE_ACTICE_MAP = {
  TO_REPAY: 'TO_REPAY', // 去还款
  TO_ADD_DATE: 'TO_ADD_DATE', // 去添加提醒
  TO_CUSTOM: 'TO_CUSTOM', // 去客服
  TO_CONSULT: 'TO_CONSULT', // 去查看协商还款
  TO_SOLD_DETAIL: 'TO_SOLD_DETAIL', // 前往合作机构详情
};

// orderStatus

// 账单状态
export const REPAY_STATUS_MAP = {
  // CLEAR: 'CLEAR', // 已结清
  // REPAYING: 'REPAYING', // 还款中
  // PROCESSING: 'LOAN_PROCESSING', // 借款处理中
  // OVERDATE: 'EXCEED', // 已逾期
  // FAILED: 'FAILED', // 借款失败
  CLEAR: 'PAYOFF_REMIND', // 已结清
  REPAYING: 'REPAYING_REMIND', // 还款中
  PROCESSING: 'LEND_PROCESS_REMIND', // 借款处理中
  OVERDATE: 'EXCEED_REMIND', // 已逾期
  FAILED: 'LEND_FAIL_REMIND', // 借款失败
  REPAY_PROCESS_REMIND: 'REPAY_PROCESS_REMIND', // 还款处理中 ，此时禁用提示栏的还款按钮
};

/**
 * ✨ repayLogItem 还款记录状态
 * INIT("还款处理中"),
 * INIT_ABORT("还款提交失败"),
 * PRE_LOCK("还款待扣款"),
 * PROCESSING("还款扣款中"),
 * SUCCESS("还款成功"),
 * PART_SUCCESS("部分还款成功"),
 * FAILURE("还款失败");
 */

// 还款计划条目状态
export const REPAY_PLAN_STATUS_MAP = {
  CLEAR: 'PAY_OFF', // 已结清
  REPAYING: 'REPAYING', // 还款中
  PROCESSING: 'LOAN_PROCESSING', // 借款处理中
  OVERDATE: 'EXCEED', // 已逾期
  FAILED: 'FAILED', // 借款失败
};
