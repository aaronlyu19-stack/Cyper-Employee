const TYPE = {
  CLICK: '$click',
  EXPOSURE: '$show',
};

interface OrderInfo {
  order_no: string;
  stage_no: string[];
}

export const REPAYMENT_MONTH_BILL_PAGE_TRACK_POINT = {
  PAGE_NAME: '月账单明细_全部账单_月账单明细',
  PAGE_EXPOSURE: {
    key: 'c051dfb8-4cca-4c1a-a050-a98825903acb',
    value: () => '元素曝光',
    type: TYPE.EXPOSURE,
  },

  OVERDUE_TAG_EXPOSURE: {
    key: 'b5350ad3-0600-45c6-97f2-508c16d574ff',
    value: () => '逾期标志_元素曝光',
    type: TYPE.EXPOSURE,
  },

  FREE_REPAY_TAG_EXPOSURE: {
    key: '1a64642e-6540-4f9f-999c-44b45db6704c',
    value: () => '灵活还款_元素曝光',
    type: TYPE.EXPOSURE,
  },

  LOAN_DETAIL_ENTRY_CLICK: {
    key: 'a6ba7575-04f3-4d55-aca2-2f681f08ac26',
    value: () => '借款详情_元素点击',
    type: TYPE.CLICK,
  },

  DCP_DETAIL_ENTRY_CLICK: {
    key: 'caaced4b-cfb0-496c-9624-2e56432ab8e5',
    value: () => '还享花账单详情_元素点击',
    type: TYPE.CLICK,
  },
};

export const REPAYMENT_MONTH_BILL_PAGE_EXTRA_TRACK_POINT = {
  BILL_ITEM_EXPOSURE: {
    key: '9d414562-6bec-4847-86a0-4b02ea631d7b',
    value: () => '月账单明细_账单明细_元素曝光',
    type: TYPE.EXPOSURE,
    extraData: (orderInfo: OrderInfo) => orderInfo,
  },

  BILL_ITEM_RIGHT_CLICK: {
    key: '303970bd-2a33-4ef0-8410-a322921e7f2d',
    value: () => '月账单明细_详情链接_元素点击',
    type: TYPE.CLICK,
    extraData: (orderInfo: OrderInfo) => orderInfo,
  },
};
