import React from 'react';

import styles from './index.less';

interface SurveyFooterProps {
  /** 是否为最后一题 */
  isLastQuestion: boolean;
  /** 取消文案 */
  cancelText: string;
  /** 下一题文案 */
  nextText: string;
  /** 提交文案 */
  submitText: string;
  /** 点击取消 */
  onCancel: () => void;
  /** 点击下一题 */
  onNext: () => void;
  /** 点击提交问卷 */
  onSubmit: () => void;
}

export const SurveyFooter: React.FC<SurveyFooterProps> = ({
  isLastQuestion,
  cancelText,
  nextText,
  submitText,
  onCancel,
  onNext,
  onSubmit,
}) => {
  return (
    <div className={styles.footer}>
      <button
        className={styles.cancelButton}
        type="button"
        data-testid="early-settlement-survey-cancel"
        onClick={onCancel}
      >
        {cancelText}
      </button>
      {isLastQuestion ? (
        <button
          className={styles.primaryButton}
          type="button"
          data-testid="early-settlement-survey-submit"
          onClick={onSubmit}
        >
          {submitText}
        </button>
      ) : (
        <button
          className={styles.primaryButton}
          type="button"
          data-testid="early-settlement-survey-next"
          onClick={onNext}
        >
          {nextText}
        </button>
      )}
    </div>
  );
};
