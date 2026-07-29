import { wait } from '../../helpers';
import { ScenarioConfig } from '../../types';
import repayCheckSubmitChangeMaxAmount from './json/change-money-max-repayCheckSubmit.json';
import changeMoneyRepayCheckSubmit from './json/change-money-repayCheckSubmit.json';
import repayCheckSubmit from './json/repayCheckSubmit.json';

const config: ScenarioConfig = {
  config: {
    name: '收银台显示AMC金额和主金额场景, 可修改金额场景',
    description:
      '可修改金额场景，修改金额为 178.52 或者184.59 , 其他金额不支持',
  },
  mocks: {
    // overdueInfo: async (_req, res) => {
    //   await wait(1000);
    //   res.status(200);
    //   res.send();
    // },
    // orderDetailV2: async (_req, res) => {
    //   await wait(1000);
    //   res.status(200);
    //   res.send();
    // },
    repayCheckSubmit: async (_req, res) => {
      await wait(1000);
      res.status(200);

      if (_req.body.repayAmount === 17852) {
        res.send(changeMoneyRepayCheckSubmit); // 修改金额为主金额后会调用接口，返回的数据
        return;
      }
      if (_req.body.repayAmount === 18459) {
        res.send(repayCheckSubmitChangeMaxAmount); // 修改金额为主金额和辅金额之和 ，返回的数据
        return;
      }
      res.send(repayCheckSubmit); // 默认返回的数据（兜底，会影响页面显示内容）
    },
    supportStorage: async (req, res) => {
      res.status(200);
      res.send({
        key: JSON.stringify(repayCheckSubmit), // 进入收银台页面从缓存中取数据，影响页面显示内容
      });
    },
  },
};

export default config;
