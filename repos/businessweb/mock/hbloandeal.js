/* eslint-disable @typescript-eslint/no-unused-vars */
import { repayTransDetailsRes } from './hbloandeal/enjoypay/repay/trans/details';
import { repayInfoData } from './hbloandeal/lend/detail/orderNo';
import { lendDetailDataV2Res } from './hbloandeal/repay/detail/lend/v2';
import { modalData } from './hbloandeal/repay/detail/repay/order/olderNo';
import {
  repayByAlipay,
  repayByWechat,
} from './hbloandeal/repay/detail/repay/repayApplyNo';
import {
  repayDetailV2Res,
  repayDetailV2Res2,
  repayDetailV2Res3,
} from './hbloandeal/repay/detail/repay/v2';
import {
  loanDetailPageData,
  loanDetailPageData3,
} from './hbloandeal/repay/order/detail/detail';
import {
  overdueBillInfo,
  overdueBillInfo2,
  overdueBillInfo3,
  overdueBillInfo4,
} from './hbloandeal/repay/order/overdue/info';
import { monthBillData } from './hbloandeal/repay/pending/month';
import { totalBillRes, totalBillRes2 } from './hbloandeal/repay/pending/total';
import {
  myPageData,
  myPageData2,
  myPageData3,
} from './hbloandeal/repay/pending/v3/my';
import { calendarSetting } from './hbloandeal/repay/setting/info/calendarSetting';
import { couponInfoPage } from './hbloandeal/used/coupon/info';
/**
 * 还款试算接口 Mock 数据
 * repayCheckSubmitRes: 审核中拦截弹窗(单按钮-我知道了)
 * repayCheckSubmitRes2: 审核中拦截弹窗(双按钮-提交审核)
 * repayCheckSubmitRes4: 提前结清优惠券挽留弹窗(已使用优惠券场景)
 * repayCheckSubmitRes5: AMC费用拦截+提前结清挽留弹窗(组合场景)
 * repayCheckSubmitAmcPopupInfo: AMC其他服务费未还拦截弹窗
 */
import {
  repayCheckSubmitRes,
  repayCheckSubmitRes2,
  repayCheckSubmitRes4,
  repayCheckSubmitRes5,
} from './json/dcpBill/dcpBillMonth';
import repayLogTabData from './json/hbloandeal/repay/detail/repay/log.json';
import loanDetailPageDataV2 from './json/hbloandeal/repay/order/detail/*/v2.json';
import loanDetailPageDataV2WithNotice from './json/hbloandeal/repay/order/detail/*/v2_with_notice.json';
import overdueBillInfoWithAmc from './json/hbloandeal/repay/order/overdue/overdueBillInfoWithAmc.json';
import repayCheckSubmitAmcPopupInfo from './json/hbloandeal/repay/pending/repayCheckSubmit/amcPopupInfo.json';
import repayCheckSubmitNormal from './json/hbloandeal/repay/pending/repayCheckSubmit/normal.json';
import myNextMonthData from './json/hbloandeal/repay/pending/v3/my_nextMonth.json';
import myTotalData from './json/hbloandeal/repay/pending/v3/my_total.json';
import confirmViewData from './json/repayment/negotiateDetail/confirmView/confirmView.json';
import loginViewData from './json/repayment/negotiateDetail/confirmView/loginView.json';
import notarizationViewData from './json/repayment/negotiateDetail/confirmView/NotarizationView.json';
import {
  default as signContractViewDataFail,
  default as signContractViewNoData,
} from './json/repayment/negotiateDetail/confirmView/SignContractViewFail.json';
import timeoutViewData from './json/repayment/negotiateDetail/confirmView/timeoutView.json';
import negotiateDetailBillData from './json/repayment/negotiateDetail/detailView/detailInfo.json';
import protocolList from './json/repayment/negotiateDetail/protocolList/list.json';
import { data as protocolText } from './json/repayment/negotiateDetail/protocolList/protocolText';
import repaymentResultPageData from './json/repayment/resultStorage.json';
import { buildScenarioRoutes } from './scenarios/index';

