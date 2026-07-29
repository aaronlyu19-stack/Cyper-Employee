const TYPE = {
  CLICK: '$click',
  EXPOSURE: '$show',
};

// pageName 我的账单_全部账单

export const TRADE_RECORD_COUPON_INFO_PAGE_TRACK_POINT = {
  PAGE_NAME: '已使用优惠券',
  TOP_TIPS_EXPOSURE: {
    key: '2b3283c8-f0a1-4fd8-b428-6bc0321d15bc',
    value: () => '优惠券提示话术_元素曝光',
    type: TYPE.EXPOSURE,
  },

  ONLINE_CONSULTATION_ENTRY_EXPOSURE: {
    key: '64152986-095e-4f28-8cb6-33c497813910',
    value: () => '客服入口_元素曝光',
    type: TYPE.EXPOSURE,
  },

  ONLINE_CONSULTATION_ENTRY_CLICK: {
    key: '4c18b4b1-49f9-45c1-8d50-ce7ea36fc465',
    value: () => '客服入口_元素点击',
    type: TYPE.CLICK,
  },

  COUPON_DETAIL_CLICK: {
    key: '8b744fc3-7393-4a07-9bd3-877260e30e04',
    value: () => '优惠券详细信息_元素点击',
    type: TYPE.CLICK,
  },
};
