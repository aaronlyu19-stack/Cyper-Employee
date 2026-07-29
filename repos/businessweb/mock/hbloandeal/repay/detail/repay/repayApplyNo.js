export const repayByAlipay = {
  payType: '支付宝还款',
  refundAmount: '208.05',
  refundDate: '2024.01.02 17:14:17',
  refundType: {
    color: '#1D96E5',
    value: '主动还款',
  },
  refundVOList: [
    {
      amount: '208.05',
      cusOrderNo: '316162641627651072',
      lendDate: '借款日 2022.07.06',
      logDesc: '借到信用卡¥ 600.00',
      orderNo: 'BT202207061000046',
      stage: '1期',
      status: {
        value: '还款成功',
      },
      totalStage: '3期',
    },
    {
      apiChannelName: '支付宝还款',
      apiIcon: '',
      apiDesc: '支付宝还款',
      amount: '208.05',
      cusOrderNo: '316162641627651072',
      lendDate: '借款日 2022.07.06',
      logDesc: '借到信用卡¥ 600.00',
      orderNo: 'BT202207061000046',
      stage: '1期',
      status: {
        value: '还款成功',
      },
      totalStage: '3期',
    },
  ],
};

export const repayByWechat = {
  mainCardInfo: {
    payType: '招商银行(1173)',
    repayAmt: 102099,
    repayAmtStr: '1,020.99',
    repayDate: '2024-01-31 11:39:18',
    repayType: {
      color: '#1D96E5',
      value: '主动还款',
    },
  },
  rebateInfo: {
    bankLogoUrl: 'https://lattehtml.lattebank.com/cms/imageUrl/mufke4w6eq.png',
    rebateTipExplain: '返现说明',
    // rebateTips: "已返现5.88元至<img src='https://lattehtml.lattebank.com/cms/imageUrl/mufke4w6eq.png' />招商银行(4675)明细详见借款详情",
    rebateTips:
      '本次返现<span>5.88</span>元，将在1-3个工作日返还至您绑定的储蓄卡，明细详见借款详情',
  },
  repayDetailsList: [
    {
      businessType: 'LOAN',
      lendBillTitle: '借款 ¥1,000.00',
      lendDate: '借款日2024.01.31',
      orderNo: 'CH202401311000004',
      repayAmtStr: '¥344.52',
      repayStatus: 'SUCCESS',
      repayStatusDesc: '还款成功',
      stageStr: '1期/3期',
    },
    {
      businessType: 'LOAN',
      apiChannelName: '支付宝还款',
      apiIcon: '',
      apiDesc: '支付宝还款',
      lendBillTitle: '借款 ¥1,000.00',
      lendDate: '借款日2024.01.31',
      orderNo: 'CH202401311000004',
      repayAmtStr: '¥333.23',
      repayStatus: 'SUCCESS',
      repayStatusDesc: '还款成功',
      stageStr: '2期/3期',
    },
    {
      businessType: 'LOAN',
      lendBillTitle: '借款 ¥1,000.00',
      lendDate: '借款日2024.01.31',
      orderNo: 'CH202401311000004',
      repayAmtStr: '¥343.24',
      repayStatus: 'SUCCESS',
      repayStatusDesc: '还款成功',
      stageStr: '3期/3期',
    },
    {
      businessType: 'LOAN',
      isAmc: true,
      repayOrderType: 'NORMAL',
      lendBillTitle: '借款 ¥1,000.00',
      orderNo: 'CH20251022100004v',
      repayAmtStr: '¥18.52',
      repayStatus: 'SUCCESS',
      repayStatusDesc: '还款成功',
      stageStr: '3期/6期',
      lendDate: '借款日2024.01.31',
    },
  ],
  deductDetails: {
    deductInfoList: [
      {
        deductAmtStr: '¥178.52',
        deductTypeDesc: '招商银行(1774)',
      },
      {
        deductAmtStr: '¥2.42',
        deductTypeDesc: '招商银行(1774)',
      },
    ],
    deductTips: '因费用类型不同，还款金额已分开支付',
  },
};
