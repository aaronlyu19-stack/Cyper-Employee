import { useMemoizedFn } from '@shuhecomp/hooks';
import { Loading } from '@shuhecomp/polyfill-js';
import { useRef, useState } from 'react';

import type { IEarlySettlementSurveyAnswer } from '@/components/EarlySettlementSurvey/types';
import { submitEarlySettlementSurvey } from '@/pages/tradeRecord/services';
import { EarlySettlementSurveyScene } from '@/pages/tradeRecord/services/type/earlySettlementSurveyTypes';

const assertSurveySubmitSuccess = (res: unknown) => {
  const response = res as {
    code?: string;
    message?: string;
    msg?: string;
    data?: {
      submitted?: boolean;
    };
  };
  const data = response?.data || (res as { submitted?: boolean });

  if (response?.code && response.code !== '0000') {
    throw response;
  }

  if (data?.submitted === false) {
    throw response;
  }
};

interface UseEarlySettlementSurveySubmitParams {
  /** 还款流程 ID */
  flowId: string;
  /** 问卷 ID */
  surveyId?: string;
  /** 问卷提交埋点 */
  onSubmitTrack: (params: {
    /** 问卷 ID */
    surveyId?: string;
    /** 问卷答案 */
    answers: IEarlySettlementSurveyAnswer[];
  }) => void;
  /** 问卷提交失败埋点 */
  onSubmitFailTrack: (params: {
    /** 问卷 ID */
    surveyId?: string;
    /** 错误信息 */
    error: unknown;
  }) => void;
  /** 问卷提交终态后继续还款流程 */
  onContinueAfterSubmit: () => Promise<void>;
}

export const useEarlySettlementSurveySubmit = ({
  flowId,
  surveyId,
  onSubmitTrack,
  onSubmitFailTrack,
  onContinueAfterSubmit,
}: UseEarlySettlementSurveySubmitParams) => {
  const submitLock = useRef(false);
  const [submitting, setSubmitting] = useState(false);

  const finishSubmit = useMemoizedFn(() => {
    Loading.hide();
    setSubmitting(false);
    submitLock.current = false;
  });

  const handleSubmit = useMemoizedFn(
    async (answers: IEarlySettlementSurveyAnswer[]) => {
      if (submitLock.current || !surveyId) {
        return;
      }

      submitLock.current = true;
      setSubmitting(true);
      Loading.show();

      try {
        onSubmitTrack({
          surveyId,
          answers,
        });

        try {
          const res = await submitEarlySettlementSurvey({
            scene: EarlySettlementSurveyScene.SETTLEMENT,
            bizId: flowId,
            surveyId,
            answers: answers.map((answer) => ({
              questionId: answer.questionId,
              optionId: answer.optionId,
            })),
          });
          assertSurveySubmitSuccess(res);
        } catch (error) {
          onSubmitFailTrack({
            surveyId,
            error,
          });
        }

        await onContinueAfterSubmit();
      } finally {
        finishSubmit();
      }
    },
  );

  return {
    submitting,
    handleSubmit,
  };
};