const delay = (ms) =>
  new Promise((resolve) => {
    setTimeout(resolve, ms);
  });

// ============================================================
// 场景化路由：通过 ROUTE_MAP 自动注册，支持 ?mockScenario=xxx 切换
// 新增接口只需：1) types.ts ROUTE_MAP 加一行  2) 场景文件夹加 handler
// ============================================================
const scenarioRoutes = buildScenarioRoutes({
  overdueInfo: async (_req, res) => {
    res.json({
      ...overdueBillInfoWithAmc, // 显示AMC费用未还的拦截弹窗
      // ...overdueBillInfo3, // 灵活还款订单-带AMC弹窗
      // ...overdueBillInfo4, // 灵活还款订单-无AMC弹窗
      // ...overdueBillInfo2, // 非灵活还款订单
      // ...overdueBillInfo, // 灵活还款订单-基础逾期数据
    });
  },

  orderDetailV2: async (req, res) => {
    if (req.query.repayType === 'AMC') {
      res.json(
        loanDetailPageData3 || loanDetailPageData || loanDetailPageDataV2,
      );
      return;
    }
    res.json({
      ...loanDetailPageDataV2WithNotice, // 还款引导栏+日历提醒栏
      // ...loanDetailPageDataV2, // 基础还款中状态(无提示栏)
      // ...loanDetailPageData, // 逾期状态+协商还款场景
    });
  },

  repayCheckSubmit: async (req, res) => {
    console.log('req.body.totalAmount, ', req.body.totalAmount);
    if (req.body.totalAmount === 6300) {
      res.json(repayCheckSubmitRes2); // (审核中拦截-双按钮)
      return;
    }
    if (req.body.totalAmount === 8926) {
      res.json(repayCheckSubmitRes5); // (AMC费用+提前结清挽留-组合)
      return;
    }
    if (req.body.totalAmount === 1840) {
      res.json(repayCheckSubmitRes4); // 优惠券挽留弹窗
      return;
    }
    res.json({
      ...repayCheckSubmitNormal, // 无拦截弹窗
      // ...repayCheckSubmitAmcPopupInfo, // 显示AMC费用未还的拦截弹窗
    });
  },

  supportStorage: async (_req, res) => {
    res.json(repaymentResultPageData);
  },

  supportStorageSet: async (_req, res) => {
    res.json({
      key: '123',
    });
  },

  transferRepayInit: async (_req, res) => {
    await delay(500);
    res.json({
      success: true,
      code: '0',
      message: '成功',
      data: {
        defaultAmount: 500000,
        maxAmount: 500000,
        transfereeName: '某某资产管理有限公司',
        transferSuccessAmount: 0,
        orderRemainAmount: 500000,
      },
    });
  },

  transferRepaySubmit: async (_req, res) => {
    await delay(1000);
    res.json({
      success: true,
      code: '0',
      message: '提交成功',
      data: {
        repayLogId: 'RL20260310001',
        status: 'PROCESSING',
      },
    });
  },

  cardList: async (_req, res) => {
    await delay(300);
    res.json();
  },

  sendVcode: async (_req, res) => {
    await delay(500);
    res.json({
      needVerifyCode: true,
      mobile: '13812341234',
      seqNo: 'SEQ202604300001',
    });
  },

  repayState: async (_req, res) => {
    await delay(1000);
    res.json({
      success: true,
      code: '0',
      message: '成功',
      data: {
        repayLogId: 'RL20260310001',
        status: 'SUCCESS',
        amount: 500000,
        repayTime: '2026-03-10 14:30:00',
      },
    });
  },

  // sold* 接口无需默认数据，通过 ?mockScenario=scenario-REQ-34389 使用

  // === master 新增：百融还款优化 (REQ-34275) ===
  repaySubmit: async (_req, res) => {
    await delay(3000);
    res.json({
      needVerify: false,
    });
  },

  repayVerify: async (_req, res) => {
    res.json({
      success: true,
    });
  },

  closeRepayOrder: async (_req, res) => {
    res.json({
      success: true,
    });
  },
});

