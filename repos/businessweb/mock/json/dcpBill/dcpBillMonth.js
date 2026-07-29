const oneItem = {
  merchantName: '商户名称',
  merchantLogo:
    'https://static02.sit.yxmarketing01.com/materialcenter/c3a79b90-2d54-45fb-aef3-f5601b09e3f9.png',
  transTime: '2023-12-12 13:00', // 交易时间
  transAmtStr: '交易金额字符串',
  transStatus: '交易状态',
  transStatusDesc: '交易状态描述',
  tag: '优惠标签',
  billId: '账单ID1',
  billNo: '12345',
};
const list1 = new Array(8)
  .fill(JSON.parse(JSON.stringify(oneItem)))
  ?.map((item, index) => {
    return {
      ...item,
      billId: `${item?.billId}${index}`,
    };
  });

export const transDetails = {
  transDetailsList: [
    {
      merchantName: '银联转账',
      merchantLogo: '',
      transTime: '2023-12-12 13:00', // 交易时间
      transAmt: 42100,
      transAmtStr: '-¥421.00',
      transStatus: 'SUCCESS', // FAILURE
      transStatusDesc: '<font color="#ff0000">支付成功</font>',
      tag: '已享优惠',
      billId: '账单ID1',
      billNo: '12345',
    },
    {
      merchantName: '商户名称商户名称商户名称商户名称商户名称2',
      merchantLogo:
        'https://static02.sit.yxmarketing01.com/materialcenter/c4334aa7-42d0-4973-bffb-6a67a21e05e3.png',
      transTime: '2023-12-12 13:02', // 交易时间
      transAmtStr: '交易金额字符串2',
      transStatus: '交易状态2',
      transStatusDesc: '交易状态描述2',
      tag: '优惠标签惠标惠标2',
      billId: '账单ID2',
      billNo: '123456',
    },
    ...list1,
  ],
  // transDetailsList:[],
  hasNextPage: true,
  bottomTips: '我是有底线的~',
  pageIndex: 1,
  totalAmt: 123.9,
  totalAmtStr: '支出 ¥123.90',
};

export const monthBill = {
  repayStatusTag: '状态tag',
  repayStatus: 'THIRD_PAYING',
  bannerInfo: {
    bannerPicUrl:
      'https://static02.sit.yxmarketing01.com/materialcenter/b3ca2554-8e94-436e-aa88-4afc9ca8cb46.png',
    jumpUrl: 'https://www.baidu.com',
  },
  myBillUpPartInfo: {
    title: '待还金额（元）',
    repayDateStr: '还款日12月5日',
    repayAmtExplain: '这是说明说明说明',
    repayAmt: '25.45',
  },
  myBillDownPartInfo: {
    repayAmtDetails: [
      {
        itemCaption: '应还金额（元）',
        itemContent: '123.34',
      },
      // {
      //   itemCaption: '已还金额（元）',
      //   itemContent: '100.00',
      // },
    ],
  },
  buttonName: '提前还款1',
  feeDetails: {
    title: '息费明细1',
    upPartInfo: [
      {
        itemCaption: '本金',
        itemContent: '¥123.34',
      },
      {
        itemCaption: '息费',
        itemContent: '¥10.00',
      },
    ],
    downPartInfo: [
      {
        itemCaption: '最后还款日',
        itemContent: '2023年11月15日',
      },
    ],
  },
};

export const billRecordDetail = {
  orderNo: '1234',
  transTime: '2023年11月3日13:34',
  totalStage: '6',
  feeRate: '2.33%',
  discountValue: '¥2.00',
  discountTag: '已享优惠',
};

export const repayCheckSubmitRes = {
  earlySettle: true,
  popInfo: {
    backgroundImageUrl:
      'https://lattehtml.lattebank.com/adlink/fwy/tiqianjieqing/0002.png',
    message:
      '您提交的提前结清申请需要经过系统审核处理,审核结果会通过短信告知您。您可在订单到期后，等待系统自动扣款。',
    orderDesc: '涉及订单：2024年01月14日借款1,000.00元',
    positiveInfo: { action: 'CLOSE', text: '我知道了' },
    title: '正在审核中，请勿重复提交',
  },
  showDialog: true,
};

