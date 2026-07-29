export const mainPageRes1 = {
  dcpBillPendingRepayInfo: {
    billCycle: '202403',
    itemName: '本月待还',
    jumpUrl: '',
    pendingRepayAmt: '\u003Cspan\u003E￥47.28\u003C/span\u003E',
    repayStatus: 'UN_CLEAR',
    topRightTag: '',
    lastRepayDate: '最后还款日 03月15日',
  },
  dcpCourse: {
    courses: [
      {
        message: '还享花在哪用？',
        pictureUrl:
          'https://lattehtml.lattebank.com/adlink/haixianghua/introduction/scene.png',
        url: 'https://c.lattebank.com/huanbeiapp/useDirection?useDirectionUrl=address',
      },
      {
        message: '还享花怎么付款？',
        pictureUrl:
          'https://lattehtml.lattebank.com/adlink/haixianghua/introduction/pay.png',
        url: 'https://c.lattebank.com/huanbeiapp/useDirection?useDirectionUrl=pay',
      },
      {
        message: '还享花怎么还款？',
        pictureUrl:
          'https://lattehtml.lattebank.com/adlink/haixianghua/introduction/repay.png',
        url: 'https://c.lattebank.com/huanbeiapp/useDirection?useDirectionUrl=billpay',
      },
    ],
    subTitle: '查看更多教程',
    title: '怎么使用还享花',
    url: 'https://c.lattebank.com/huanbeiapp/useDirection',
  },
  dcpHomeFastEntrance: [
    {
      buttonName: '付款码',
      jumpUrl: 'huanbei://enjoyPayPaymentCode',
    },
    {
      buttonName: '自动还款卡',
      jumpUrl: 'huanbei://lc/myBankCard',
    },
    {
      buttonName: '提现记录',
      jumpUrl: 'huanbei://lc/enjoyPayWithDrawHistory',
    },
    {
      buttonName: '在线客服',
      jumpUrl:
        'huanbei://onlineConsult?enterPageId=enjoyPayHomeNew&moduleName=%E8%BF%98%E4%BA%AB%E8%8A%B1-%E4%B8%BB%E9%A1%B5&enterId=1',
    },
  ],
  jumpThirdButton: {
    bottomBtnMark: '',
    bottomTipMark: '免费提额',
    leftButton: {
      backGroundColor: '#3DB271',
      bindPay: true,
      bindThirdPayDialog: {
        message: '绑定到微信',
        negativeInfo: {
          openAccount: false,
          text: '绑卡遇到问题',
          url: 'huanbei://mPaaS/enjoyPayBindPayFailReason?payChannel=WECHAT',
        },
        positiveInfo: {
          openAccount: false,
          text: '已绑定成功',
        },
      },
      cardNo: '6236431685010122704',
      disabled: false,
      iconUrl: 'https://lattehtml.lattebank.com/adlink/haixianghua/logo/wx.png',
      openAccount: false,
      payChannel: 'WECHAT',
      scene: 'HOME_PAGE',
      text: '去微信使用',
      url: 'huanbei://enjoyPayBindPayHandler?payChannel=WECHAT&scene=HOME_PAGE&cardNo=6236431685010122704',
    },
    rightButton: {
      backGroundColor: '#1577FF',
      bindPay: true,
      bindThirdPayDialog: {
        message: '绑定到支付宝',
        negativeInfo: {
          openAccount: false,
          text: '绑卡遇到问题',
          url: 'huanbei://mPaaS/enjoyPayBindPayFailReason?payChannel=ALIPAY',
        },
        positiveInfo: {
          openAccount: false,
          text: '已绑定成功',
        },
      },
      cardNo: '6236431685010122704',
      disabled: false,
      iconUrl:
        'https://lattehtml.lattebank.com/adlink/haixianghua/logo/zfb.png',
      openAccount: false,
      payChannel: 'ALIPAY',
      scene: 'HOME_PAGE',
      text: '去支付宝使用',
      url: 'huanbei://enjoyPayBindPayHandler?payChannel=ALIPAY&scene=HOME_PAGE&cardNo=6236431685010122704',
    },
  },
  mainCardInfo: {
    accountLimitExplain:
      "\u003Cdiv class='commonTipsModal__title'\u003E还享花额度说明\u003C/div\u003E\u003Cdiv style='text-align: left;'\u003E1、使用还呗其他产品借款也会影响还享花额度\u003C/div\u003E\u003Cdiv style='text-align: left;'\u003E2、每日交易限额10000元，超过限额交易会失败\u003C/div\u003E",
    availableStr: '2,664.20',
    bankInfo: {
      bankLogoUrl: 'https://static01.huanbeiadall.com/cms/dcovvv4cvpq8.png',
      bankName: '百信银行',
    },
    bindDesc: '开卡成功后即可绑定微信/支付宝消费',
    cardNo: '6236431685010122704',
    dcpServeExplain: {
      dcpAccountProvider: [
        'https://static01.huanbeiadall.com/cms/dcqrvu6flam8.png',
        'https://static01.huanbeiadall.com/cms/dfvc5uce988x.png',
      ],
      dcpCapitalSource: [
        'https://static01.huanbeiadall.com/cms/dcqrvu6flam8.png',
        'https://static01.huanbeiadall.com/cms/dcqsflk4ks8w.png',
      ],
      dcpServeTips:
        '还享花额度及费率评估结果由以下资金方提供，还享花电子账户由以下资金方提供',
    },
    encryptionCardNo: '**** 2704',
    frozen: false,
    guideButtonName: '立即提额\u003E',
    guideButtonUrl:
      'huanbei://lc/wm?relativeUrl=https%3A%2F%2Fc.lattebank.com%2Fhbmembership%2FjudgeMember%3FtitleBarHidden%3D1&__beginFlow=1&productClass=ENJOY_PAY',
    limitDetailsJumpUrl:
      'huanbei://mPaaS/enjoyPayDetail?uid=ac6ff8fd-82d0-40cf-a0a1-6028cfc0bfce',
    logPictureUrl:
      'https://lattehtml.lattebank.com/cms/imageUrl/em1w4up2t1s.png',
    openAccountBankExplain: '',
    overpayInfo: {
      buttonDesc: '立即提现',
      buttonUrl: '',
      disable: true,
      overpaymentRichTextTips: '溢缴款<span>¥59.57</span>，可用于还款时抵扣',
      overpaymentTips: '溢缴款<span>59.57</span>，可用于还款时抵扣',
    },
    totalLimitStr: '总额度 3,000.00',
  },
  middleCardInfo: {
    fastEntryList: [
      {
        contentValue: '3期',
        entryItem: '分期设置',
        itemCode: 'SET_STAGE',
        jumpUrl: '',
        order: 1,
        topRightTag: '',
      },
      {
        contentValue: '查看',
        entryItem: '交易记录',
        itemCode: 'TRANS_LOG',
        jumpUrl: 'huanbei://mPaaS/dcpBillRecord',
        order: 2,
        topRightTag: '',
      },
      {
        contentValue: '查看',
        entryItem: '我的账单',
        itemCode: 'MY_BILL',
        jumpUrl:
          'huanbei://mPaaS/dcpBill?titleBarHidden=1&amp;billTypeEnum=REPAY',
        order: 3,
        queryBillMonth: '202403',
        topRightTag: '',
      },
      {
        contentValue: '1张',
        entryItem: '优惠券',
        itemCode: 'COUPON',
        jumpUrl:
          'huanbei://lc/wm?relativeUrl=https%3A%2F%2Fc.lattebank.com%2Fhbcoupon%2Fdcp-coupons',
        order: 4,
        topRightTag: '待使用',
      },
    ],
  },
  topTips: {
    jumpUrl: 'huanbei://lc/myBankCard',
    text: '还款储蓄卡未绑定，点击此处去绑定',
  },
  useNewProcess: true,
};