// ============================================================
// 非场景化路由：手动定义，不支持场景切换
// ============================================================
const manualRoutes = {
  '/apimock/hbloandeal/repay/negotiate/plan': async (req, res) => {
    res.json(negotiateDetailBillData);
  },
  '/apimock/hbloandeal/repay/negotiate/info': async (req, res) => {
    const { query } = req;
    let responseData;
    switch (query.status) {
      case '1':
        responseData = loginViewData;
        break;
      case '2':
        responseData = timeoutViewData;
        break;
      case '3':
        responseData = signContractViewNoData;
        break;
      case '4':
        responseData = signContractViewDataFail;
        break;
      case '5':
        responseData = notarizationViewData;
        break;
      default:
        responseData = confirmViewData;
    }
    res.json(responseData);
  },
  '/apimock/hbloandeal/repay/negotiate/getContractInfo': async (req, res) => {
    res.json(protocolList);
  },
  'POST /apimock/hbloandeal/repay/negotiate/getContractContent': async (
    req,
    res,
  ) => {
    res.json(protocolText);
  },
  'POST /apimock/hbloandeal/enjoypay/repay/repayCheck': async (req, res) => {
    res.json(repayCheckSubmitRes2 || repayCheckSubmitRes);
  },
  '/apimock/hbloandeal/repay/detail/repay/undefined': async (req, res) => {
    res.json(repayByAlipay);
  },
  '/apimock/hbloandeal/repay/detail/undefined/v2': async (req, res) => {
    res.json(repayByWechat);
  },
  '/apimock/hbloandeal/repay/detail/repay/order/*': async (req, res) => {
    res.json(modalData);
  },
  '/apimock/hbloandeal/lend/order/detail/undefined': async (req, res) => {
    res.json(repayInfoData);
  },
  '/apimock/hbloandeal/repay/setting/info': async (req, res) => {
    res.json(calendarSetting);
  },
  '/apimock/hbloandeal/used/coupon/info': async (req, res) => {
    res.json(couponInfoPage);
  },
  '/apimock/hbloandeal/repay/pending/v3/my': async (req, res) => {
    const { query } = req;
    const { repaymentType } = query;

    await delay(100);

    const myPageDataMap = {
      RECENT_DAY: myPageData2, // 最全数据状态
      THIS_MONTH: myPageData, // 空数据状态
      NEXT_MONTH: myNextMonthData, // 有数据状态
      TOTAL: myTotalData, // 有数据状态
    };
    res.json(myPageData3 || myPageDataMap[repaymentType] || myPageData3);
  },
  '/apimock/hbloandeal/repay/pending/total': async (req, res) => {
    res.json(totalBillRes || totalBillRes2);
  },
  '/apimock/hbloandeal/repay/pending/month': async (req, res) => {
    res.json(monthBillData);
  },
  '/apimock/hbloandeal/repay/detail/lend/v2': async (_, res) => {
    await delay(Math.random() * 1000 + 1000);
    res.json(lendDetailDataV2Res);
  },

  '/apimock/hbloandeal/repay/detail/repay/v2': async (req, res) => {
    await delay(2000);
    const { query } = req;
    const { pageIndex } = query;
    const result = repayDetailV2Res3 || repayDetailV2Res2 || repayDetailV2Res;
    res.json({
      ...result,
      hasNext: pageIndex < 11,
    });
  },

  '/apimock/hbloandeal/enjoypay/repay/trans/details': async (_, res) => {
    await delay(1000);
    res.json(repayTransDetailsRes);
  },

  '/apimock/hbloandeal/lend/detail/repayLog': async (req, res) => {
    await delay(1000);
    const { query } = req;
    const { pageIndex } = query;
    const result = repayLogTabData;
    res.json({
      ...result,
      hasNext: pageIndex < 11,
    });
  },

  // 缓存数据的接口（POST 存，与 GET 取分开）
  'POST /apimock/hbloandeal/repay/support/storage': async (req, res) => {
    res.json({
      key: '123',
    });
  },
};

export default { ...manualRoutes, ...scenarioRoutes };
