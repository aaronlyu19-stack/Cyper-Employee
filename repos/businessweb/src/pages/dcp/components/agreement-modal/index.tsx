import { useEffect } from 'react';

import Dialog from '@/components/Dialog';

import AgreementContent from '../agreement-content';
import styles from './index.less';

interface staticAgreementListProps {
  agreementName: string;
  agreementUrl: string;
}

interface IAgreementModalProps {
  visible: boolean;
  showClose: boolean;
  title?: string;
  content?: string;
  btnTxt: string;
  agreementUrl?: string;
  // buttonRestriction?: string;//这个属性不适合对外暴露
  needCountDown: boolean; // 参考客户端android和ios的逻辑，这个用来控制是否强制阅读。true是，readingTime=0滑到底部，readingTime>0倒计时。
  countDownSeconds?: number;
  preStaticDesc: string;
  staticAgreementList: staticAgreementListProps[];
  onConfirm?: () => void;
  onClose: () => void;
}

export default function AgreementModal(props: IAgreementModalProps) {
  const { visible, onClose, onConfirm, ...contentProps } = props;

  useEffect(() => {
    document.documentElement.style.overflow = visible ? 'hidden' : 'scroll';
    document.documentElement.style.height = visible ? 'auto' : '100vh';
  }, [visible]);

  return (
    <Dialog
      // 配置
      visible={visible}
      mask={visible}
      dialogAnimation="fade"
      markAnimation="fade"
      // maskClosable={true}
      dialogClassName={styles.modalContainer}
      dialogWrapClassName={styles.modalWrap}
      dialogBodyClassName={styles.modalBody}
      onClose={onClose}
    >
      <AgreementContent
        visible={visible}
        {...contentProps}
        onClose={onClose}
        onConfirm={onConfirm}
      />
    </Dialog>
  );
}
