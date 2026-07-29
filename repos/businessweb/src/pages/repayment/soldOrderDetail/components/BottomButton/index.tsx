import { device } from '@shuhejs/device';
import type { FC } from 'react';

import styles from './index.module.less';

interface BottomButtonProps {
  /** 是否显示按钮 */
  show?: boolean;
  /** 页面数据 */
  data?: {
    repayRecordList?: any[];
    repayButtonText?: string;
  } | null;
  /** 点击还款按钮的回调函数 */
  onRepay: () => void;
}

/**
 * 底部按钮组件
 * 展示固定在底部的"发起还款"按钮
 */
const BottomButton: FC<BottomButtonProps> = ({ show, data, onRepay }) => {
  if (!show || !data?.repayButtonText) return null;

  return (
    <div className={styles.bottomBtn}>
      <div className={styles.inner} onClick={onRepay}>
        {data?.repayButtonText}
      </div>
      {!!device?.ios && <div className={styles.space} />}
    </div>
  );
};

export default BottomButton;
