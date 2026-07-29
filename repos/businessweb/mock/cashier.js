import apply from './cashier/v2/apply/1.json';
import apply2 from './cashier/v2/apply/2.json';
import pay from './cashier/v2/pay/1.json';

export default {
  'POST /cashier/v2/apply': (req, res) => {
    // 手动切换支付方式：
    // true: 返回支付宝支付 (apply - availablePayWay: ["ALI_PAY"])，用于测试支付宝直连
    // false: 返回银行卡支付 (apply2 - availablePayWay: ["BANK_CARD_PAY"])
    const useAlipay = true;

    if (useAlipay) {
      res.json(apply);
    } else {
      res.json(apply2);
    }
  },

  'POST /cashier/v2/pay': (req, res) => {
    res.json(pay);
  },
};
