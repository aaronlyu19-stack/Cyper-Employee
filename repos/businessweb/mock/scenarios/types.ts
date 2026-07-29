export type MockResponse = (req: any, res: any) => void | Promise<void>;

export interface ScenarioConfig {
  // 场景配置信息
  config: {
    // 场景名称
    name: string;
    // 场景描述
    description: string;
  };
  // 各个接口的 mock 数据配置
  mocks: {
    overdueInfo?: MockResponse; // POST /apimock/hbloandeal/repay/order/overdue/info
    orderDetailV2?: MockResponse; // /apimock/hbloandeal/repay/order/detail/*/v2
    repayPreCheck?: MockResponse; // POST /apimock/hbloandeal/repay/pending/repayPreCheck
    repayCheckSubmit?: MockResponse; // POST /apimock/hbloandeal/repay/pending/repayCheckSubmit
    supportStorage?: MockResponse; // GET /apimock/hbloandeal/repay/support/storage
    supportStorageSet?: MockResponse; // POST /apimock/hbloandeal/repay/support/storage
    transferRepayInit?: MockResponse; // POST /apimock/hbloandeal/repay/transfer/init
    transferRepaySubmit?: MockResponse; // POST /apimock/hbloandeal/repay/transfer/submit
    cardList?: MockResponse; // GET /apimock/hbloandeal/card/debitCardList
    sendVcode?: MockResponse; // POST /apimock/hbloandeal/card/vcode/send
    verifyVcode?: MockResponse; // POST /apimock/hbloandeal/card/vcode/verify
    repayState?: MockResponse; // POST /apimock/hbloandeal/repay/state
    soldDetail?: MockResponse; // POST /apimock/hbloandeal/repay/pending/sold/detail
    soldPaypage?: MockResponse; // POST /apimock/hbloandeal/repay/pending/sold/paypage
    soldSubmit?: MockResponse; // POST /apimock/hbloandeal/repay/pending/sold/submit
    soldResult?: MockResponse; // POST /apimock/hbloandeal/repay/pending/sold/result
    repaySubmit?: MockResponse; // POST /apimock/hbloandeal/repay/pending/repaySubmit
    repayVerify?: MockResponse; // POST /apimock/hbloandeal/repay/pending/repayPostVcodeVerify
    closeRepayOrder?: MockResponse; // POST /apimock/hbloandeal/repay/pending/repayCancel
    membershipEntryInfo?: MockResponse; // GET /apimock/vipship/tying/popup/entry
    v3my?: MockResponse; // apimock/hbloandeal/repay/v3/my
    repayAuditSubmit?: MockResponse; // POST /apimock/hbloandeal/repay/repayAudit/submit
    earlySettlementSurveyFetch?: MockResponse; // POST /apimock/hbloandeal/survey/fetch
    earlySettlementSurveySubmit?: MockResponse; // POST /apimock/hbloandeal/survey/submit
    earlySettlementSurveySkip?: MockResponse; // POST /apimock/hbloandeal/survey/skip
    /** GET /vipship/tying/popup/show */
    membershipPopupShow?: MockResponse;
  };
}

/**
 * apiKey → 路由路径映射表
 * 一处定义，路由注册和场景配置共用
 * 新增接口只需在此加一行 + 在场景文件夹加 handler
 */
export const ROUTE_MAP: Record<keyof ScenarioConfig['mocks'], string> = {
  overdueInfo: 'POST /apimock/hbloandeal/repay/order/overdue/info',
  orderDetailV2: '/apimock/hbloandeal/repay/order/detail/*/v2',
  repayPreCheck: 'POST /apimock/hbloandeal/repay/pending/repayPreCheck',
  repayCheckSubmit: 'POST /apimock/hbloandeal/repay/pending/repayCheckSubmit',
  supportStorage: 'GET /apimock/hbloandeal/repay/support/storage',
  supportStorageSet: 'POST /apimock/hbloandeal/repay/support/storage',
  transferRepayInit: 'POST /apimock/hbloandeal/repay/transfer/init',
  transferRepaySubmit: 'POST /apimock/hbloandeal/repay/transfer/submit',
  cardList: 'GET /apimock/hbloandeal/card/debitCardList',
  sendVcode: 'POST /apimock/hbloandeal/card/vcode/send',
  verifyVcode: 'POST /apimock/hbloandeal/card/vcode/verify',
  repayState: 'POST /apimock/hbloandeal/repay/state',
  soldDetail: 'POST /apimock/hbloandeal/repay/pending/sold/detail',
  soldPaypage: 'POST /apimock/hbloandeal/repay/pending/sold/paypage',
  soldSubmit: 'POST /apimock/hbloandeal/repay/pending/sold/submit',
  soldResult: 'GET /apimock/hbloandeal/repay/pending/sold/result',
  repaySubmit: 'POST /apimock/hbloandeal/repay/pending/repaySubmit',
  repayVerify: 'POST /apimock/hbloandeal/repay/pending/repayPostVcodeVerify',
  closeRepayOrder: 'POST /apimock/hbloandeal/repay/pending/repayCancel',
  membershipEntryInfo: 'GET /apimock/vipship/tying/popup/entry',
  v3my: '/apimock/hbloandeal/repay/v3/my',
  repayAuditSubmit: 'POST /apimock/hbloandeal/repay/repayAudit/submit',
  earlySettlementSurveyFetch: 'POST /apimock/hbloandeal/survey/fetch',
  earlySettlementSurveySubmit: 'POST /apimock/hbloandeal/survey/submit',
  earlySettlementSurveySkip: 'POST /apimock/hbloandeal/survey/skip',
  membershipPopupShow: 'GET /apimock/vipship/tying/popup/show',
};