export const repayCheckSubmitRes2 = {
  earlySettle: true,
  earlySettleOrderNoList: ['CH202401121000033'],
  popInfo: {
    backgroundImageUrl:
      'https://lattehtml.lattebank.com/cms/imageUrl/0qneoh0exzre.png',
    message:
      '您的提前结清申请需要经过系统审核处理，审核结果会通过短信告知您。您可在订单到期后，等待系统自动扣款。',
    negativeInfo: { action: 'CLOSE', text: '我知道了' },
    orderDesc: '涉及订单：2024年01月12日借款1,000.00元',
    positiveInfo: { action: 'SUBMIT_AUDIT', text: '提交审核' },
    title: '系统提示',
  },
  showDialog: true,
};

export const repayCheckSubmitRes3 = {
  confirmInfoV2: {
    repayCheckCouponPopUp: {
      raiseCreditContent:
        '按期还款有助于您在平台累计信用，平台将结合您的资金需求，为您匹配更合适的资金方及贷款产品。',
      raiseCreditTitle: "有助于<span style='color: #1D96E5;'>累计信用</span>",
      raiseLimitContent:
        '按期还款的用户很多都获得了不同程度的额度提升，当您有良好的借还款记录后，系统会参照您的借贷记录，综合评估，给到您更合适的借款适用额度。',
      raiseLimitTitle: "有助于<span style='color: #1D96E5;'>提升额度</span>",
      repayPlanTips:
        '亲爱的还呗用户您好，您正在选择提前还款，我们建议您按期还款，按期还款有如下好处:',
      repayPlanTitle: '还小呗建议您按期还款',
      title: '温馨提示',
      welfareContent: '按期还款压力小且0手续费，提起还款可能需要支付违约金。',
      welfareTitle: "还款压力小<span style='color: #1D96E5;'>享福利</span>",
    },
  },
};

export const repayCheckSubmitRes4 = {
  confirmInfoV2: {
    repayCheckCouponUsedPopUp: {
      couponAmountDesc:
        "提前还款预计收回优惠<span style='color: #FF673F;font-weight: 500;'>30.00</span>元",
      couponName: '会员专享抵息券',
      couponTips: '建议您按期还款,继续享受优惠',
      couponUsedDesc: '您本次借款已使用如下优惠券:',
      title: '温馨提示',
    },
  },
};

