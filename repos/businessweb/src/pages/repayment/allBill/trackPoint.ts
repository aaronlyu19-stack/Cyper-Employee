const TYPE = {
  CLICK: '$click',
  EXPOSURE: '$show',
};

// pageName 我的账单_全部账单

export const REPAYMENT_ALL_BILL_PAGE_TRACK_POINT = {
  PAGE_NAME: '全部账单_全部账单',
  PAGE_EXPOSURE: {
    key: '95ca4bdb-1eed-4a78-a862-a6ab79e87ec3',
    value: () => '元素曝光',
    type: TYPE.EXPOSURE,
  },

  TRADE_RECORD_ENTRY_EXPOSURE: {
    key: '0993f774-2462-46bc-a25f-cc2a8d8e3837',
    value: () => '借还记录入口_元素曝光',
    type: TYPE.EXPOSURE,
  },

  TRADE_RECORD_ENTRY_CLICK: {
    key: 'c0ff43b4-3817-4fdc-85bf-9c5db0e0f60e',
    value: () => '借还记录入口_元素点击',
    type: TYPE.CLICK,
  },

  ONLINE_CONSULTATION_ENTRY_EXPOSURE: {
    key: 'c6f2bf0f-5ae2-4048-8583-0261cb7e6300',
    value: () => '客服入口_元素曝光',
    type: TYPE.EXPOSURE,
  },

  ONLINE_CONSULTATION_ENTRY_CLICK: {
    key: '75d816a3-077f-4b0c-a37e-478a94cf8b61',
    value: () => '客服入口_元素点击',
    type: TYPE.CLICK,
  },

  OVERDUE_TAG_EXPOSURE: {
    key: 'ebb6994d-0371-4df7-b06c-795046ff8d5a',
    value: () => '逾期标志_元素曝光',
    type: TYPE.EXPOSURE,
  },

  MONTHLY_BILL_ENTRY_CLICK: {
    key: '24220841-bc28-4c27-9fb9-02d3967a8158',
    value: () => '月账单明细_元素点击',
    type: TYPE.CLICK,
  },
};
