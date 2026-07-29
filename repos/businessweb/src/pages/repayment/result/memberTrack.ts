export const trackTypes = {
  CLICK: '$click',
  EXPOSURE: '$show',
};

export const MEMBER_BANNER = {
  BANNER_EXPOSURE: {
    key: '305c2df5-4aad-4af0-aced-51390fe30827',
    value: '营销栏位_元素曝光',
    type: trackTypes.EXPOSURE,
  },

  BANNER_BUTTON_EXPOSURE: {
    key: '5955c9fa-17df-4bed-abab-1936616bd54e',
    value: '营销栏位_开通按钮_元素曝光',
    type: trackTypes.EXPOSURE,
  },

  BANNER_BUTTON_CLICK: {
    key: 'c0f66ed2-951f-4655-a8e8-628499a9d684',
    value: '营销栏位_开通按钮_元素点击',
    type: trackTypes.CLICK,
  },
};

export const MEMBER_POPUP = {
  POPUP_EXPOSURE: {
    key: 'c0693ecf-7eb5-4d0d-8061-56f5fad766ed',
    value: '营销栏位_会员浮窗_元素曝光',
    type: trackTypes.EXPOSURE,
  },

  POPUP_BUTTON_CLICK: {
    key: '32718e03-7133-4734-b13a-bc314399f373',
    value: '营销栏位_会员浮窗_开通按钮_元素点击',
    type: trackTypes.CLICK,
  },

  POPUP_CLOSE_CLICK: {
    key: '0636bf8e-7130-4cfb-84ac-a4b538b76461',
    value: '营销栏位_会员浮窗_关闭按钮_元素点击',
    type: trackTypes.CLICK,
  },
};

export const RESULT_MEMBER_TRACK = {
  // 还款结果页_会员资源位_元素曝光
  MEMBER_RES_EXPOSURE: {
    key: '720538f4-5185-421b-911f-b1e9c75aa201',
    value: '会员资源位_元素曝光',
    type: trackTypes.EXPOSURE,
  },
  // 还款结果页_会员资源位_元素点击
  MEMBER_RES_CLICK: {
    key: '2bd38877-7b95-45a7-8bdf-51ec77f6a409',
    value: '会员资源位_元素点击',
    type: trackTypes.CLICK,
  },
  // 还款结果页_结果页toast_元素曝光
  MEMBER_TOAST_EXPOSURE: {
    key: '8c89536e-62f1-40ab-86c8-e0c2b62217da',
    value: '结果页toast_元素曝光',
    type: trackTypes.EXPOSURE,
  },
  // 还款结果页_会员资源位_链接：_元素曝光
  MEMBER_LINK_EXPOSURE: {
    key: 'b669eb9d-8c02-4626-a747-93a52ca639a0',
    value: '会员资源位_链接：${}_元素曝光',
    type: trackTypes.EXPOSURE,
  },
  // 还款结果页_会员资源位_链接：_元素点击
  MEMBER_LINK_CLICK: {
    key: 'd45e4fc3-7507-4c5b-b959-5b732337dd5d',
    value: '会员资源位_链接：${}_元素点击',
    type: trackTypes.EXPOSURE,
  },
};
