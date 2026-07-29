/**
 * 底部提交按钮组件
 * 固定在页面底部，始终可点击，由上层校验逻辑给出精确 Toast
 */

import { useMemoizedFn } from '@shuhecomp/hooks';
import clsx from 'clsx';

import styles from './index.less';
import type { SubmitButtonProps } from './types';

export const SubmitButton = ({
  text = '确认还款',
  loading = false,
  onClick,
  className,
  tips,
}: SubmitButtonProps) => {
  const handleClick = useMemoizedFn(() => {
    if (loading) return;
    onClick?.();
  });

  return (
    <div className={clsx(styles.submitButtonWrapper, className)}>
      {tips && <div className={styles.tips}>{tips}</div>}
      <button
        type="button"
        className={styles.submitButton}
        onClick={handleClick}
      >
        {text}
      </button>
    </div>
  );
};
