import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import { useEffect, useState } from 'react';

import ComponentTrack from '@/lib/component-track/componentTrack';
import { useTrack } from '@/utils';

import { arrowRightCyanIcon, closeCyanIconV2 } from '../../../img';
import { REPAYMENT_PAGE_TRACK_POINT } from '../../trackPoint';
import styles from './index.less';

const { onComponentTrack } = ComponentTrack;

function NoticeBar(props) {
  const track = useTrack(REPAYMENT_PAGE_TRACK_POINT.PAGE_NAME);

  const { noticeInfo } = props || {};

  const { content = '', link = '' } = noticeInfo || {};

  const [closeTipCls, setCloseTipCls] = useState('');

  const handleCloseTip = () => {
    track({
      eventKey:
        REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_NOTICE_BAR_CLOSE_ICON_CLICK.key,
      eventType:
        REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_NOTICE_BAR_CLOSE_ICON_CLICK.type,
      behaviorName:
        REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_NOTICE_BAR_CLOSE_ICON_CLICK.value(),
    });

    setCloseTipCls(styles.closeTip);
  };

  const handleHeadTip = (url) => {
    if (!url) return false;

    // app环境、微信小程序环境
    if (device.isInApp || device.weWebview || device.taroIframe) {
      if (url === 'FAILED_LINK') {
        // 出现还款失败时，接口会返回 FAILED_LINK
        ShuheAPI.openUrl('huanbei://lc/loanTradeRecords?tab=USER_PAY');
        onComponentTrack('click_notice_bar', {
          url: 'huanbei://lc/loanTradeRecords?tab=USER_PAY',
        });
      } else {
        ShuheAPI.openUrl(url);
        onComponentTrack('click_notice_bar', { url });
      }

      return false;
    }

    // 浏览器环境/微信环境
    // 由于后端无法识别环境  因此前端写死这个跳转地址
    ShuheAPI.openUrl(
      `${location.origin}/apphq/huanqi/eloan/lc/loanTradeRecords?tab=REPAY`,
    );
  };

  useEffect(() => {
    track({
      eventKey: REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_NOTICE_BAR_EXPOSURE.key,
      eventType: REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_NOTICE_BAR_EXPOSURE.type,
      behaviorName:
        REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_NOTICE_BAR_EXPOSURE.value(),
    });
  }, []);

  return content ? (
    <div className={`${styles.repaymentNoticeBarAnnounce} ${closeTipCls}`}>
      <div
        className={styles.repaymentNoticeBarAnnounceContent}
        onClick={() => handleHeadTip(link)}
      >
        <div dangerouslySetInnerHTML={{ __html: content }} />
        {link && (
          <img className={styles.icon} src={arrowRightCyanIcon} alt="" />
        )}
      </div>
      <img
        className={styles.icon}
        src={closeCyanIconV2}
        alt=""
        onClick={handleCloseTip}
      />
    </div>
  ) : null;
}

export default NoticeBar;
