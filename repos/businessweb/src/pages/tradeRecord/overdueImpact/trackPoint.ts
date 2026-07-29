const TYPE = {
  CLICK: '$click',
  EXPOSURE: '$show',
};

export const TRADE_RECORD_OVERDUE_IMPACT_PAGE_TRACK_POINT = {
  PAGE_NAME: '逾期影响',
  NAV_BACK_ICON_CLICK: {
    key: 'dd58cbbd-d34b-49d2-a5f1-8c6bcf7ca9e6',
    value: () => '返回_元素点击',
    type: TYPE.CLICK,
  },

  ONLINE_CONSULTATION_ENTRY_EXPOSURE: {
    key: 'e2c171db-78f9-43c8-add6-3812e41c1473',
    value: () => '客服入口_元素曝光',
    type: TYPE.EXPOSURE,
  },

  ONLINE_CONSULTATION_ENTRY_CLICK: {
    key: 'c750e49f-91a6-4a3f-a324-bd61f48336fa',
    value: () => '客服入口_元素点击',
    type: TYPE.CLICK,
  },
};
