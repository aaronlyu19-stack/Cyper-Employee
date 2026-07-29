import { wait } from '../../helpers';
import { ScenarioConfig } from '../../types';
import orderDetail from './json/order/detail.json';
import repayAuditSubmit from './json/repayAudit/submit.json';
import needAuditPopup from './json/repayCheckSubmit/needAuditPopup.json';
import repayCheckSubmitNormal from './json/repayCheckSubmit/normal.json';
import repayCheckSubmitNormalPopup from './json/repayCheckSubmit/repayCheckCouponPopup.json';
import repayCheckSubmitCouponUsedPopup from './json/repayCheckSubmit/repayCheckCouponUsedPopUp.json';
import v3MyData from './json/v3/my.json';

const config: ScenarioConfig = {
  config: {
    name: '还款提前结清流程',
    description: '待还页&借款详情页提前结清场景',
  },
  mocks: {
    // 待还页数据
    v3my: async (_req, res) => {
      await wait(500);
      res.status(200);
      res.send(v3MyData);
    },

    // 提交还款数据
    repayCheckSubmit: async (_req, res) => {
      await wait(1000);
      res.status(200);
      const resultList = [
        repayCheckSubmitCouponUsedPopup, // 提前结清优惠券挽留弹窗
        needAuditPopup, // 提前结清需要审核弹窗
        repayCheckSubmitNormalPopup, // 提前结清普通挽留弹窗
      ];
      const randomIndex = Math.floor(Math.random() * resultList.length);
      res.send(resultList[randomIndex]);
    },

    // 借款详情页展示提前结清按钮
    orderDetailV2: async (req, res) => {
      res.status(200);
      res.send(orderDetail);
    },

    // 提前结清审核提交
    repayAuditSubmit: async (req, res) => {
      await wait(500);
      res.status(200);
      res.send(repayAuditSubmit);
    },

    // 还款支付页数据
    supportStorage: async (req, res) => {
      res.status(200);
      res.send({
        key: JSON.stringify(repayCheckSubmitNormal),
      });
    },
  },
};

export default config;
