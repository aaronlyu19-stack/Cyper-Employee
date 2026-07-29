import { getScenario } from './scenarios/index';
import create from './vipship/order/create.json';
import createNowPay from './vipship/order/createNowPay.json';
import getOrderInfoByTransId from './vipship/order/getOrderInfoByTransId.json';
import entry from './vipship/tying/popup/entry.json';
import entry2 from './vipship/tying/popup/entry2.json';
import entry3 from './vipship/tying/popup/entry3.json';
import show from './vipship/tying/popup/show.json';
import show2 from './vipship/tying/popup/show2.json';

export const delay = (ms) =>
  new Promise((resolve) => {
    setTimeout(resolve, ms);
  });

export default {
  '/apimock/vipship/tying/popup/entry': async (req, res) => {
    // 尝试使用场景化配置
    const isScenario = await getScenario(req, res, 'membershipEntryInfo');
    if (isScenario) return;

    // await delay(3000);
    res.json(entry3 || entry2 || entry);
  },

  '/vipship/tying/popup/show': async (req, res) => {
    // 尝试使用场景化配置
    const isScenario = await getScenario(req, res, 'membershipPopupShow');
    if (isScenario) return;

    res.json(show2 || show);
  },

  'POST /vipship/order/create': (req, res) => {
    // 手动切换支付方式：
    // true: 返回支付宝直连 (create - thirdPayType: "AliPay")，用于测试支付宝直连
    // false: 返回NowPay支付 (createNowPay - thirdPayType: "NowPay")
    const useAlipayDirect = true;

    if (useAlipayDirect) {
      res.json(create);
    } else {
      res.json(createNowPay);
    }
  },

  '/vipship/isVipOpenOrInitAccount4Obj': (req, res) => {
    res.json({
      status: true,
    });
  },

  '/vipship/order/getOrderInfoByTransId': (req, res) => {
    res.json(getOrderInfoByTransId);
  },
};
