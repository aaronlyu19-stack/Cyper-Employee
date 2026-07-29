import { wait } from '../../helpers';
import { ScenarioConfig } from '../../types';
import soldDetail from './json/soldDetail.json';
import soldPaypage from './json/soldPaypage.json';
import soldResultFailed from './json/soldResultFailed.json';
import soldResultProcessing from './json/soldResultProcessing.json';
import soldResultSuccess from './json/soldResultSuccess.json';
import soldSubmit from './json/soldSubmit.json';

// 轮询计数器（模拟轮询状态变化）
let soldResultPollCount = 0;

const config: ScenarioConfig = {
  config: {
    name: 'REQ-34389 还款至合作机构',
    description:
      '还款至合作机构全流程场景：合作机构详情 → 支付页 → 提交还款 → 结果轮询',
  },
  mocks: {
    // 缓存存取 GET /repay/support/storage
    // 结果页通过 getMemory(resultKey) 取数据
    // 返回 soldSubmit 数据（含 repayLogId + repayResultWaitingTimeInfo）
    supportStorage: async (_req, res) => {
      await wait(100);
      res.status(200);
      res.send({
        key: JSON.stringify(soldSubmit),
      });
    },

    // 合作机构详情 POST /repay/pending/sold/detail
    soldDetail: async (_req, res) => {
      await wait(500);
      res.status(200);
      res.send(soldDetail);
    },

    // 支付页银行卡选择 POST /repay/pending/sold/paypage
    // 动态计算银行卡可用状态，模拟服务端 defaultSelected 逻辑
    soldPaypage: async (req, res) => {
      await wait(300);
      const repayAmount = Number(req.body?.repayAmount) || 0;

      const cardLimits: Record<string, number> = {
        'eaa990cc-2f50-4313-adb0-d4378c056bca': 100000, // 招商 1000元
        'f2853f08-ccc0-4661-b70f-acf3bfc3d6ef': 500000, // 建设 5000元
        'e0aa4ddc-6a6e-43a9-8068-b1903e7cdea1': 150000, // 工商 1500元
      };

      const requestCardId = req.body?.cardId as string | undefined;

      // 第一步：计算每张卡的可用状态
      const cards = (soldPaypage as any).cardList.map((card: any) => {
        const limit = cardLimits[card.cardId] || Infinity;
        const exceed = repayAmount > 0 && repayAmount > limit;
        return {
          ...card,
          available: !exceed,
          defaultSelected: false,
        };
      });

      // 不可用卡排末尾
      cards.sort((a: any, b: any) => Number(b.available) - Number(a.available));

      // 第二步：设置 defaultSelected（模拟服务端逻辑）
      // 传入 cardId 且该卡可用 → 选中该卡
      // 传入 cardId 但该卡超限 → 自动选第一张可用卡
      // 未传 cardId → 选第一张可用卡（首次进入）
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
      res.send({
        ...soldPaypage,
        cardList: cards,
      });
    },

    // 还款提交 POST /repay/pending/sold/submit
    soldSubmit: async (_req, res) => {
      await wait(5000);
      soldResultPollCount = 0; // 重置轮询计数
      res.status(200);
      res.send(soldSubmit);
    },

    // 还款结果轮询 POST /repay/pending/sold/result
    // 模拟真实轮询：前3次返回 PROCESSING，之后返回 SUCCESS
    // 切换失败场景：将 soldResult 改为 soldResultFailed
    soldResult: async (_req, res) => {
      await wait(1000);
      soldResultPollCount++;

      if (soldResultPollCount <= 3) {
        // 处理中
        res.status(200);
        res.send(soldResultProcessing);
      } else {
        // 终态：从列表中随机抽取一个结果
        const soldResultList = [
          soldResultSuccess,
          soldResultFailed,
          soldResultProcessing,
        ];
        const randomResult =
          soldResultList[Math.floor(Math.random() * soldResultList.length)];
        res.status(200);
        res.send(randomResult);
      }
    },
  },
};

export default config;
