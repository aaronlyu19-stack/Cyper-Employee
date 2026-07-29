/**
 * 对账单列表进行排序
 * 将包含支持支付分期的订单排在前面，其余订单排在后面
 * 两部分内部保持原有的时间顺序
 * @param {Array} billInfoList - 原始账单列表
 * @returns {Array} 排序后的账单列表
 */
function sortAmcBillInfoList(billInfoList) {
  // 容错：如果传入的不是数组，返回空数组
  if (!Array.isArray(billInfoList)) {
    return billInfoList;
  }

  // 将订单分为两组：包含支持支付分期的订单 和不包含支持支付分期的订单;
  const withSupportPay = [];
  const withoutSupportPay = [];

  billInfoList.forEach((bill) => {
    // 容错：确保 bill 存在且 billRepayInfoList 是数组
    if (!bill || !Array.isArray(bill.billRepayInfoList)) {
      // 如果数据结构异常，归类到不支持支付组
      withoutSupportPay.push(bill);
      return;
    }

    // 检查该订单是否包含支持支付的分期
    const hasSupportPay = bill.billRepayInfoList.some(
      (repayInfo) => repayInfo?.supportPay === true,
    );

    if (hasSupportPay) {
      withSupportPay.push(bill);
    } else {
      withoutSupportPay.push(bill);
    }
  });

  // 合并两组，支持支付的在前，不支持的在后
  return [...withSupportPay, ...withoutSupportPay];
}

export { sortAmcBillInfoList };
