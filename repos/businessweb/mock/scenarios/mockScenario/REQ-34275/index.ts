import { wait } from '../../helpers';
import { ScenarioConfig } from '../../types';
import repayCancelFailed from './json/repayCancel/failed.json';
import repayCancelSuccess from './json/repayCancel/success.json';
import repayCheckSubmitNeedVerify from './json/repayCheckSubmit/needVerify.json';
import repayCheckSubmitNoVerify from './json/repayCheckSubmit/noVerify.json';
import repaySubmitNeedVerify from './json/repaySubmit/needVerify.json';
import repaySubmitNoVerfiy from './json/repaySubmit/noVerfy.json';
import repayVerifyFailed from './json/repayVerify/failed.json';
import repayVerifySuccess from './json/repayVerify/success.json';

/**
 * REQ-34275: 百融（轻资产）还款收银台页面及流程优化
 *
 * 模拟场景：
 * 1. 需要验证码增验流程（needVerify=true）
 * 2. 无需验证码流程（needVerify=false）
 * 3. 验证码验证成功
 * 4. 验证码验证失败
 * 5. 还款失效接口
 */
const config: ScenarioConfig = {
  config: {
    name: 'REQ-34275 百融还款收银台优化',
    description:
      '百融钱小乐订单验证码流程优化：\n' +
      '1. 点击还款后先提交，根据资方返回决定是否弹出验证码\n' +
      '2. 支持验证码超时、用户取消场景\n' +
      '3. 模拟需要增验和无需增验两种场景',
  },
  mocks: {
    /**
     * 还款校验接口
     * 返回百融订单信息
     */
    repayCheckSubmit: async (req, res) => {
      await wait(1000);
      res.status(200);

      // 根据请求参数决定返回哪种场景
      // 默认返回需要增验的场景
      const { scenarioType } = req.query || {};

      if (scenarioType === 'noVerify') {
        // 场景：无需增验
        res.send(repayCheckSubmitNoVerify);
      } else {
        // 场景：需要增验（默认）
        res.send(repayCheckSubmitNeedVerify);
      }
    },

    /**
     * 还款提交接口
     * 关键：返回 needVerify 字段
     */
    repaySubmit: async (req, res) => {
      await wait(1500); // 模拟网络延迟

      res.status(200);

      const { scenarioType } = req.query || {};
      const { debitCardId: cardId } = req.body || {};

      // 根据卡ID判断是否需要增验
      // 其他卡不需要增验
      const needVerifyCardIds = [
        '9f411d16-bcee-47ee-b479-0a9388806146', // 对应mock数据中的cardId
      ];

      const needVerify = needVerifyCardIds.includes(cardId);

      if (needVerify || scenarioType === 'needVerify') {
        // 场景1：需要验证码
        res.send(repaySubmitNeedVerify);
      } else {
        // 场景2：无需验证码，直接成功
        res.send(repaySubmitNoVerfiy);
      }
    },

    /**
     * 验证码验证接口
     */
    repayVerify: async (req, res) => {
      await wait(1000);

      const { vCode } = req.body || {};

      res.status(200);

      // 验证码 123456 为正确验证码
      // 其他验证码均为错误
      if (vCode === '123456') {
        // 验证成功
        res.send(repayVerifySuccess);
      } else {
        // 验证失败
        res.send(repayVerifyFailed);
      }
    },

    /**
     * 还款失效接口（新增接口）
     * 用于超时或用户取消时通知后端
     */
    closeRepayOrder: async (req, res) => {
      await wait(500);

      const { orderNo } = req.body || {};

      console.log('📌 [Mock] 还款失效接口被调用:', {
        orderNo,
        timestamp: new Date().toISOString(),
      });

      res.status(200);
      res.send(repayCancelSuccess || repayCancelFailed);
    },

    /**
     * 缓存接口
     * 返回还款校验数据（影响页面初始显示）
     */
    supportStorage: async (req, res) => {
      await wait(300);

      res.status(200);
      res.send({
        key: JSON.stringify(repayCheckSubmitNeedVerify), // 默认缓存需要增验的场景
      });
    },
  },
};

export default config;
