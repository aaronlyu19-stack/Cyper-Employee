const onlineRouters = [
  {
    exact: true,
    path: '/',
    component: '@/pages/dcp/dcphome/index',
  },
];

/**
 * @description: 慎重添加离线包路由，会增加体积！！
 */
const offlineRouters = [
  {
    exact: true,
    path: '/dcp-home',
    component: '@/pages/dcp/dcphome/index',
  },
  {
    exact: true,
    path: '/dcp-detail',
    component: '@/pages/dcp/dcphome-detail/index',
  },
  {
    exact: true,
    path: '/dcp-safety',
    component: '@/pages/dcp/safety/index',
  },
  {
    exact: true,
    path: '/dcp-lead',
    component: '@/pages/dcp/lead/index',
  },
  {
    exact: true,
    path: '/dcp-identification',
    component: '@/pages/dcp/identification/index',
  },
  {
    exact: true,
    path: '/dcp-face',
    component: '@/pages/dcp/face/index',
  },
  {
    exact: true,
    path: '/dcp-card',
    component: '@/pages/dcp/card/index',
    title: '激活信息确认',
  },
  {
    exact: true,
    path: '/dcp-banklist',
    component: '@/pages/dcp/bankList/index',
  },
  {
    exact: true,
    path: '/dcp-openSuccess',
    component: '@/pages/dcp/open-success/index',
  },
  {
    exact: true,
    path: '/dcp-openError',
    component: '@/pages/dcp/open-error/index',
  },
  {
    exact: true,
    path: '/dcp-waitOpenAccount',
    component: '@/pages/dcp/wait-openAccount/index',
  },
  {
    exact: true,
    path: '/dcp-retrieveInfo',
    component: '@/pages/dcp/retrieve-info/index',
  },
  {
    exact: true,
    path: '/dcp-bindFail',
    component: '@/pages/dcp/bind-fail/index',
  },
  {
    exact: true,
    path: '/dcp-updateAccount',
    component: '@/pages/dcp/UpdateInfo/index',
  },
  {
    exact: true,
    path: '/dcp-transfer',
    component: '@/pages/dcp/transfer/index',
  },
  {
    exact: true,
    path: '/dcp-fallback',
    component: '@/pages/dcp/fallback/index',
  },
  {
    exact: true,
    path: '/repayment',
    component: '@/pages/repayment/index/index',
  },
  {
    exact: true,
    path: '/repayment-confirm',
    component: '@/pages/repayment/confirm/index',
  },
  {
    exact: true,
    path: '/repayment-result',
    component: '@/pages/repayment/result/index',
  },
  {
    exact: true,
    path: '/repayment-public',
    component: '@/pages/repayment/public/index',
  },
  {
    exact: true,
    path: '/repayment-transfer',
    component: '@/pages/repayment/transfer/index',
  },
  {
    exact: true,
    path: '/dcpBill',
    component: '@/pages/dcpBill/billHome/index',
  },
  {
    exact: true,
    path: '/dcpBill-detail',
    component: '@/pages/dcpBill/billDetail/index',
  },
  {
    exact: true,
    path: '/dcpBill-monthDetail',
    component: '@/pages/dcpBill/monthDetail/index',
  },
  {
    exact: true,
    path: '/dcpBill-transactionDetail',
    component: '@/pages/dcpBill/transactionDetail/index',
  },
  {
    exact: true,
    path: '/repayment-face',
    component: '@/pages/repayment/faceVerify/index',
  },
  {
    exact: true,
    path: '/repayment-showProtocol',
    component: '@/pages/repayment/showProtocol/index',
  },
  {
    exact: true,
    path: '/repayment-protocolList',
    component: '@/pages/repayment/generateProtocolList/index',
  },
  {
    exact: true,
    path: '/repayment-negotiateDetail',
    component: '@/pages/repayment/negotiateRepayDetail/index',
  },
  {
    exact: true,
    path: '/repayment-negotiateConfirm',
    component: '@/pages/repayment/negotiateRepayConfirm/index',
  },
  // 贷后减免之赋强公正
  {
    exact: true,
    // 访问路径：/repayment-reduction?reductionNo=abc123
    path: '/repayment-reduction',
    component: '@/pages/repayment/reduction/index',
  },
  {
    exact: true,
    path: '/repayment-allBill',
    component: '@/pages/repayment/allBill/index',
  },
  {
    exact: true,
    path: '/repayment-monthBill',
    component: '@/pages/repayment/monthBill/index',
  },
  // 出让订单-合作机构详情页
  {
    exact: true,
    path: '/repayment-soldOrderDetail',
    component: '@/pages/repayment/soldOrderDetail/index',
  },
  // dcp改造功能六-还享花月账单页
  {
    exact: true,
    path: '/dcp-month-bill',
    component: '@/pages/dcpBill/dcpMonthBill/index',
  },
  // dcp改造功能四-还享花交易流水页
  {
    exact: true,
    path: '/dcp-bill-record',
    component: '@/pages/dcpBill/dcpBillRecord/index',
  },
  // dcp改造功能五-还享花交易流水详情页
  {
    exact: true,
    path: '/dcp-bill-record-detail',
    component: '@/pages/dcpBill/dcpBillRecordDetail/index',
  },
  // dcp改造功能七-还享花全部账单new
  {
    exact: true,
    path: '/dcp-bill-all',
    component: '@/pages/dcpBill/dcpAllBill/index',
  },
  {
    exact: true,
    path: '/dcpBill-detailV2',
    component: '@/pages/dcpBill/billDetailV2/index',
  },
  {
    exact: true,
    path: '/dcpBill-monthDetailV2',
    component: '@/pages/dcpBill/monthDetailV2/index',
  },
  {
    exact: true,
    path: '/tradeRecord',
    component: '@/pages/tradeRecord/home/index',
  },
  {
    exact: true,
    path: '/tradeRecord-loanDetail',
    component: '@/pages/tradeRecord/loanDetail/index',
  },
  {
    exact: true,
    path: '/tradeRecord-repayDetail',
    component: '@/pages/tradeRecord/repayDetail/index',
  },
  {
    exact: true,
    path: '/tradeRecord-overdueImpact',
    component: '@/pages/tradeRecord/overdueImpact/index',
  },
  {
    exact: true,
    path: '/tradeRecord-loanInfo',
    component: '@/pages/tradeRecord/loanInfo/index',
  },
  {
    exact: true,
    path: '/tradeRecord-couponInfo',
    component: '@/pages/tradeRecord/couponInfo/index',
  },
  {
    exact: true,
    path: '/tradeRecord-amcDetail',
    component: '@/pages/tradeRecord/amcDetail/index',
  },
  {
    exact: true,
    path: '/repayment-cooperationRepay', // 还款至合作机构收银台
    component: '@/pages/repayment/cooperationRepay/index',
  },
];

const getPages = () => {
  if (process.env.UMI_ENV === 'offline') {
    return offlineRouters;
  }

  return [...offlineRouters, ...onlineRouters];
};

module.exports = getPages();
