import { useMemoizedFn } from '@shuhecomp/hooks';
import { Loading, Toast } from '@shuhecomp/polyfill-js';
import { useRef, useState } from 'react';

import type {
  IEarlySettlementSurvey,
  IEarlySettlementSurveyPageTurnParams,
} from '@/components/EarlySettlementSurvey/types';
import {
  fetchEarlySettlementSurvey,
  repaymentPendingCheckSubmit,
  repaymentPendingPreCheck,
  skipEarlySettlementSurvey,
} from '@/pages/tradeRecord/services';
import type { IFetchEarlySettlementSurveyRes } from '@/pages/tradeRecord/services/type/earlySettlementSurveyTypes';
import { EarlySettlementSurveyScene } from '@/pages/tradeRecord/services/type/earlySettlementSurveyTypes';
import type {
  IRepayCheckSubmitParams,
  IRepayCheckSubmitResponse,
} from '@/pages/tradeRecord/services/type/repayCheckSubmitTypes';

import { useSettlementSurveyTrack } from '../track/settlementSurvey';
import { useEarlySettlementSurveySubmit } from './useEarlySettlementSurveySubmit';

interface IOpenEarlySettlementSurveyParams {
  /** 还款流程 ID */
  flowId: string;
  /** 还款试算参数 */
  repayParams: IRepayCheckSubmitParams;
  /** 继续原还款流程 */
  onContinueRepay: (resultData: IRepayCheckSubmitResponse) => void;
}

interface IContinueWithRepayCheckSubmitParams {
  /** 还款试算参数 */
  repayParams: IRepayCheckSubmitParams;
  /** 还款流程 ID */
  flowId?: string;
  /** 试算成功后的附加动作 */
  onSuccess?: () => void;
}

interface UseEarlySettlementSurveyParams {
  /** 订单号 */
  orderNo: string;
  /** 页面埋点方法 */
  track: (params: Record<string, unknown>) => void;
}

const isValidSurvey = (survey?: IEarlySettlementSurvey) => {
  if (!survey?.surveyId || !survey.questions?.length) {
    return false;
  }

  return survey.questions.every((question) => {
    return (
      question.questionId &&
      question.title &&
      question.options?.length >= 2 &&
      question.options.every((option) => option.optionId && option.label)
    );
  });
};

const sortBySortOrder = <T extends { sortOrder?: number }>(
  left: T,
  right: T,
) => {
  return (left.sortOrder || 0) - (right.sortOrder || 0);
};

const normalizeSurvey = (survey?: IEarlySettlementSurvey) => {
  if (!survey) {
    return survey;
  }

  return {
    ...survey,
    questions: [...(survey.questions || [])]
      .sort(sortBySortOrder)
      .map((question) => ({
        ...question,
        options: [...(question.options || [])].sort(sortBySortOrder),
      })),
  };
};

const getOrderNoFromRepayParams = (params?: IRepayCheckSubmitParams) => {
  const repaymentList = params?.repaymentList;

  if (!Array.isArray(repaymentList)) {
    return '';
  }

  const matchedRepayment = repaymentList.find((item) => {
    return Boolean((item as { orderNo?: string })?.orderNo);
  }) as { orderNo?: string } | undefined;

  return matchedRepayment?.orderNo || '';
};

const getSurveyResponseData = (
  res: unknown,
): IFetchEarlySettlementSurveyRes => {
  return (
    (res as { data?: IFetchEarlySettlementSurveyRes })?.data ||
    (res as IFetchEarlySettlementSurveyRes)
  );
};

const getRepayCheckSubmitData = (res: unknown): IRepayCheckSubmitResponse => {
  return (
    (res as { data?: IRepayCheckSubmitResponse })?.data ||
    (res as IRepayCheckSubmitResponse)
  );
};

const SKIP_SURVEY_MAX_ATTEMPTS = 3;

const getRequestErrorMessage = (error: unknown) => {
  const errorData = error as { message?: string; msg?: string };

  if (error instanceof Error && error.message) {
    return error.message;
  }

  return errorData?.message || errorData?.msg || '系统忙不过来了';
};

