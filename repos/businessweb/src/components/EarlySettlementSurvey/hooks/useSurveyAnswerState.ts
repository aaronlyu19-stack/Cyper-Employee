import { useMemoizedFn } from '@shuhecomp/hooks';
import { useMemo, useState } from 'react';

import type {
  IEarlySettlementSurveyAnswer,
  IEarlySettlementSurveyOption,
  IEarlySettlementSurveyQuestion,
} from '../types';

interface UseSurveyAnswerStateResult {
  /** 已选答案列表 */
  answers: IEarlySettlementSurveyAnswer[];
  /** 当前题已选选项 ID */
  getSelectedOptionId: (questionId: string) => string | undefined;
  /** 选择题目选项 */
  selectOption: (
    question: IEarlySettlementSurveyQuestion,
    option: IEarlySettlementSurveyOption,
  ) => void;
  /** 重置答案 */
  resetAnswers: () => void;
}

export const useSurveyAnswerState = (): UseSurveyAnswerStateResult => {
  const [answers, setAnswers] = useState<IEarlySettlementSurveyAnswer[]>([]);

  const answerMap = useMemo(() => {
    return Object.fromEntries(
      answers.map((answer) => [answer.questionId, answer]),
    ) as Record<string, IEarlySettlementSurveyAnswer>;
  }, [answers]);

  const getSelectedOptionId = useMemoizedFn((questionId: string) => {
    return answerMap[questionId]?.optionId;
  });

  const selectOption = useMemoizedFn(
    (
      question: IEarlySettlementSurveyQuestion,
      option: IEarlySettlementSurveyOption,
    ) => {
      setAnswers((prevAnswers) => {
        const nextAnswer: IEarlySettlementSurveyAnswer = {
          questionId: question.questionId,
          questionTitle: question.title,
          optionId: option.optionId,
          optionLabel: option.label,
        };
        const exists = prevAnswers.some(
          (answer) => answer.questionId === question.questionId,
        );

        if (!exists) {
          return [...prevAnswers, nextAnswer];
        }

        return prevAnswers.map((answer) => {
          if (answer.questionId === question.questionId) {
            return nextAnswer;
          }
          return answer;
        });
      });
    },
  );

  const resetAnswers = useMemoizedFn(() => {
    setAnswers([]);
  });

  return {
    answers,
    getSelectedOptionId,
    selectOption,
    resetAnswers,
  };
};
