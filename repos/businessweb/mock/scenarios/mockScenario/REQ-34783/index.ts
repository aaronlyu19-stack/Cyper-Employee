import { wait } from '../../helpers';
import { ScenarioConfig } from '../../types';
import orderDetailV2 from './json/orderDetailV2.json';
import repayCheckSubmit from './json/repayCheckSubmit.json';
import surveyFetch from './json/surveyFetch.json';

const confirmStorageKey = 'REQ-34783-confirm-key';
const surveySubmitFailCountMap = new Map<string, number>();
const surveySkipFailCountMap = new Map<string, number>();

const submitParams = {
  repayToken: repayCheckSubmit.repayToken,
  repayAmount: repayCheckSubmit.actualRepayAmount,
  supportPayTypeList: ['debit'],
};

const getQueryValue = (value: unknown) => {
  if (Array.isArray(value)) {
    return value[0];
  }
  return typeof value === 'string' ? value : '';
};

const shouldMockRepayPreCheckFail = (req: any) => {
  return getQueryValue(req.query?.mockRepayPreCheckFail) === 'true';
};

const getRepayPreCheckFailStatus = (req: any) => {
  const failStatus = Number(getQueryValue(req.query?.mockRepayPreCheckStatus));
  return Number.isFinite(failStatus) && failStatus >= 400 && failStatus < 600
    ? failStatus
    : 500;
};

const getRepayPreCheckFailMessage = (req: any) => {
  return getQueryValue(req.query?.mockRepayPreCheckMsg) || '模拟预校验失败';
};

const getSurveySubmitFailKey = (req: any) => {
  const mockScenario = getQueryValue(req.query?.mockScenario);
  const failTimes = getQueryValue(req.query?.mockSurveySubmitFailTimes);
  const bizId = req.body?.bizId || 'default-biz';
  const surveyId =
    req.body?.surveyId ||
    surveyFetch?.data?.survey?.surveyId ||
    'default-survey';

  return [mockScenario, failTimes, bizId, surveyId].join(':');
};

const getSurveySubmitFailTimes = (req: any) => {
  const failTimes = getQueryValue(req.query?.mockSurveySubmitFailTimes);
  const alwaysFail = getQueryValue(req.query?.mockSurveySubmitFail);

  if (alwaysFail === 'true' || failTimes === 'always') {
    return Number.MAX_SAFE_INTEGER;
  }

  const parsedFailTimes = Number(failTimes);
  return Number.isFinite(parsedFailTimes) && parsedFailTimes > 0
    ? parsedFailTimes
    : 0;
};

const getSurveySubmitFailStatus = (req: any) => {
  const failStatus = Number(
    getQueryValue(req.query?.mockSurveySubmitFailStatus),
  );
  return Number.isFinite(failStatus) && failStatus >= 400 && failStatus < 600
    ? failStatus
    : 500;
};

const getSurveySubmitFailMessage = (req: any, failAttempt: number) => {
  return (
    getQueryValue(req.query?.mockSurveySubmitFailMsg) ||
    `模拟问卷提交失败（第${failAttempt}次）`
  );
};

const getSurveySkipFailKey = (req: any) => {
  const mockScenario = getQueryValue(req.query?.mockScenario);
  const failTimes = getQueryValue(req.query?.mockSurveySkipFailTimes);
  const bizId = req.body?.bizId || 'default-biz';
  const surveyId =
    req.body?.surveyId ||
    surveyFetch?.data?.survey?.surveyId ||
    'default-survey';

  return [mockScenario, failTimes, bizId, surveyId].join(':');
};

const getSurveySkipFailTimes = (req: any) => {
  const failTimes = getQueryValue(req.query?.mockSurveySkipFailTimes);
  const alwaysFail = getQueryValue(req.query?.mockSurveySkipFail);

  if (alwaysFail === 'true' || failTimes === 'always') {
    return Number.MAX_SAFE_INTEGER;
  }

  const parsedFailTimes = Number(failTimes);
  return Number.isFinite(parsedFailTimes) && parsedFailTimes > 0
    ? parsedFailTimes
    : 0;
};

const getSurveySkipFailStatus = (req: any) => {
  const failStatus = Number(getQueryValue(req.query?.mockSurveySkipFailStatus));
  return failStatus === 200 ||
    (Number.isFinite(failStatus) && failStatus >= 400 && failStatus < 600)
    ? failStatus
    : 500;
};

