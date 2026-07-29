import { dcpCardPageData } from './creditpay/dataCreditPay/account/card/index.js';
import { getMyBillDetailRes } from './creditpay/enjoyPayBill/getMyBillDetail/index.js';
import bindFail from './json/dcp/bindFail.json';
import bindQuery from './json/dcp/bindQuery.json';
import buttonPay from './json/dcp/buttonPay.json';
import dcpCard from './json/dcp/card.json';
import layouts from './json/dcp/layouts.json';
import lead from './json/dcp/leadPage2.json';
import leadBtn from './json/dcp/leadPreOpen.json';
import mainPageV1 from './json/dcp/mainPage.json';
import openError from './json/dcp/openError.json';
import repayCheck from './json/dcp/repayCheck.json';
import updateAccount from './json/dcp/updateAccount.json';
import waitOpenAccount from './json/dcp/waitOpenAccount2.json';
import {
  monthBill,
  repayCheckSubmitRes,
  transDetails,
} from './json/dcpBill/dcpBillMonth';
import getMyBill from './json/dcpBill/getMyBill.json';
import getMyBillDetail from './json/dcpBill/getMyBillDetail.json';
import getMyBillList from './json/dcpBill/getMyBillList.json';
import getMyMonthBill from './json/dcpBill/getMyMonthBill.json';
import { couponData, vcodeRes } from './json/repayment/confirmStorage.js';
import retrialJson from './json/repayment/fackFreeRepayRetrial.json';
import publicDescription from './json/repayment/publicDescription.json';
import publicDescription_v2 from './json/repayment/publicDescription_v2.json';
import repaymentIndex from './json/repayment/repaymentIndex.json';
import resultPayed from './json/repayment/resultPayed.json';
import { getScenario } from './scenarios/index';

const delay = (ms) =>
  new Promise((resolve) => {
    setTimeout(resolve, ms);
  });

export default {
  '/apimock/creditpay/dataCreditPay/mainPage?v=1': async (req, res) => {
    await delay(1000);
    res.json(mainPageV1);
  },
  '/apimock/clientview/h5/layouts': async (req, res) => {
    res.json(layouts);
  },
  '/apimock/creditpay/dataCreditPay/account/guide': async (req, res) => {
    res.json(lead);
  },
  '/apimock/creditpay/dataCreditPay/account/preOpen': async (req, res) => {
    res.json(leadBtn);
  },
  '/apimock/creditpay/dataCreditPay/account/card': async (req, res) => {
    res.json(dcpCardPageData || dcpCard);
  },
  '/apimock/creditpay/dataCreditPay/account/open/result/fail': async (
    req,
    res,
  ) => {
    res.json(openError);
  },
  '/apimock/creditpay/dataCreditPay/account/open/result': async (req, res) => {
    res.json(waitOpenAccount);
  },
  '/apimock/creditpay/dataCreditPay/account/bind/fail/query': async (
    req,
    res,
  ) => {
    res.json(bindFail);
  },
  '/apimock/creditpay/dataCreditPay/account/debit/query': async (req, res) => {
    res.json(updateAccount);
  },
  '/apimock/creditpay/dataCreditPay/account/button/pay': async (req, res) => {
    res.json(buttonPay);
  },
  '/apimock/creditpay/dataCreditPay/account/bind/query': async (req, res) => {
    res.json(bindQuery);
  },
  '/apimock/hbloandeal/repay/pending/v2/my': async (req, res) => {
    res.json(repaymentIndex);
  },
  '/apimock/hbloandeal/repay/support/offline/reserve/description': async (
    req,
    res,
  ) => {
    res.json(publicDescription_v2 || publicDescription);
  },
  'POST /apimock/hbloandeal/repay/repayTrial': async (req, res) => {
    res.json(couponData);
  },
  'POST /apimock/hbloandeal/card/vcode/send': async (req, res) => {
    res.json(vcodeRes);
  },
  '/apimock/hbloandeal/repay/pending/repayResult/ad8d532d-fe34-4d64-9851-e6e615a92267':
    async (req, res) => {
      res.json(resultPayed);
    },
  '/apimock/creditpay/enjoyPayBill/getMyBill': async (req, res) => {
    res.json(getMyBill);
  },
  '/apimock/creditpay/enjoyPayBill/getMyBillDetail': async (req, res) => {
    res.json(getMyBillDetailRes || getMyBillDetail);
  },
  '/apimock/creditpay/enjoyPayBill/getMyMonthBill': async (req, res) => {
    res.json(getMyMonthBill);
  },
  '/apimock/creditpay/enjoyPayBill/getMyBillList': async (req, res) => {
    res.json(getMyBillList);
  },
  '/apimock/hbloandeal/enjoypay/repay/repayCheck': async (req, res) => {
    res.json(repayCheck);
  },
  'POST /apimock/hbloandeal/repay/pending/retrial': async (req, res) => {
    res.json(retrialJson);
  },
  '/apimock/creditpay/enjoyPay/trans/details': async (req, res) => {
    res.json(transDetails);
  },
  '/apimock/creditpay/enjoyPay/month/bill/page': async (req, res) => {
    res.json(monthBill);
  },
  'POST /apimock/hbloandeal/repay/repayAudit/submit': async (req, res) => {
    // 尝试使用场景化配置
    const isScenario = await getScenario(req, res, 'repayAuditSubmit');
    if (isScenario) return;

    res.json(repayCheckSubmitRes);
  },
};
