import { useMemoizedFn } from '@shuhecomp/hooks';

import type {
  IEarlySettlementSurveyAnswer,
  IEarlySettlementSurveyPageTurnParams,
} from '@/components/EarlySettlementSurvey/types';

import { SettlementSurveyTrackPoints } from './trackPoint';

export interface ISettlementSurveyTrackBaseParams {
  /** 还款流程 ID */
  flowId: string;
}

export interface UseSettlementSurveyTrackParams {
  /** 页面埋点方法 */
  track: (params: Record<string, unknown>) => void;
  /** 基础埋点参数 */
  baseParams: ISettlementSurveyTrackBaseParams;
}

const getTrackErrorParams = (error: unknown) => {
  const errorData = error as { code?: string; message?: string; msg?: string };

  return {
    errorCode: errorData?.code,
    errorMsg:
      error instanceof Error
        ? error.message
        : errorData?.message || errorData?.msg || '系统忙不过来了',
  };
};

interface ISurveyShowTrackParams {
  /** 还款流程 ID */
  flowId?: string;
  /** 问卷 ID */
  surveyId?: string;
  /** 问卷题目数量 */
  questionCount: number;
  /** 是否曝光 */
  isshow: boolean;
}

interface ISurveySkipTrackParams {
  /** 问卷 ID */
  surveyId?: string;
  /** 当前题目 ID */
  currentQuestionId?: string;
}

interface ISurveySubmitTrackParams {
  /** 问卷 ID */
  surveyId?: string;
  /** 问卷答案 */
  answers: IEarlySettlementSurveyAnswer[];
}

interface ISurveySystemSkipTrackParams {
  /** 还款流程 ID */
  flowId?: string;
  /** 跳过原因 */
  skipReason?: string;
}

interface ISurveyFailTrackParams {
  /** 问卷 ID */
  surveyId?: string;
  /** 错误信息 */
  error: unknown;
}

export const useSettlementSurveyTrack = ({
  track,
  baseParams,
}: UseSettlementSurveyTrackParams) => {
  const trackSurveyShow = useMemoizedFn((params: ISurveyShowTrackParams) => {
    track({
      ...SettlementSurveyTrackPoints.SURVEY_SHOW,
      ...baseParams,
      ...params,
    });
  });

  const trackSurveySkip = useMemoizedFn((params: ISurveySkipTrackParams) => {
    track({
      ...SettlementSurveyTrackPoints.SURVEY_SKIP,
      ...baseParams,
      ...params,
    });
  });

  const trackSurveyCancel = useMemoizedFn(() => {
    track({
      ...SettlementSurveyTrackPoints.SURVEY_CANCEL,
      ...baseParams,
    });
  });

  const trackSurveyNext = useMemoizedFn(
    (params: IEarlySettlementSurveyPageTurnParams) => {
      track({
        ...SettlementSurveyTrackPoints.SURVEY_NEXT,
        ...baseParams,
        ...params,
      });
    },
  );

  const trackSurveySubmit = useMemoizedFn(
    (params: ISurveySubmitTrackParams) => {
      track({
        ...SettlementSurveyTrackPoints.SURVEY_SUBMIT,
        ...baseParams,
        surveyId: params.surveyId,
        answers: params.answers.map((answer) => ({
          questionId: answer.questionId,
          selectedOptionId: answer.optionId,
          optionLabel: answer.optionLabel,
          question_title: answer.questionTitle,
          selected_option_label: answer.optionLabel,
        })),
      });
    },
  );

  const trackSurveySystemSkip = useMemoizedFn(
    (params: ISurveySystemSkipTrackParams) => {
      track({
        ...SettlementSurveyTrackPoints.SURVEY_SYSTEM_SKIP,
        ...baseParams,
        flowId: params.flowId || baseParams.flowId,
        skipReason: params.skipReason,
      });
    },
  );

  const trackSurveySubmitFail = useMemoizedFn(
    (params: ISurveyFailTrackParams) => {
      track({
        ...SettlementSurveyTrackPoints.SURVEY_SUBMIT_FAIL,
        ...baseParams,
        surveyId: params.surveyId,
        ...getTrackErrorParams(params.error),
      });
    },
  );

  const trackSurveyRetrialFail = useMemoizedFn(
    (error: unknown, flowId?: string) => {
      track({
        ...SettlementSurveyTrackPoints.SURVEY_RETRIAL_FAIL,
        ...baseParams,
        flowId: flowId || baseParams.flowId,
        ...getTrackErrorParams(error),
      });
    },
  );

  const trackSurveySkipFail = useMemoizedFn(
    (params: ISurveyFailTrackParams) => {
      track({
        ...SettlementSurveyTrackPoints.SURVEY_SKIP_FAIL,
        ...baseParams,
        surveyId: params.surveyId,
        ...getTrackErrorParams(params.error),
      });
    },
  );

  return {
    trackSurveyShow,
    trackSurveySkip,
    trackSurveyCancel,
    trackSurveyNext,
    trackSurveySubmit,
    trackSurveySystemSkip,
    trackSurveySubmitFail,
    trackSurveyRetrialFail,
    trackSurveySkipFail,
  };
};