const assertSurveySkipSuccess = (res: unknown) => {
  const response = res as {
    code?: string;
    message?: string;
    msg?: string;
    data?: {
      skipped?: boolean;
    };
  };
  const data = response?.data || (res as { skipped?: boolean });

  if (response?.code && response.code !== '0000') {
    throw response;
  }

  if (data?.skipped === false) {
    throw response;
  }
};

export const useEarlySettlementSurvey = ({
  orderNo,
  track,
}: UseEarlySettlementSurveyParams) => {
  const continueRepayRef = useRef<
    ((resultData: IRepayCheckSubmitResponse) => void) | null
  >(null);
  const openingLockRef = useRef(false);
  const releaseOpeningLock = () => {
    openingLockRef.current = false;
  };
  const skipLockRef = useRef(false);
  const [currentFlowId, setCurrentFlowId] = useState('');
  const [repayParams, setRepayParams] = useState<IRepayCheckSubmitParams>();
  const [surveyVisible, setSurveyVisible] = useState(false);
  const [surveyRenderData, setSurveyRenderData] =
    useState<IEarlySettlementSurvey | null>(null);

  const {
    trackSurveyShow,
    trackSurveySkip,
    trackSurveyCancel,
    trackSurveyNext,
    trackSurveySubmit,
    trackSurveySystemSkip,
    trackSurveySubmitFail,
    trackSurveyRetrialFail,
    trackSurveySkipFail,
  } = useSettlementSurveyTrack({
    track,
    baseParams: {
      flowId: currentFlowId,
    },
  });

  const closeSurvey = useMemoizedFn(() => {
    setSurveyVisible(false);
  });

  const continueCurrentRepay = useMemoizedFn(
    (resultData: IRepayCheckSubmitResponse) => {
      continueRepayRef.current?.(resultData);
    },
  );

  const continueWithRepayCheckSubmit = useMemoizedFn(
    async ({
      repayParams: nextRepayParams,
      flowId: nextFlowId,
      onSuccess,
    }: IContinueWithRepayCheckSubmitParams) => {
      try {
        const res = await repaymentPendingCheckSubmit(nextRepayParams);
        onSuccess?.();
        continueCurrentRepay(getRepayCheckSubmitData(res));
        return true;
      } catch (error) {
        console.warn('repaymentPendingCheckSubmit error:', error);
        trackSurveyRetrialFail(error, nextFlowId);
        Toast.info('系统忙不过来了，请重试');
        return false;
      }
    },
  );

  const continueAfterSurveyTerminal = useMemoizedFn(async () => {
    if (!repayParams) {
      return;
    }

    await continueWithRepayCheckSubmit({
      repayParams,
      onSuccess: closeSurvey,
    });
  });

  const { submitting, handleSubmit } = useEarlySettlementSurveySubmit({
    flowId: currentFlowId,
    surveyId: surveyRenderData?.surveyId,
    onSubmitTrack: trackSurveySubmit,
    onSubmitFailTrack: trackSurveySubmitFail,
    onContinueAfterSubmit: continueAfterSurveyTerminal,
  });

  const preCheckRepay = useMemoizedFn(
    async (nextRepayParams: IRepayCheckSubmitParams) => {
      Loading.show();

      try {
        await repaymentPendingPreCheck(nextRepayParams);
        return true;
      } catch (error) {
        console.warn('repaymentPendingPreCheck error:', error);
        Toast.info(getRequestErrorMessage(error));
        return false;
      } finally {
        Loading.hide();
      }
    },
  );

  const fetchAndOpenSurvey = useMemoizedFn(
    async ({
      flowId,
      repayParams: nextRepayParams,
      onContinueRepay,
    }: IOpenEarlySettlementSurveyParams) => {
      continueRepayRef.current = onContinueRepay;
      setCurrentFlowId(flowId);
      setRepayParams(nextRepayParams);
      setSurveyRenderData(null);
      Loading.show();

      try {
        const surveyOrderNo =
          orderNo || getOrderNoFromRepayParams(nextRepayParams);
        const res = await fetchEarlySettlementSurvey({
          scene: EarlySettlementSurveyScene.SETTLEMENT,
          bizId: flowId,
          bizParams: {
            orderNo: surveyOrderNo,
          },
        });
        const surveyData = getSurveyResponseData(res);
        const nextSurvey = normalizeSurvey(surveyData.survey);

        if (surveyData.showSurvey && isValidSurvey(nextSurvey)) {
          setSurveyRenderData(nextSurvey || null);
          setSurveyVisible(true);
          trackSurveyShow({
            flowId,
            surveyId: nextSurvey?.surveyId,
            questionCount: nextSurvey?.questions?.length || 0,
            isshow: true,
          });
          return;
        }

        trackSurveySystemSkip({
          flowId,
          skipReason: surveyData.showSurvey
            ? surveyData.skipReason || 'invalid_survey'
            : surveyData.skipReason || 'strategy_not_show',
        });
        await continueWithRepayCheckSubmit({
          repayParams: nextRepayParams,
          flowId,
        });
      } catch (error) {
        console.warn('fetchEarlySettlementSurvey error:', error);
        trackSurveySystemSkip({
          flowId,
          skipReason: 'fetch_error',
        });
        await continueWithRepayCheckSubmit({
          repayParams: nextRepayParams,
          flowId,
        });
      } finally {
        Loading.hide();
      }
    },
  );

  const openEarlySettlementSurvey = useMemoizedFn(
    async (params: IOpenEarlySettlementSurveyParams) => {
      if (openingLockRef.current) {
        return;
      }

      openingLockRef.current = true;

      try {
        const preCheckPassed = await preCheckRepay(params.repayParams);

        if (!preCheckPassed) {
          return;
        }

        await fetchAndOpenSurvey(params);
      } finally {
        releaseOpeningLock();
      }
    },
  );

  const handleCancel = useMemoizedFn(() => {
    trackSurveyCancel();
    closeSurvey();
  });

  const recordSkipSurvey = useMemoizedFn(async () => {
    if (!currentFlowId || !surveyRenderData?.surveyId) {
      return;
    }

    const skipParams = {
      scene: EarlySettlementSurveyScene.SETTLEMENT,
      bizId: currentFlowId,
      surveyId: surveyRenderData.surveyId,
    };
    let lastError: unknown;

    // 跳过记录是弱依赖：用户点击本次加后台静默重试两次，失败也继续主流程。
    for (let attempt = 1; attempt <= SKIP_SURVEY_MAX_ATTEMPTS; attempt += 1) {
      try {
        // 跳过记录必须串行重试，避免并发写入多条跳过记录。
        // eslint-disable-next-line no-await-in-loop
        const res = await skipEarlySettlementSurvey(skipParams);
        assertSurveySkipSuccess(res);
        return;
      } catch (error) {
        lastError = error;
        console.warn(
          `skipEarlySettlementSurvey error(${attempt}/${SKIP_SURVEY_MAX_ATTEMPTS}):`,
          error,
        );
      }
    }

    if (lastError) {
      trackSurveySkipFail({
        surveyId: surveyRenderData.surveyId,
        error: lastError,
      });
    }
  });

  const finishSkip = useMemoizedFn(() => {
    Loading.hide();
    skipLockRef.current = false;
  });

  const handleSkip = useMemoizedFn(async (currentQuestionId?: string) => {
    if (skipLockRef.current) {
      return;
    }

    skipLockRef.current = true;
    Loading.show();

    try {
      trackSurveySkip({
        surveyId: surveyRenderData?.surveyId,
        currentQuestionId,
      });
      await recordSkipSurvey();

      if (!repayParams) {
        return;
      }

      await continueAfterSurveyTerminal();
    } finally {
      finishSkip();
    }
  });

  const handleNext = useMemoizedFn(
    (params: IEarlySettlementSurveyPageTurnParams) => {
      trackSurveyNext(params);
    },
  );

  return {
    surveyVisible,
    surveyRenderData,
    openEarlySettlementSurvey,
    handleCancel,
    handleSkip,
    handleNext,
    handleSubmit,
    submitting,
  };
};
