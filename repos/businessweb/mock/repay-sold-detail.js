import soldOrderDetailData from './json/hbloandeal/repay/pending/sold/detail.json';

const delay = (ms) =>
  new Promise((resolve) => {
    setTimeout(resolve, ms);
  });

export default {
  /**
   * 出让订单-合作机构详情接口 Mock 数据
   */
  'POST /apimock/hbloandeal/repay/pending/sold/detail': async (req, res) => {
    await delay(1000);
    res.json(soldOrderDetailData);
  },
};
