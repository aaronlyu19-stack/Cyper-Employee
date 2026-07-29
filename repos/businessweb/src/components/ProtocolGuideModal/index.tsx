import { useMemoizedFn } from '@shuhecomp/hooks';
import { Dialog } from '@shuhecomp/mobile-plus';
import clsx from 'clsx';

import { useLockBodyScroll } from '@/hooks/useLockBodyScroll';
import { formatRichText } from '@/utils/richText';

import styles from './index.less';

export interface ProtocolGuideModalProps {
  /** 是否显示 */
  visible: boolean;
  /** 关闭回调 */
  onClose: () => void;
  /** 确认回调 */
  onConfirm: () => void;
  /** 协议文案（支持富文本） */
  protocolDesc?: string;
}

/**
 * 协议引导弹窗组件
 * 用于引导用户阅读并同意协议
 */
export const ProtocolGuideModal = ({
  visible,
  onClose,
  onConfirm,
  protocolDesc,
}: ProtocolGuideModalProps) => {
  const handleConfirm = useMemoizedFn(() => {
    onConfirm();
    onClose();
  });

  const handleClose = useMemoizedFn(() => {
    onClose();
  });

  useLockBodyScroll(visible);

  return (
    <Dialog
      visible={visible}
      destroyOnClose
      dialogClassName={clsx(styles.modalContainer)}
      dialogWrapClassName={clsx(styles.modalWrap)}
      dialogBodyClassName={clsx(styles.modalBody)}
      dialogAnimation="bottom-slide"
      maskAnimation="fade"
      onMaskClick={handleClose}
    >
      <div className={styles.protocolGuideModalWrapper}>
        {/* 关闭按钮 */}
        <div className={styles.closeButton} onClick={handleClose} />

        {/* 标题 */}
        <div className={styles.title}>请同意以下协议</div>

        {/* 协议文案 */}
        <div
          className={styles.protocolText}
          dangerouslySetInnerHTML={{
            __html: formatRichText(protocolDesc || ''),
          }}
        />

        {/* 确认按钮 */}
        <div className={styles.confirmButton} onClick={handleConfirm}>
          同意并继续
        </div>
      </div>
    </Dialog>
  );
};
