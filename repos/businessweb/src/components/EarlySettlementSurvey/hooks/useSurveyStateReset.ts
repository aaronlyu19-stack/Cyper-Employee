import { useMemoizedFn } from '@shuhecomp/hooks';
import { useEffect, useRef } from 'react';

interface UseSurveyStateResetParams {
  /** 是否展示问卷弹窗 */
  visible: boolean;
  /** 问卷唯一标识 */
  surveyId: string;
  /** 重置当前题索引 */
  resetNavigation: () => void;
  /** 重置答案与选中态 */
  resetAnswers: () => void;
}

interface UseSurveyStateResetResult {
  /** 手动重置问卷 UI 状态 */
  resetSurveyState: () => void;
}

export const useSurveyStateReset = ({
  visible,
  surveyId,
  resetNavigation,
  resetAnswers,
}: UseSurveyStateResetParams): UseSurveyStateResetResult => {
  const prevVisibleRef = useRef(visible);
  const prevSurveyIdRef = useRef(surveyId);

  const resetSurveyState = useMemoizedFn(() => {
    resetNavigation();
    resetAnswers();
  });

  useEffect(() => {
    const shouldReset =
      visible &&
      (!prevVisibleRef.current || prevSurveyIdRef.current !== surveyId);

    if (shouldReset) {
      resetSurveyState();
    }

    prevVisibleRef.current = visible;
    prevSurveyIdRef.current = surveyId;
  }, [resetSurveyState, surveyId, visible]);

  return {
    resetSurveyState,
  };
};
