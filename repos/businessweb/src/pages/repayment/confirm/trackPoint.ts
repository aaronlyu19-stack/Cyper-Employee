const TYPE = {
  CLICK: '$click',
  EXPOSURE: '$show',
};

interface OrderInfo {
  order_no: string;
  stage_no: string[];
}

export const REPAYMENT_CONFIRM_PAGE_EXTRA_TRACK_POINT = {
  PAGE_NAME: '还款确认页',
  REPAY_AMOUNT_EXPOSURE: {
    key: 'e95833e1-161e-4ba4-b93a-d89a2059fad1',
    value: () => '应还金额_元素曝光',
    type: TYPE.EXPOSURE,
    extraData: (orderInfo: OrderInfo) => orderInfo,
  },

  REPAY_BUTTON_CLICK: {
    key: 'e6ec2ce4-d66a-4d43-89a6-2b144d36a197',
    value: () => '确认还款按钮_元素点击',
    type: TYPE.CLICK,
    extraData: (orderInfo: OrderInfo) => orderInfo,
  },
};
