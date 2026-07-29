import accountVcodeErr from './creditpay/dataCreditPay/account/vcode/err.json';
import dcpIdCardConfig from './creditpay/dataCreditPay/idCard/supplier/config.json';
import dcpFaceConfig from './creditpay/dataCreditPay/liveness/supplier/config.json';
import { mainPageRes1 } from './creditpay/dataCreditPay/mainPage';
import { getMonthBillDetailV2Res } from './creditpay/enjoyPay/getMyBill/v2';
import { transInfoRes1 } from './creditpay/enjoyPay/trans/info';
import { tradeStageRes1 } from './creditpay/enjoyPayBill/query/tradeStage';
import copyCardNo from './json/dcp/home/copyCardNo.json';
import enjoyPayBill from './json/dcp/home/enjoyPayBill.json';
import mainPageHaveCoupon from './json/dcp/home/mainPage_haveCoupon.json';
import updateTradeStage from './json/dcp/home/updateTradeStage.json';
import vcode from './json/dcp/home/vcode.json';
import { billRecordDetail } from './json/dcpBill/dcpBillMonth';
import getMonthBillDetailV2 from './json/dcpBill/getMonthBillDetailV2.json';
import dcpdetail from './json/dcpdetail.json';

const delay = (ms) =>
  new Promise((resolve) => {
    setTimeout(resolve, ms);
  });

export default {
  '/apimock/creditpay/dataCreditPay/mainPage': async (req, res) => {
    await delay(1000);
    res.json(mainPageRes1 || mainPageHaveCoupon);
  },

  '/apimock/creditpay/enjoyPayBill/query/tradeStage': async (req, res) => {
    // await delay(1000);
    res.json(tradeStageRes1 || enjoyPayBill);
  },

  'POST /apimock/creditpay/dataCreditPay/vcode/send': async (req, res) => {
    // await delay(1000);
    res.json(vcode);
  },

  'POST /apimock/creditpay/dataCreditPay/cardNo/copy': async (req, res) => {
    // await delay(1000);
    res.json(copyCardNo);
  },

  'POST /apimock/creditpay/enjoyPayBill/update/tradeStage': async (
    req,
    res,
  ) => {
    // await delay(1000);
    res.json(updateTradeStage);
  },

  '/apimock/creditpay/enjoyPay/getMyBill/v2': async (req, res) => {
    // await delay(1000);
    res.json(getMonthBillDetailV2Res || getMonthBillDetailV2);
  },

  '/apimock/creditpay/enjoyPay/trans/info': async (req, res) => {
    // await delay(1000);
    res.json(transInfoRes1 || billRecordDetail);
  },

  '/apimock/creditpay/dataCreditPay/limit/details/page': async (req, res) => {
    // await delay(1000);
    res.json(dcpdetail);
  },

  'POST /apimock/creditpay/dataCreditPay/account/vcode': async (req, res) => {
    const isErr = true;
    if (isErr) {
      res.status(422);
      return res.json(accountVcodeErr);
    }

    return res.json({});
  },

  'POST /apimock/creditpay/dataCreditPay/account/vcode/v2': async (
    req,
    res,
  ) => {
    res.json({
      seqNo: '123456',
    });
  },

  // DCP人脸页人脸配置
  'GET /apimock/creditpay/dataCreditPay/liveness/supplier/config': async (
    req,
    res,
  ) => {
    return res.json(dcpFaceConfig);
  },

  // DCP身份证页身份证OCR配置
  'GET /apimock/creditpay/dataCreditPay/idCard/supplier/config': async (
    req,
    res,
  ) => {
    return res.json(dcpIdCardConfig);
  },
};
