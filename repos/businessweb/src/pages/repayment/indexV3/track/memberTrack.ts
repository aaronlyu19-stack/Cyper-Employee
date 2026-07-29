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

// 属于还款-我的账单的资源位埋点

export const REPAYMENT_MEMBER_TRACK = {
  // 我的账单_会员资源位_元素曝光
  MEMBER_RES_EXPOSURE: {
    key: '3906276a-26cf-4f40-a4dd-74a8a7ad3729',
    value: '会员资源位_元素曝光',
    type: trackTypes.EXPOSURE,
  },
  // 我的账单_会员资源位_元素点击
  MEMBER_RES_CLICK: {
    key: 'aaa4188c-4eb8-4e92-84c7-6f50864ceeee',
    value: '会员资源位_元素点击',
    type: trackTypes.CLICK,
  },
  MEMBER_BTN_EXPOSURE: {
    key: '737a32df-35e7-4579-90b3-3aa622baa551',
    value: '购买会员按钮_元素曝光',
    type: trackTypes.EXPOSURE,
  },
  MEMBER_BTN_CLICK: {
    key: 'c7aa849e-efd5-4119-8583-4d53bc00407c',
    value: '购买会员按钮_元素点击',
    type: trackTypes.CLICK,
  },
  // 我的账单_会员资源位_链接：_元素曝光
  MEMBER_LINK_EXPOSURE: {
    key: '0aaf04f4-d53f-4fe3-9ed5-68c792019e4c',
    value: '会员资源位_链接：${}_元素曝光',
    type: trackTypes.EXPOSURE,
  },
  // 我的账单_会员资源位_链接：_元素点击
  MEMBER_LINK_CLICK: {
    key: 'a4fa1242-5484-4da0-b245-b7fe29a4214d',
    value: '会员资源位_链接：${}_元素点击',
    type: trackTypes.EXPOSURE,
  },
};
