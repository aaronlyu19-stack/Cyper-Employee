import { device } from '@shuhejs/device';

/**
 * 此文件不能轻易修改，更不能轻易将两份配置合并
 * 路由未匹配到此处配置，会被转发的 Taroweb 进行匹配
 * 如，huanbei://lc/repayDetail
 * 微信环境：此处未配置，则应通过 Taroweb 路由到还款详情
 * 公众号环境：应唤起 App 再跳转
 * App环境：不应走此路由
 */

// 小程序webview中路由表配置
const weappConfig = [
  [`${location.origin}/apphq/hb/x1/tab/O`, 'weapp://pages/home-page/index'], // ”立即激活“按钮链接对应页面内会跳到huanbei://tab/O，对应小程序首页
  [
    'https://c.lattebank.com/apphq/hb/x1/tab/O',
    'weapp://pages/home-page/index',
  ], // TODO 服务端sit和生产环境下发的立即激活按钮都是这个地址
  ['huanbei://lc/myBankCard', '/apphq/huanqi/eloan/lc/myBankCard'],
  ['huanbei://mPaaS/bindCardMPaaS', '/creditweb/bind-card'], // 绑卡页
];

// 其它H5环境路由表配置
const h5Config = [
  ['huanbei://lc/onlineConsult', '/apphq/huanqi/eloan/lc/onlineConsult'], // 在线客服
  ['huanbei://lc/myBankCard', '/apphq/huanqi/eloan/lc/myBankCard'],
  ['huanbei://lc/loanTradeRecords', '/apphq/huanqi/eloan/lc/loanTradeRecords'], // 借还记录页
  ['huanbei://lc/repayDetail', '/apphq/huanqi/eloan/lc/repayDetail'], // 借还记录详情
  ['huanbei://mPaaS/bindCardMPaaS', '/creditweb/bind-card'], // 绑卡页
];

// 路由表配置
export default device.weWebview || device.taroIframe ? weappConfig : h5Config;
