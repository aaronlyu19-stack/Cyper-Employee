/**
 * 动码弹窗组件
 */

import { Dialog } from '@shuhecomp/mobile-plus';
import clsx from 'clsx';

import { CLOSE_ICON } from '@/pages/repayment/img';

import { VcodeContent } from './components/VcodeContent';
import styles from './index.less';
import type { MobileVcodePopupProps } from './types';

export const MobileVcodePopup = ({
  visible,
  mobile,
  errorMsg,
  countdownText,
  canResend,
  onCancel,
  onConfirm,
  onResend,
  onVcodeChange,
  showChangeMobile,
}: MobileVcodePopupProps) => {
  return (
    <Dialog
      visible={visible}
      destroyOnClose
      dialogClassName={clsx(styles.vcodeDialog)}
      dialogWrapClassName={clsx(styles.vcodeWrap)}
      dialogBodyClassName={clsx(styles.vcodeBody)}
      dialogAnimation="bottom-slide"
      maskAnimation="fade"
      onClose={onCancel}
    >
      <div className={styles.vcodeContainer}>
        <div className={styles.title}>
          短信验证
          <div className={styles.closeBtn} onClick={onCancel}>
            <img src={CLOSE_ICON} alt="关闭" />
          </div>
        </div>
        <div className={styles.content}>
          <VcodeContent
            mobile={mobile}
            errorMsg={errorMsg}
            countdownText={countdownText}
            canResend={canResend}
            onResend={onResend}
            onSubmit={(vcode) => onConfirm(vcode)}
            onVcodeChange={onVcodeChange}
            showChangeMobile={showChangeMobile}
          />
        </div>
        <div className={styles.bottomTag} />
      </div>
    </Dialog>
  );
};