const getSurveySkipFailMessage = (req: any, failAttempt: number) => {
  return (
    getQueryValue(req.query?.mockSurveySkipFailMsg) ||
    `模拟问卷跳过失败（第${failAttempt}次）`
  );
};

const config: ScenarioConfig = {
  config: {
    name: 'REQ-34783 提前结清问卷流程',
    description:
      '借还详情页底部提前结清预校验通过场景，用于进入问卷策略后的主还款流程验证',
  },
  mocks: {
    orderDetailV2: async (_req, res) => {
      await wait(300);
      res.status(200);
      res.send(orderDetailV2);
    },
    repayPreCheck: async (req, res) => {
      await wait(300);

      if (shouldMockRepayPreCheckFail(req)) {
        res.status(getRepayPreCheckFailStatus(req));
        res.send({
          code:
            getQueryValue(req.query?.mockRepayPreCheckCode) ||
            'REQ_34783_REPAY_PRE_CHECK_FAIL',
          message: getRepayPreCheckFailMessage(req),
          data: null,
        });
        return;
      }

      res.status(200);
      res.send({
        success: true,
        code: '0000',
        message: '成功',
        data: null,
      });
    },
    repayCheckSubmit: async (_req, res) => {
      await wait(300);
      res.status(200);
      res.send(repayCheckSubmit);
    },
    earlySettlementSurveyFetch: async (req, res) => {
      await wait(300);
      surveySubmitFailCountMap.delete(getSurveySubmitFailKey(req));
      surveySkipFailCountMap.delete(getSurveySkipFailKey(req));
      res.status(200);
      res.send(surveyFetch);
    },
    earlySettlementSurveySubmit: async (req, res) => {
      await wait(300);
      const failTimes = getSurveySubmitFailTimes(req);
      const failKey = getSurveySubmitFailKey(req);
      const currentFailCount = surveySubmitFailCountMap.get(failKey) || 0;

      if (currentFailCount < failTimes) {
        const nextFailCount = currentFailCount + 1;
        surveySubmitFailCountMap.set(failKey, nextFailCount);
        res.status(getSurveySubmitFailStatus(req));
        res.send({
          code:
            getQueryValue(req.query?.mockSurveySubmitFailCode) ||
            'REQ_34783_SURVEY_SUBMIT_FAIL',
          message: getSurveySubmitFailMessage(req, nextFailCount),
          data: {
            failAttempt: nextFailCount,
            failTimes:
              failTimes === Number.MAX_SAFE_INTEGER ? 'always' : failTimes,
          },
        });
        return;
      }

      res.status(200);
      res.send({
        success: true,
        code: '0000',
        message: '成功',
        data: { submitted: true, needRetrial: true },
      });
    },
    earlySettlementSurveySkip: async (req, res) => {
      await wait(300);
      const failTimes = getSurveySkipFailTimes(req);
      const failKey = getSurveySkipFailKey(req);
      const currentFailCount = surveySkipFailCountMap.get(failKey) || 0;

      if (currentFailCount < failTimes) {
        const nextFailCount = currentFailCount + 1;
        surveySkipFailCountMap.set(failKey, nextFailCount);
        res.status(getSurveySkipFailStatus(req));
        res.send({
          success: false,
          code:
            getQueryValue(req.query?.mockSurveySkipFailCode) ||
            'REQ_34783_SURVEY_SKIP_FAIL',
          message: getSurveySkipFailMessage(req, nextFailCount),
          data: {
            skipped: false,
            failAttempt: nextFailCount,
            failTimes:
              failTimes === Number.MAX_SAFE_INTEGER ? 'always' : failTimes,
          },
        });
        return;
      }

      res.status(200);
      res.send({
        success: true,
        code: '0000',
        message: '成功',
        data: { skipped: true },
      });
    },
    supportStorageSet: async (_req, res) => {
      await wait(300);
      res.status(200);
      res.send({ key: confirmStorageKey });
    },
    supportStorage: async (_req, res) => {
      await wait(300);
      res.status(200);
      res.send({
        key: JSON.stringify(repayCheckSubmit),
        submitParams: JSON.stringify(submitParams),
      });
    },
    repaySubmit: async (_req, res) => {
      await wait(300);
      res.status(200);
      res.send({
        code: '000000',
        message: 'success',
        data: {
          status: 'SUCCESS',
          earlySettle: true,
          repayToken: repayCheckSubmit.repayToken,
          repayApplyNo: 'REQ-34783-repay-apply-no',
          repayAmount: repayCheckSubmit.actualRepayAmount,
        },
      });
    },
  },
};

export default config;
