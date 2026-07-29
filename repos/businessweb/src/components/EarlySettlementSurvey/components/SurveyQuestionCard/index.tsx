import clsx from 'clsx';
import React from 'react';

import type {
  IEarlySettlementSurveyOption,
  IEarlySettlementSurveyQuestion,
} from '../../types';
import styles from './index.less';

interface SurveyQuestionCardProps {
  /** 题目卡片节点引用 */
  cardRef?: React.Ref<HTMLDivElement>;
  /** 当前题目 */
  question: IEarlySettlementSurveyQuestion;
  /** 当前题号，从 1 开始 */
  current: number;
  /** 总题数 */
  total: number;
  /** 当前选中选项 ID */
  selectedOptionId?: string;
  /** 选择选项 */
  onSelectOption: (option: IEarlySettlementSurveyOption) => void;
}

export const SurveyQuestionCard: React.FC<SurveyQuestionCardProps> = ({
  cardRef,
  question,
  current,
  total,
  selectedOptionId,
  onSelectOption,
}) => {
  return (
    <div
      ref={cardRef}
      className={styles.card}
      data-testid="early-settlement-survey-question-card"
    >
      <div className={styles.questionHeader}>
        <div
          className={styles.questionTitle}
          data-testid="early-settlement-survey-question-title"
        >
          {question.title}
        </div>
        <div className={styles.progress}>
          <span className={styles.current}>{current}</span>
          <span className={styles.total}>/{total}</span>
        </div>
      </div>
      <div className={styles.optionList}>
        {question.options.map((option) => {
          const selected = selectedOptionId === option.optionId;
          return (
            <button
              key={option.optionId}
              className={clsx(
                styles.optionItem,
                selected && styles.optionSelected,
              )}
              type="button"
              data-testid="early-settlement-survey-option"
              data-option-id={option.optionId}
              onClick={() => onSelectOption(option)}
            >
              <span className={styles.optionText}>{option.label}</span>
            </button>
          );
        })}
      </div>
    </div>
  );
};
