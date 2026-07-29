import confplusConfig from './json/confplus/confplusConfig.json';
import { overdueImpactConfig } from './json/confplus/overdueImpact';

const repayment_borrowing_record_visible_config = {
  SEVEN_DAY: false,
  THIRTY_DAY: false,
  THIS_MONTH: false,
  NEXT_MONTH: false,
  RECENT_DAY: true,
  CURRENT_MONTH: true,
  TOTAL: true,
};
const loan_detail_view_config = {
  btnStyleMap: {
    EARLY_REPAY: 'fixed',
    CUSTOMER: 'fixed',
    NEGOTIATE_REPAY: 'fixed',
    REPAY_PROCESSING: 'fixed',
  },
};

const enableV3 = {
  enableV4: true, // 控制走待还页V4版本
  // enableV3: true,
  enableV2: true, // 控制走DCP首页V2
  isShowBanner: true,
  allowShowMemberBanner: true,
  enableRepayTabPagination: true,
};

// 还款确认页走新页面有中转页的逻辑
const newConfirmPage = {
  newConfirm: true,
  enablePendingRepayPage: true,
};

const resultPageGuide = {
  repayResultImageUrl:
    'https://static02.sit.yxmarketing01.com/materialcenter/32d17eb2-ac41-4ba6-a066-f4489ac5f9a3.png',
  repayResultRedirectUrl:
    'https://c.huanbeiloan.com/miscweb/taroweb-transition?needCustomerClose=true&pageLink=pages%2Fwebview%2Findex%3Furl%3Dhttps%3A%2F%2Fc.lattebank.com%2Fcmsweb%2Fpage%2F04377288-310a-4cac-9a2a-829dc07b0dc7',
};

/**
 * 还款支付页 倒计时时间
 */
const countDownTime = {
  countDownTime: 20,
};

// const delay = (ms) => new Promise((resolve) => {
//   setTimeout(resolve, ms);
// });

export default {
  '/apimock/clientface/getConfPlusValue?e': async (req, res) => {
    res.json(confplusConfig);
  },
  '/apimock/clientface/getConfPlusValue': async (req, res) => {
    res.json({
      ...repayment_borrowing_record_visible_config,
      ...loan_detail_view_config,
      ...enableV3,
      ...overdueImpactConfig,
      ...newConfirmPage,
      ...resultPageGuide,
      ...countDownTime,
    });
  },
};
