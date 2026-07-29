export const TAB_ITEM_KEYS = {
  LOAN_RECORD: 'LOAN_RECORD', // 借款
  REPAY_RECORD: 'REPAY_RECORD', // 还款
};
export const TAB_ITEMS = [
  { label: '借款记录', value: TAB_ITEM_KEYS.LOAN_RECORD },
  { label: '还款记录', value: TAB_ITEM_KEYS.REPAY_RECORD },
];

// 借款记录业务类型
export const BUSINESSS_TYPE = {
  ENJOY_PAY: 'ENJOY_PAY', // 还享花
  LOAN: 'LOAN', // 借款
};

export const DCP_STATUS_MAP = {
  CREATED: 'CREATED', // ("放款中", 0, "EE9D47", "2"),
  INVESTED: 'INVESTED', // ("放款中", 1, "EE9D47", "2"),
  THIRD_PAYING: 'THIRD_PAYING', // ("放款中", 2, "EE9D47", "2"),
  LENDING: 'LENDING', // ("还款中", 3, "46A1CF", "1"),
  LEND_FAIL: 'LEND_FAIL', // ("放款失败", 4, "EE5947", "2"),
  PAY_OFF: 'PAY_OFF', // ("已还清", 5, "BBC0CA", "2"),
  EXCEED: 'EXCEED', // ("逾期%d天", 7, "EE5947", "2"),
  LOAN_DENIED: 'LOAN_DENIED', // ("借款失败", 8, "DF3A21", "0"),
  CANCELLED: 'CANCELLED', // ("借款取消", 9, "DF3A21", "2"),
  WRITING_OFF: 'WRITING_OFF', // ("核销处理中", 10, "",""),
  WRITE_OFF: 'WRITE_OFF', // ("核销", 11, "",""),
  SOLD: 'SOLD', // ("出让", 12, "","");
  AO_FAIL: 'AO_FAIL', // ("AO失败") 线下还款失败
  AO_SUCC: 'AO_SUCC', // ("AO成功") 线下还款成功
};
