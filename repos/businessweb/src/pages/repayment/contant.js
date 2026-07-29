// /* global inHb */
import ShuheAPI from '@shuhejs/shuheapi';

import { REPAY_RESULT_POINT } from './buriedPoint';
import {
  addIcon,
  hbLogo,
  noBillV2,
  noInternetV2,
  pendingIcon,
  repayedHeadImg,
  repayingHeadImg,
  successIcon,
} from './img';
import { bizTrack } from './util';

const reaultPageName = '还款结果页';

export const DISABLE_CONTENT =
  '本次交易超出银行卡限额，请换卡或于00:00-22:00期间线下还款';

export const REPAY_TITLE = {
  SEVEN_DAY: '7日待还',
  THIRTY_DAY: '30日待还',
  RECENT_DAY: '近期待还',
  THIS_MONTH: '本月待还',
  NEXT_MONTH: '次月待还',
  TOTAL: '全部待还',
};

export const REPAY_TYPE = {
  SEVEN_DAY: 'SEVEN_DAY',
  THIRTY_DAY: 'THIRTY_DAY',
  RECENT_DAY: 'RECENT_DAY',
  THIS_MONTH: 'THIS_MONTH',
  NEXT_MONTH: 'NEXT_MONTH',
  TOTAL: 'TOTAL',
};

export const CYCLE_TYPE = ['ENJOY_PAY', 'REPAY_ANY'];

export const REPAY_SCENE = {
  repay: 'REPAY',
  sendVcode: 'SEND_VCODE',
};

export const ENJOY_PAY = 'ENJOY_PAY';

export const PAGE_STATUS = {
  AUDIT: ({ message }) => ({
    icon: noBillV2,
    title: message || '暂无待还借款',
  }),
  ACCEPT: ({ text, url, message }) => ({
    icon: noBillV2,
    title: message || '无待还账单',
    buttonName: text,
    onButtonClick: () => {
      ShuheAPI.openUrl(url);
    },
  }),
  NO_INTERNET: (callback) => ({
    icon: noInternetV2,
    title: '抱歉系统开小差了，请重试',
    buttonName: '再次尝试',
    onButtonClick: () => callback && callback(),
  }),
  NO_INTERNET_v2_1: (callback) => ({
    icon: noInternetV2,
    title: '数据加载失败，刷新试试',
    buttonName: '刷新',
    onButtonClick: () => callback && callback(),
  }),
  NO_INTERNET_v2_2: (callback) => ({
    icon: noInternetV2,
    title: '数据加载失败，请退出后重试',
  }),
  APPLY: ({ text, url, message }) => ({
    icon: noBillV2,
    title: message || '你还没有激活额度',
    buttonName: text,
    onButtonClick: () => {
      ShuheAPI.openUrl(url);
    },
  }),
  SEVEN_DAY: ({ message }) => ({
    icon: noBillV2,
    title: message || '7日内无待还账单',
  }),
  THIRTY_DAY: ({ text, url, message }) => ({
    icon: noBillV2,
    title: message || '30日内无待还账单',
    buttonName: text,
    onButtonClick: () => {
      ShuheAPI.openUrl(url);
    },
  }),
  RECENT_DAY: ({ message }) => ({
    icon: noBillV2,
    title: message || '近期无待还账单',
  }),
};

export const DOWNLOAD_GUIDE = {
  logoUrl: hbLogo,
  title: '下载还呗App立即借款！',
  desc: '快来体验更多福利！',
  buttonName: `<img src=${addIcon} alt="" />去下载`,
  buttonClick: () => {
    bizTrack(REPAY_RESULT_POINT.POINT_3);
    window.location.href = `${location.origin}/apphq/fix/hb/tab/O`;
  },
};

export const ATTENTION_GUIDE = {
  logoUrl: hbLogo,
  title: '绑定微信账号送100积分！',
  desc: '限时，手慢无！',
  buttonName: `<img src=${addIcon} alt="" />去领取`,
  buttonClick: () => {
    bizTrack(REPAY_RESULT_POINT.POINT_4);
    ShuheAPI.openUrl(
      'huanbei://lc/wechatBind?relativeUrl=%2Floanweb%2fz3%2f515&channel=weBindNormal',
    );
  },
};

export const LOCAL_STORAGE_KEYS = {
  confirm: 'repayment-confirm-data',
  result: 'repayment-result-data',
  bindingId: 'repayment-binding-id',
  RESIGN_RESULT: 'repayment-resign-result',
};

export const REPAY_WAY = {
  debit: 'DEBIT',
  wechat: 'WECHAT',
  public: 'PUBLIC',
  alipay: 'ALIPAY',
};

export const REPAY_RESULT = {
  REPAY_FAILED: {
    name: '还款失败',
  },
  REPAY_SUCCESS: {
    name: '还款成功',
    icon: successIcon,
    headImg: repayedHeadImg,
  },
  REPAY_PAYING: {
    name: '还款处理中',
    icon: pendingIcon,
    headImg: repayingHeadImg,
  },
};

export const ACTIVE = {
  EXPOSURE: '曝光',
  CLICK: '点击',
};

export const getRepayBtnsPoint = ({ status, text }) =>
  bizTrack(
    `${reaultPageName}_${REPAY_RESULT[status || 'REPAY_PAYING'].name}_${text}`,
  );

export const getRepayBannerPoint = ({ status, title, event, url }) => {
  bizTrack(
    `${reaultPageName}_${
      REPAY_RESULT[status || 'REPAY_PAYING'].name
    }_${title}_${event}`,
  );
  if (url) {
    ShuheAPI.openUrl(url);
  }
};

export const VCODE_EMPITY_TIP = '请输入验证码';

export const PUBLIC_EVENT_MAP = {
  REFRESH_RECENT_PAGE_DATA: 'REFRESH_RECENT_PAGE_DATA',
};
