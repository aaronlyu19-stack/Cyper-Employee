import { wait } from '../../helpers';
import { ScenarioConfig } from '../../types';
import membershipEntryInfo from './json/membershipEntryInfo.json';
import membershipPopupShow from './json/membershipPopupShow.json';
import supportStorage from './json/supportStorage.json';

const config: ScenarioConfig = {
  config: {
    name: '还款结果页会员营销和保险搭售场景',
    description:
      '还款结果页显示会员营销banner和弹窗、保险搭售弹窗，用于测试Member组件和InsuranceAddOn组件，支持支付宝直连',
  },
  mocks: {
    // 还款结果页缓存数据，包含 showVipTying: true 和 showInsuranceTying: true
    supportStorage: async (_req, res) => {
      await wait(500);
      res.status(200);
      res.send(supportStorage);
    },
    // 还完结果页的会员栏位信息 repayShowContentVo 和 搭售保险的弹窗 bottomWindowContent（进入页面会自动显示的）
    membershipEntryInfo: async (_req, res) => {
      await wait(300);
      res.status(200);
      res.send(membershipEntryInfo);
    },
    // 如果会员栏位信息点击按钮触发的是 openMemberPopup 链接，则有 依赖中的Member 显示 弹窗信息
    membershipPopupShow: async (_req, res) => {
      await wait(300);
      res.status(200);
      res.send(membershipPopupShow);
    },
  },
};

export default config;
