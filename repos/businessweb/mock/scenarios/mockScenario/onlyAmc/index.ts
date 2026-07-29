import { wait } from '../../helpers';
import { ScenarioConfig } from '../../types';
import repayCheckSubmit from './json/repayCheckSubmit.json';

const config: ScenarioConfig = {
  config: {
    name: '收银台仅显示AMC金额场景',
    description:
      '收银台仅显示AMC金额场景，不能修改金额（暂时mock场景还没适配）',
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
      res.send(repayCheckSubmit);
    },
    supportStorage: async (req, res) => {
      res.status(200);
      res.send({
        key: JSON.stringify(repayCheckSubmit),
      });
    },
  },
};

export default config;
