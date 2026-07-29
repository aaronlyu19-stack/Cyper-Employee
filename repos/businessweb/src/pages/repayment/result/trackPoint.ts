const TYPE = {
  CLICK: '$click',
  EXPOSURE: '$show',
};

interface OrderInfo {
  order_no: string;
  stage_no: string[];
}

export const REPAYMENT_REPAY_RESULT_PAGE_TRACK_POINT = {
  PAGE_NAME: '还款结果页',
  PAGE_EXPOSURE: {
    key: 'd621b479-9f7a-4054-a2ee-563a576cbaf2',
    value: () => '还款结果页_页面曝光',
    type: TYPE.EXPOSURE,
    extraData: (orderInfo: OrderInfo) => orderInfo,
  },
};
