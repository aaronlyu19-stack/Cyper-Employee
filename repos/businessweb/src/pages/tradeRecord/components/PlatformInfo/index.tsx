import { useEffect, useState } from 'react';

import { useTrack } from '@/utils';

import { infoIcon } from '../../images';
import Modal from '../Modal';
import styles from './index.less';

interface LoanPlatformProps {
  trackPageName?: string;
  platformIconSrc?: string;
  platformName?: string;
  platformDes?: string;
  platformNameEventKey?: string;
  platformExplainEventKey?: string;
  platformIconEventKey?: string;
}

export default function PlatformInfoTag(props: LoanPlatformProps) {
  const {
    trackPageName = '',
    platformIconSrc = '',
    platformName = '',
    platformDes = '',
    platformNameEventKey = '',
    platformExplainEventKey = '',
    platformIconEventKey = '',
  } = props;

  const platformInfoTagTrack = useTrack(trackPageName || document.title);

  const [modalVisible, setModalVisible] = useState(false);

  const handleClick = () => {
    setModalVisible(true);
    platformInfoTagTrack({
      behaviorName: 'API渠道说明_元素曝光',
      eventKey: platformExplainEventKey,
      eventType: '$show',
    });
  };

  const handleModalBtnClick = () => {
    setModalVisible(false);
  };

  useEffect(() => {
    platformInfoTagTrack({
      behaviorName: `${platformName}_元素曝光`,
      eventKey: platformNameEventKey,
      eventType: '$show',
    });
    !!platformIconEventKey &&
      !!platformIconSrc &&
      platformInfoTagTrack({
        behaviorName: `API渠道logo_元素曝光`,
        eventKey: platformIconEventKey,
        eventType: '$show',
      });
  }, []);

  return (
    <>
      <div className={styles.loanPlatform} onClick={handleClick}>
        {Boolean(platformIconSrc) && (
          <img className={styles.loanPlatformIcon} src={platformIconSrc} />
        )}
        <span className={styles.loanPlatformName}>{platformName}</span>
        <img className={styles.loanPlatformTipsIcon} src={infoIcon} />
      </div>
      <Modal
        visible={modalVisible}
        content={platformDes}
        confirmText="我知道了"
        onOk={handleModalBtnClick}
        okBtnCls={styles.modalBtn}
      />
    </>
  );
}
