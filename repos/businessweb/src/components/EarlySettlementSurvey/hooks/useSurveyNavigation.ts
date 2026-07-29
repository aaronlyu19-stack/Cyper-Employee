import { useMemoizedFn } from '@shuhecomp/hooks';
import { useMemo, useState } from 'react';

import type { IEarlySettlementSurveyQuestion } from '../types';

interface UseSurveyNavigationParams {
  /** 题目列表 */
  questions: IEarlySettlementSurveyQuestion[];
}

interface UseSurveyNavigationResult {
  /** 当前题索引 */
  currentIndex: number;
  /** 当前题号，从 1 开始 */
  current: number;
  /** 总题数 */
  total: number;
  /** 当前题目 */
  currentQuestion?: IEarlySettlementSurveyQuestion;
  /** 是否为最后一题 */
  isLastQuestion: boolean;
  /** 进入下一题 */
  goNext: () => void;
  /** 重置当前题索引 */
  resetNavigation: () => void;
}

export const useSurveyNavigation = ({
  questions,
}: UseSurveyNavigationParams): UseSurveyNavigationResult => {
  const [currentIndex, setCurrentIndex] = useState(0);
  const total = questions.length;

  const currentQuestion = useMemo(() => {
    return questions[currentIndex];
  }, [currentIndex, questions]);

  const isLastQuestion = currentIndex >= total - 1;

  const goNext = useMemoizedFn(() => {
    setCurrentIndex((prevIndex) => Math.min(prevIndex + 1, total - 1));
  });

  const resetNavigation = useMemoizedFn(() => {
    setCurrentIndex(0);
  });

  return {
    currentIndex,
    current: currentIndex + 1,
    total,
    currentQuestion,
    isLastQuestion,
    goNext,
    resetNavigation,
  };
};
