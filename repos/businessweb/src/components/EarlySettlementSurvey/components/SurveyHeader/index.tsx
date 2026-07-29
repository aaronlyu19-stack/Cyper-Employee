import React from 'react';

import styles from './index.less';

interface SurveyHeaderProps {
  /** 问卷标题 */
  title: string;
  /** 问卷说明 */
  description?: string;
  /** 跳过文案 */
  skipText: string;
  /** 点击跳过 */
  onSkip: () => void;
}

export const SurveyHeader: React.FC<SurveyHeaderProps> = ({
  title,
  description,
  skipText,
  onSkip,
}) => {
  return (
    <div className={styles.header}>
      <button
        className={styles.skipButton}
        type="button"
        data-testid="early-settlement-survey-skip"
        onClick={onSkip}
      >
        {skipText}
      </button>
      <div className={styles.title}>{title}</div>
      {description ? (
        <div className={styles.description}>{description}</div>
      ) : null}
    </div>
  );
};
