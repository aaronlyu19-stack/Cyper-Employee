const ruleData = {
  appBeforePartRepayExceed: '不支持部分还款',
  clearEarlyOnlyLastPlan: '最后1期可提前结清',
  containClearEarlyFee: '提前结清有违约金',
  earlyRepay: '未到还款日不支持还款',
  earlySettleTips: '提前结清将收回已享受优惠',
  earlySettleTitle: '提前结清',
  expireRepay: '还款日当天可还款',
  isShow: true,
  repayPlanTitle: '按期还款',
  repayRuleDetailTips: '还款规则见下方明细:',
  title: '还款规则说明',
};

export default {
  'POST /apimock/hbloandeal/repay/detail/repay/rule': (_req, res) => {
    res.json(ruleData);
  },
};
