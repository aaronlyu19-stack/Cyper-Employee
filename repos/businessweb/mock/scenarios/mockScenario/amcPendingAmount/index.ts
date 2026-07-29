import { wait } from '../../helpers';
import { ScenarioConfig } from '../../types';
import orderDetailV2 from './json/orderDetailV2.json';
import repayCheckSubmit from './json/repayCheckSubmit.json';
import repayCheckSubmitConfirm from './json/repayCheckSubmit-confirm.json';

const config: ScenarioConfig = {
  config: {
    name: '借款详情页 有amc费用待还',
    description: '借款详情页 有amc费用待还,点击还款需要显示amc弹窗',
  },
  mocks: {
    // overdueInfo: async (_req, res) => {
    //   await wait(1000);
    //   res.status(200);
    //   res.send();
    // },
    orderDetailV2: async (_req, res) => {
      await wait(1000);
      res.status(200);
      res.send(orderDetailV2); // 进入借款详情也会调用的接口
    },
    repayCheckSubmit: async (_req, res) => {
      await wait(1000);
      if (_req.body.repaymentList[0].orderNo === 'CH202511101000031') {
        res.status(200);
        res.send(repayCheckSubmit); // 需要显示amc倒计时弹窗
        return;
      }
      res.status(200);
      res.send(repayCheckSubmitConfirm); // amc倒计时弹窗会自动调用接口，此时会更新入参，就可以自动跳转收银台页面
    },
    supportStorage: async (req, res) => {
      res.status(200);
      res.send({
        key: JSON.stringify(repayCheckSubmitConfirm), // 到收银台页面显示的内容
      });
    },
  },
};

export default config;
