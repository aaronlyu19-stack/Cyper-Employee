const TYPE = {
  CLICK: '$click',
  EXPOSURE: '$show',
};

interface OrderInfo {
  order_no: string;
  stage_no: string[];
}

// pageName 我的账单
export const REPAYMENT_PAGE_TRACK_POINT = {
  PAGE_NAME: '我的账单',
  REPAYMENT_NOTICE_BAR_EXPOSURE: {
    key: '1fa32092-9c06-47c0-b5e0-225c90c41844',
    value: () => '跑马灯话术_元素曝光',
    type: TYPE.EXPOSURE,
  },

  REPAYMENT_CARD_V6_TRADE_RECORD_ENTRY_EXPOSURE: {
    key: '12ba89fb-2d50-4210-98ba-9a3c61d2bf2d',
    value: () => '借还记录入口_元素曝光',
    type: TYPE.EXPOSURE,
  },

  REPAYMENT_CARD_V6_BIND_CARD_ENTRY_EXPOSURE: {
    key: 'bcd7fe35-0190-42d0-9af6-b2a71cf03cb3',
    value: (entryText: string) => `绑卡栏位话术_${entryText}_元素曝光`,
    type: TYPE.EXPOSURE,
  },

  REPAYMENT_BILL_FILTER_TAB_CLICK: {
    key: '0bb858aa-bf0b-447a-ab23-c5c3f3120480',
    value: (tabText: string) => `${tabText}_元素点击`,
    type: TYPE.CLICK,
  },

  REPAYMENT_ORDER_ITEM_REPAY_PLAN_ENTRY_EXPOSURE: {
    key: '97517781-8334-43cd-a83f-89f029e98f31',
    value: () => '还款计划入口_元素曝光',
    type: TYPE.EXPOSURE,
  },

  REPAYMENT_ORDER_ITEM_OVERDUE_TAG_EXPOSURE: {
    key: '883a5236-b60d-49ba-94b7-44be1641b444',
    value: () => '逾期tag展示_元素曝光',
    type: TYPE.EXPOSURE,
  },

  REPAYMENT_ORDER_ITEM_NEGOTIATE_FLAG_EXPOSURE: {
    key: '376bd038-3b2a-4408-9600-58b43e760b3f',
    value: () => '协商还款标志_元素曝光',
    type: TYPE.EXPOSURE,
  },

  REPAYMENT_REPAY_GUIDE_BANNER_EXPOSURE: {
    key: 'd2d4bf42-0e98-4bb4-ad9f-2be1d137eb12',
    value: () => '还款指南展示_元素曝光',
    type: TYPE.EXPOSURE,
  },

  REPAYMENT_REPAY_GUIDE_BANNER_CLICK: {
    key: 'e22085ff-eae1-42dd-9f60-36e94ac786e9',
    value: () => '还款指南_元素点击',
    type: TYPE.CLICK,
  },

  REPAYMENT_ORDER_ITEM_REPAID_ICON_EXPOSURE: {
    key: '4355c0af-c593-4ef9-a9f2-7db654ba2ef4',
    value: () => '已还话术_元素曝光',
    type: TYPE.EXPOSURE,
  },

  REPAYMENT_ORDER_ITEM_CASHBACK_EXPOSURE: {
    key: 'b77a9c00-20d1-4ccb-bc8c-58ce2efe4482',
    value: () => '返现话术_元素曝光',
    type: TYPE.EXPOSURE,
  },

  REPAYMENT_ORDER_ITEM_GRAY_REPAY_BUTTON_EXPOSURE: {
    key: '0be0a8e6-a08b-416d-ab27-4f4f3277bce7',
    value: () => '被置灰还款按钮_元素曝光',
    type: TYPE.EXPOSURE,
  },

  REPAYMENT_ORDER_ITEM_GRAY_REPAY_BUTTON_CLICK: {
    key: '734b9ecd-fd7e-4922-af5f-30b742d1797e',
    value: () => '被置灰还款按钮_元素点击',
    type: TYPE.CLICK,
  },

  REPAYMENT_ORDER_ITEM_REPAY_BUTTON_EXPOSURE: {
    key: '1e79b590-a15b-4630-84e6-29ef11119831',
    value: () => '未被置灰还款按钮_元素曝光',
    type: TYPE.EXPOSURE,
  },

  REPAYMENT_ORDER_ITEM_REPAY_BUTTON_CLICK: {
    key: '446fdbd5-26f8-49cb-9e08-2300ae480e47',
    value: () => '未被置灰还款按钮_元素点击',
    type: TYPE.CLICK,
  },

  REPAYMENT_CARD_V6_TRADE_RECORD_ENTRY_CLICK: {
    key: 'f05a6fbf-8141-467b-b454-e215e486464e',
    value: () => '借还记录入口_元素点击',
    type: TYPE.CLICK,
  },

  REPAYMENT_NOTICE_BAR_CLOSE_ICON_CLICK: {
    key: '6d0330c9-6aec-4fc1-b340-8c4fb6a74fe6',
    value: () => '跑马灯话术关闭_元素点击',
    type: TYPE.CLICK,
  },

  REPAYMENT_CARD_V6_BIND_CARD_ENTRY_CLICK: {
    key: '1845da65-c9da-4f96-a18e-ff6380548bd3',
    value: (entryText: string) => `绑卡栏位话术_${entryText}_元素点击`,
    type: TYPE.CLICK,
  },

  REPAYMENT_BILL_FILTER_TAB_EXPOSURE: {
    key: 'ea25ba3d-e927-45b1-8430-7ba7cbcef5d0',
    value: (tabText: string) => `${tabText}_元素曝光`,
    type: TYPE.EXPOSURE,
  },

  REPAYMENT_ORDER_ITEM_REPAY_PLAN_ENTRY_CLICK: {
    key: 'e31d525e-68bc-4cc7-b6db-ce6cdaaa04ab',
    value: () => '还款计划入口_元素点击',
    type: TYPE.CLICK,
  },

  ONLINE_CONSULTATION_ENTRY_EXPOSURE: {
    key: 'f80e9a19-984a-4899-b185-5475ac504d82',
    value: () => '客服入口_元素曝光',
    type: TYPE.EXPOSURE,
  },

  ONLINE_CONSULTATION_ENTRY_CLICK: {
    key: '01a31d69-8bb2-49b3-be53-dbebef99d257',
    value: () => '客服入口_元素点击',
    type: TYPE.CLICK,
  },

  DISABLE_REPAY_MODALE_EXPOSURE: {
    key: 'e7d7d7bc-90e6-4392-8eee-8f47b5f031d5',
    value: () => '不支持还款原因弹窗_元素曝光',
    type: TYPE.EXPOSURE,
  },
};