export const repayCheckSubmitRes5 = {
  actualRepayAmount: 101000,
  repayAmount: 100000,
  amcPayAmount: 1000,
  amcPayDesc: '本费用为资产咨询顾问服务费，将由服务方同时收取。',
  amcPopupInfo: {
    title: '智能还款服务',
    subTitle: '您有已到期服务费待支付，将为您优先跳转支付',
    content: {
      title: '其他服务费第3/12期',
      description: '支付日10月23日',
      amount: '¥71.00',
    },
    submitData: {
      repaymentList: [
        {
          stageNo: 3,
          orderNo: 'CH202506191067555',
          pendingNo: 'CH2025061910679831555',
        },
      ],
      totalAmount: 7100,
    },
    positiveInfo: {
      text: '我知道了',
    },
  },
  confirmInfoV2: {
    repayCheckCouponPopUp: {
      raiseCreditContent:
        '按期还款有助于您在平台累计信用，平台将结合您的资金需求，为您匹配更合适的资金方及贷款产品。',
      raiseCreditTitle: "有助于<span style='color: #1D96E5;'>累计信用</span>",
      raiseLimitContent:
        '按期还款的用户很多都获得了不同程度的额度提升，当您有良好的借还款记录后，系统会参照您的借贷记录，综合评估，给到您更合适的借款适用额度。',
      raiseLimitTitle: "有助于<span style='color: #1D96E5;'>提升额度</span>",
      repayPlanTips:
        '亲爱的还呗用户您好，您正在选择提前还款，我们建议您按期还款，按期还款有如下好处:',
      repayPlanTitle: '还小呗建议您按期还款',
      title: '温馨提示',
      welfareContent: '按期还款压力小且0手续费，提前还款可能需要支付违约金。',
      welfareTitle: "还款压力小<span style='color: #1D96E5;'>享福利</span>",
    },
  },
  behaviorId: '6c4fa081-5f4a-4dea-961e-fc6dd986b50e',
  cards: [
    {
      available: true,
      bankLogo: 'https://lattehtml.lattebank.com/cms/imageUrl/mufke4w6eq.png',
      bankName: '招商银行',
      cardId: '1319f597-d764-4edd-b9ba-5edde57f6ed4',
      cardType: 'DEBIT',
      endColor: '#7080ee',
      isDefault: 1,
      isGrey: 0,
      maxLimitExplain:
        '该限额仅供参考，交易限额同时受银行卡侧设置和当日已交易额影响',
      maxLimitMsg: '单笔参考最大限额1500元',
      mobile: '132 **** 9410',
      shortCardNo: '1774',
      startColor: '#EE7770',
    },
  ],
  debit: {
    assetSupportDesc: '',
    cardDescription: '',
    cards: [
      {
        $ref: '$.cards[0]',
      },
    ],
    displayName: '银行卡支付',
    unfoldCardNum: 1,
  },
  earlySettle: true,
  earlySettleFee: 200,
  earlySettleTip: {
    backgroundColor: '#EDF7FD',
    tipMarkDown:
      "<span style='color: #1D96E5;'>提前结清可能会收取一定违约金，结清金额以当前页面展示为准;提前结清可能会收取一定违约金，结清金额以当前页面展示为准</span>",
  },
  maxRepayAmount: 0,
  minRepayAmount: 0,
  newProcessGetCoupons: true,
  rebateAmount: 0,
  registerMobile: '132 **** 9410',
  repayAmtDetails: {
    capitalAmt: '¥1000.00',
    earlySettleFeeAmt: '¥2.00',
    feeItemList: [
      {
        feeAmountDisplay: '¥1,000.00',
        feeDescription: '本金',
        feeFold: true,
      },
      {
        feeAmountDisplay: '¥1.81',
        feeDescription: '利息',
        feeFold: false,
      },
      {
        feeAmountDisplay: '¥4.85',
        feeDescription: '担保费',
        feeFold: true,
      },
      {
        feeAmountDisplay: '¥1.34',
        feeDescription: '其他服务费',
        feeFold: true,
      },
      {
        feeAmountDisplay: '¥2.00',
        feeDescription: '提前结清手续费',
        feeFold: false,
      },
    ],
    interestFeeAmt: '¥8.00',
  },
  repayBottomTips:
    '*因费用类型不同，还款金额可能分开扣款，支付成功后您将分别收到对应金额的交易提示，具体内容以短信为准 ',
  repayOrderType: 'COMMON',
  repayToken: '6c4fa081-5f4a-4dea-961e-fc6dd986b50e',
  repayTool: [
    {
      defaultChosen: false,
      fold: false,
      groupFlag: '',
      order: 1,
      repayTypeContractInfo: {},
      type: 'overpayment',
    },
    {
      defaultChosen: true,
      fold: false,
      groupFlag: 'Recommend_Set',
      order: 99,
      repayTypeContractInfo: {},
      type: 'debit',
    },
    {
      defaultChosen: false,
      fold: false,
      groupFlag: 'Other_Set',
      order: 3,
      repayTypeContractInfo: {
        contractDesc: '还呗在线还款服务开通申请协议',
        contractSceneCode: 'REPAY_STEP',
        contractSubSceneCode: 'PAYMENT_PAGE',
        contractUrl:
          'huanbei://protocols?protocolTrigger=REPAY_STEP&scenePeriods=PAYMENT_PAGE',
      },
      type: 'ALIPAY',
    },
    {
      defaultChosen: false,
      fold: false,
      groupFlag: 'Other_Set',
      order: 4,
      repayTypeContractInfo: {
        contractDesc: '还呗在线还款服务开通申请协议',
        contractSceneCode: 'REPAY_STEP',
        contractSubSceneCode: 'PAYMENT_PAGE',
        contractUrl:
          'huanbei://protocols?protocolTrigger=REPAY_STEP&scenePeriods=PAYMENT_PAGE',
      },
      type: 'WECHAT',
    },
    {
      defaultChosen: false,
      fold: false,
      groupFlag: 'Other_Set',
      order: 5,
      repayTypeContractInfo: {},
      type: 'reverseRepay',
    },
  ],
  repayToolStyle: {
    otherSetFold: true,
    recommendSetFold: false,
  },
  showDialog: false,
  showEarlySettleFee: false,
  thirdPayList: [],
  thirdPayTypeList: [],
};
