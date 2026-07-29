export const tradeStageRes1 = {
  button: {
    buttonDesc: '试一试',
    disabled: false,
  },
  currentStage: 12,
  defaultTips:
    "\u003Cspan style='color: #707681;'\u003E多数用户选择12期还款\u003C/span\u003E",
  editStageTips:
    '修改后下笔订单生效，消费金额小于50元默认不分期，提前结清可减免剩余期数息费',
  icon: 'https://lattehtml.lattebank.com/storemgr/upload//nkjmn0y1ho.png',
  recommendStage: 12,
  recommendStageCornerMark: '推荐',
  recommendStageDesc: '80%用户选择',
  recommendStageStr: '',
  stageFeeExplain:
    '年化综合息费率是通过计算内含报酬率\u0028使用未来现金流入量现值等于未来现金流出量现值的折现率\u0029 后年化而得，并非您支付的息费/借款本金的比例。前述费率仅供参考，实际应支付的息费请以还款计划表为准',
  stageList: [
    {
      bottomTips: '自消费日起计算息费，年化综合息费率（单利）23.99%',
      defaultSelect: true,
      rate: '23.99%',
      stage: 12,
      stageDesc: '分12期',
    },
    {
      bottomTips: '自消费日起计算息费，年化综合息费率（单利）23.99%',
      defaultSelect: false,
      rate: '23.99%',
      stage: 9,
      stageDesc: '分9期',
    },
    {
      bottomTips: '自消费日起计算息费，年化综合息费率（单利）23.99%',
      defaultSelect: false,
      rate: '23.99%',
      stage: 6,
      stageDesc: '分6期',
    },
    {
      bottomTips: '自消费日起计算息费，年化综合息费率（单利）23.99%',
      defaultSelect: false,
      rate: '23.99%',
      stage: 3,
      stageDesc: '分3期',
    },
  ],
  status: '分12期',
  statusTitle: '当前分期状态',
  tips: "\u003Cspan style='color: #FF673F;'\u003E还款周期和还款压力适中，多数用户选择12期！\u003C/span\u003E",
  title: '分期设置',
};