export const REPAYMENT_PAGE_EXTRA_TRACK_POINT = {
  PAGE_NAME: '我的账单',
  ORDER_ITEM_EXPOSURE: {
    key: '3da1173a-2059-4f92-8356-02280920c518',
    value: () => '待还分期展示_元素曝光',
    type: TYPE.EXPOSURE,
    extraData: (orderInfo: OrderInfo) => orderInfo,
  },

  ORDER_ITEM_REPAY_PLAN_ENTRY_CLICK: {
    key: '53349b31-3524-4dcc-b3cd-791607486941',
    value: () => '还款计划入口_元素点击',
    type: TYPE.CLICK,
    extraData: (orderInfo: OrderInfo) => orderInfo,
  },

  ORDER_ITEM_DCP_ENTRY_CLICK: {
    key: '4e2ed455-11c5-463d-a468-1ebb074dfc62',
    value: () => '账单详情入口_元素点击',
    type: TYPE.CLICK,
    extraData: (orderInfo: OrderInfo) => orderInfo,
  },

  ORDER_ITEM_GRAY_REPAY_BUTTON_EXPOSURE: {
    key: 'c00e8e6e-5360-4177-9f79-fed48e67e652',
    value: () => '不可还款按钮_元素曝光',
    type: TYPE.EXPOSURE,
    extraData: (orderInfo: OrderInfo) => orderInfo,
  },

  ORDER_ITEM_GRAY_REPAY_BUTTON_CLICK: {
    key: '244a2f22-185b-4d61-a9ad-209c62dd27e8',
    value: () => '不可还款按钮_元素点击',
    type: TYPE.CLICK,
    extraData: (orderInfo: OrderInfo) => orderInfo,
  },

  ORDER_ITEM_REPAY_BUTTON_EXPOSURE: {
    key: 'c1715c6d-4de2-40f1-8b01-47b65ed4d859',
    value: () => '可还款按钮_元素曝光',
    type: TYPE.EXPOSURE,
    extraData: (orderInfo: OrderInfo) => orderInfo,
  },

  ORDER_ITEM_REPAY_BUTTON_CLICK: {
    key: '8e1e8190-7590-4576-b3c6-e492ce91d227',
    value: () => '可还款按钮_元素点击',
    type: TYPE.CLICK,
    extraData: (orderInfo: OrderInfo) => orderInfo,
  },

  OVERDUE_REPAY_MODAL_EXPOSURE: {
    key: 'a15c1142-442b-4ac1-9546-5cdb5b751ea7',
    value: () => '逾期合并还款页面_元素曝光',
    type: TYPE.EXPOSURE,
    extraData: (orderInfo: OrderInfo) => orderInfo,
  },

  OVERDUE_REPAY_MODAL_SUBMIT: {
    key: 'f45e646e-8710-45a8-9e39-fd2efa2a7779',
    value: () => '逾期合并还款_立即还款_元素点击',
    type: TYPE.CLICK,
    extraData: (orderInfo: OrderInfo) => orderInfo,
  },
};
