const TYPE = {
  CLICK: '$click',
  EXPOSURE: '$show',
};

export const TRACK_POINT = {
  // 还享花交易记录页
  DCP_BILL_RECORD_PAGE_EXPLOSURE: {
    key: '1e9664b7-203f-45f9-8421-c0f0085c1d88',
    value: '交易记录页_页面曝光',
    type: TYPE.EXPOSURE,
  }, // {页面名称}_交易记录页_页面曝光
  DCP_BILL_RECORD_CLICK: {
    key: '7ed8a171-5580-4bdb-8a76-5c6d345b4f92',
    value: '查看交易记录_元素点击',
    type: TYPE.CLICK,
  }, // {页面名称}_查看交易记录_元素点击
  DCP_BILL_RECORD_MONTH_SELECT_CLICK: {
    key: 'bbdc5632-7a1a-4a7d-b8b7-312b52d8a09a',
    value: '选择月份_元素点击',
    type: TYPE.CLICK,
  }, // {页面名称}_选择月份_元素点击
  DCP_BILL_RECORD_NAV_BACK_CLICK: {
    key: '12bd0ccb-0f05-4a07-81bc-8f18b43efd6d',
    value: '后退_元素点击',
    type: TYPE.CLICK,
  }, // {页面名称}_后退_元素点击

  // 还享花账单主页
  DCP_BILL_HOME_PAGE_EXPLOSURE: {
    key: '263a3f4c-5b0f-41cf-a7df-71d55b8f450d',
    value: '页面曝光',
    type: TYPE.EXPOSURE,
  }, // {页面名称}_页面曝光
  DCP_BILL_HOME_NAV_BACK_CLICK: {
    key: '3dc6f29a-6766-47b6-9aaf-219c7728bc0b',
    value: '后退_元素点击',
    type: TYPE.CLICK,
  }, // {页面名称}_后退_元素点击
  DCP_BILL_HOME_ONLINE_CONSULT_CLICK: {
    key: 'a89a5199-f40c-4c06-bff3-b4ca0274efa0',
    value: '在线客服_元素点击',
    type: TYPE.CLICK,
  }, // {页面名称}_在线客服_元素点击
  DCP_BILL_HOME_MONTH_SELECT_CLICK: {
    key: '82cffede-7d28-4c92-9d59-82b425a5be27',
    value: '选择月份_元素点击',
    type: TYPE.CLICK,
  }, // {页面名称}_选择月份_元素点击
  DCP_BILL_HOME_ALL_BILL_CLICK: {
    key: '9ee54ec8-4598-434c-b1c6-e54322addb20',
    value: '全部账单_元素点击',
    type: TYPE.CLICK,
  }, // {页面名称}_全部账单_元素点击
  DCP_BILL_HOME_AMOUNT_DESC_CLICK: {
    key: '734ae43d-6c17-4d52-98e3-cba2c4dec4e0',
    value: '金额说明_元素点击',
    type: TYPE.CLICK,
  }, // {页面名称}_金额说明_元素点击
  DCP_BILL_HOME_REPAYMENT_BUTTON_CLICK: {
    key: 'f80e0a61-875c-4a18-89a7-8dcb994c9b3c',
    value: '还款按钮_元素点击',
    type: TYPE.CLICK,
  }, // {页面名称}_还款按钮_元素点击  带出按钮文案
  DCP_BILL_HOME_CHECK_DETAIL_CLICK: {
    key: '4a8aa395-7f89-4f85-83e7-23746bbb31f8',
    value: '查看明细_元素点击',
    type: TYPE.CLICK,
  }, // {页面名称}_查看明细_元素点击
  DCP_BILL_HOME_BANNER_CLICK: {
    key: 'd4747698-228e-4a08-99b9-d19e7a1afb5c',
    value: 'banner资源位_元素点击',
    type: TYPE.CLICK,
  }, // {页面名称}_banner资源位_元素点击

  // 还享花订单详情页
  DCP_BILL_ORDER_DETAIL_PAGE_EXPLOSURE: {
    key: '93c39088-ff08-49d6-843d-65be9e1b8e04',
    value: '订单详情_页面曝光',
    type: TYPE.EXPOSURE,
  }, // {页面名称}_订单详情_页面曝光
  DCP_BILL_ORDER_DETAIL_NAV_BACK_CLICK: {
    key: 'e4171fa7-0c72-4646-a460-299a559834f1',
    value: '后退_元素点击',
    type: TYPE.CLICK,
  }, // {页面名称}_后退_元素点击
  DCP_BILL_ORDER_DETAIL_CHECK_STAGE_CLICK: {
    key: '2718474a-ca00-469f-a762-ab3d9d816484',
    value: '查看分期信息_元素点击',
    type: TYPE.CLICK,
  }, // {页面名称}_查看分期信息_元素点击
  DCP_BILL_ORDER_DETAIL_REPAYMENT_BUTTON_CLICK: {
    key: 'b594e258-b060-4a67-bd8b-c2ddf82976f8',
    value: '还款按钮_元素点击',
    type: TYPE.CLICK,
  }, // {页面名称}_还款按钮_元素点击

  // 还享花月账单详情页 还享花账单详情页
  DCP_BILL_MONTH_DETAIL_PAGE_EXPLOSURE: {
    key: '66b66d29-e99b-4259-af27-5636b5698c4c',
    value: '页面曝光',
    type: TYPE.EXPOSURE,
  }, // {页面名称}_页面曝光
  DCP_BILL_MONTH_DETAIL_NAV_BACK_CLICK: {
    key: 'ce012fb5-6a7d-406e-a6fd-65c2257a4235',
    value: '后退_元素点击',
    type: TYPE.CLICK,
  }, // {页面名称}_后退_元素点击
  DCP_BILL_MONTH_DETAIL_REPAY_AMOUNT_CLICK: {
    key: '86c738d0-0c6b-49ff-930b-02a6030ec99f',
    value: '已还金额说明_元素点击',
    type: TYPE.CLICK,
  }, // {页面名称}_已还金额说明_元素点击
  DCP_BILL_MONTH_DETAIL_ORDER_DETAIL_CLICK: {
    key: 'd54f92d5-465d-4fae-bfde-296e8ba738af',
    value: '订单详情_元素点击',
    type: TYPE.CLICK,
  }, // {页面名称}_订单详情_元素点击
  DCP_BILL_MONTH_DETAIL_REPAYMENT_BUTTON_CLICK: {
    key: '63107bdd-e841-4a2b-9265-2b69e9e8ae44',
    value: '还款按钮_元素点击',
    type: TYPE.CLICK,
  }, // {页面名称}_还款按钮_元素点击

  // 还享花全部账单页
  DCP_BILL_ALL_BILL_PAGE_EXPLOSURE: {
    key: '12866290-ce83-4a8b-bfaa-4d05a538d454',
    value: '页面曝光',
    type: TYPE.EXPOSURE,
  }, // {页面名称}_页面曝光
  DCP_BILL_ALL_BILL_YEARS_SELECT_CLICK: {
    key: '8b656a22-d617-4eee-88c1-5623b5a66bc4',
    value: '选择年份_元素点击',
    type: TYPE.CLICK,
  }, // {页面名称}_选择年份_元素点击
  DCP_BILL_ALL_BILL_CHECK_MONTH_BILL_CLICK: {
    key: 'ac403bfb-8ce2-4773-ac34-19552ff9a217',
    value: '查看月账单_元素点击',
    type: TYPE.CLICK,
  }, // {页面名称}_查看月账单_元素点击
  DCP_BILL_ALL_BILL_NAV_BACK_CLICK: {
    key: '4a7b5f4c-33ba-423d-a199-8bd6111607b5',
    value: '后退_元素点击',
    type: TYPE.CLICK,
  }, // {页面名称}_后退_元素点击
  DCP_BILL_ALL_BILL_REPAYMENT_BUTTON_CLICK: {
    key: 'b795e595-794a-4d06-98b2-7120abcb93df',
    value: '还款按钮_元素点击',
    type: TYPE.CLICK,
  }, // {页面名称}_还款按钮_元素点击

  // 还享花订单信息页
  DCP_BILL_RECORD_DETAIL_PAGE_EXPLOSURE: {
    key: '81f79c84-16d0-4701-9c99-29cdd76d0140',
    value: '页面曝光',
    type: TYPE.EXPOSURE,
  }, // {页面名称}_页面曝光
  DCP_BILL_RECORD_DETAIL_NAV_BACK_CLICK: {
    key: 'e36918e6-7eed-40a0-a873-0a13a53d9152',
    value: '后退_元素点击',
    type: TYPE.CLICK,
  }, // {页面名称}_后退_元素点击
  DCP_BILL_RECORD_DETAIL_ORDER_DETAIL_CLICK: {
    key: '9057c302-bbf1-42da-9095-c87fe823d755',
    value: '查看订单详情_元素点击',
    type: TYPE.CLICK,
  }, // {页面名称}_查看订单详情_元素点击
};
