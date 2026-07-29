/**
 * REQ-34684 动码签约流程场景
 *
 * 测试 URL:
 * http://localhost:8001/repayment-cooperationRepay?mockScenario=scenario-REQ-34684&stageOrderNo=TEST001&maxRepayAmount=200000
 *
 * 流程：确认还款 → 发码 → 弹窗输入验证码 → 验码 → 提交还款
 * 验码规则：输入 "1234" 成功，其他失败
 */
import { wait } from '../../helpers';
import { ScenarioConfig } from '../../types';
import soldPaypageBase from '../REQ-34389/json/soldPaypage.json';
import sendVcodeNeedVerify from './json/sendVcodeNeedVerify.json';
import sendVcodeNoVerify from './json/sendVcodeNoVerify.json';
import soldResultProcessing from './json/soldResultProcessing.json';
import soldResultSuccess from './json/soldResultSuccess.json';
import soldSubmit from './json/soldSubmit.json';

let soldResultPollCount = 0;

const config: ScenarioConfig = {
  config: {
    name: 'REQ-34684 动码签约流程',
    description:
      '还款至合作机构-动码签约全流程：发码 → 验码弹窗 → 验码 → 提交还款 → 结果轮询',
  },
  mocks: {
    supportStorage: async (_req, res) => {
      await wait(100);
      res.status(200);
      res.send({ key: JSON.stringify(soldSubmit) });
    },

    soldPaypage: async (req, res) => {
      await wait(300);
      const repayAmount = Number(req.body?.repayAmount) || 0;

      const cardLimits: Record<string, number> = {
        'eaa990cc-2f50-4313-adb0-d4378c056bca': 100000,
        'f2853f08-ccc0-4661-b70f-acf3bfc3d6ef': 500000,
        'e0aa4ddc-6a6e-43a9-8068-b1903e7cdea1': 150000,
      };

      const requestCardId = req.body?.cardId as string | undefined;

      const cards = (soldPaypageBase as any).cardList.map((card: any) => {
        const limit = cardLimits[card.cardId] || Infinity;
        const exceed = repayAmount > 0 && repayAmount > limit;
        return { ...card, available: !exceed, defaultSelected: false };
      });

      cards.sort((a: any, b: any) => Number(b.available) - Number(a.available));

      if (requestCardId) {
        const targetCard = cards.find((c: any) => c.cardId === requestCardId);
        if (targetCard && targetCard.available) {
          targetCard.defaultSelected = true;
        } else {
          const firstAvailable = cards.find((c: any) => c.available);
          if (firstAvailable) firstAvailable.defaultSelected = true;
        }
      } else {
        const firstAvailable = cards.find((c: any) => c.available);
        if (firstAvailable) firstAvailable.defaultSelected = true;
      }

      res.status(200);
      res.send({ ...soldPaypageBase, cardList: cards });
    },

    // 发码：通过页面 URL 参数 vcodeMode 控制行为
    // vcodeMode=noVerify → 无需验码
    // vcodeMode=error → 业务错误（code=-1）
    // vcodeMode=500 → 服务端异常（HTTP 500）
    // 默认 → 需要验码
    sendVcode: async (req, res) => {
      const referer = req.headers?.referer || '';
      const vcodeMode = new URL(referer, 'http://localhost').searchParams.get(
        'vcodeMode',
      );

      if (vcodeMode === '500') {
        await wait(300);
        res.status(500);
        res.send({ message: 'Internal Server Error' });
        return;
      }

      if (vcodeMode === 'error') {
        await wait(500);
        res.status(200);
        res.send({ code: -1, message: '系统繁忙，请稍后重试' });
        return;
      }

      await wait(500);
      res.status(200);
      res.send(
        vcodeMode === 'noVerify' ? sendVcodeNoVerify : sendVcodeNeedVerify,
      );
    },

    // 验码：输入 "1234" 成功，其他抛错
    verifyVcode: async (req, res) => {
      await wait(800);
      const vcode = req.body?.vcode;
      if (vcode === '1234') {
        res.status(200);
        res.send();
      } else {
        res.status(200);
        res.send({ code: -1, message: '验证码错误，请重新输入' });
      }
    },

    soldSubmit: async (_req, res) => {
      await wait(3000);
      soldResultPollCount = 0;
      res.status(200);
      res.send(soldSubmit);
    },

    soldResult: async (_req, res) => {
      await wait(1000);
      soldResultPollCount++;
      res.status(200);
      res.send(
        soldResultPollCount <= 2 ? soldResultProcessing : soldResultSuccess,
      );
    },
  },
};

export default config;
