import { device } from '@shuhejs/device';
import { useEffect } from 'react';

import { arrowRightBlueIcon } from '../../../img';
import { bizTrack } from '../../../util';
import styles from './index.less';

function ResignBar(props) {
  const { goResign, reSignText, pageName } = props;

  useEffect(() => {
    if (reSignText && device.isInApp) {
      const isAlipay = reSignText?.includes('支付宝');
      const bindType = isAlipay ? '支付宝' : '银行卡';
      bizTrack(`我的账单_${pageName}_${bindType}绑定_元素曝光`, {
        eventKey: isAlipay
          ? '549f4adc-c946-406e-a646-796cb8bb94a9'
          : '7631220f-ff5f-4a63-a762-6c58b3e8ef37',
        eventType: '$show',
      });
    }
  }, [reSignText, pageName]);

  return reSignText && device.isInApp ? (
    <div
      className={styles.resignInfoBarV3}
      onClick={() => goResign && goResign()}
    >
      <div className={styles.resignInfoBarText}>{reSignText}</div>
      <img
        className={styles.resignInfoBarIcon}
        src={arrowRightBlueIcon}
        alt=""
      />
    </div>
  ) : null;
}

export default ResignBar;
