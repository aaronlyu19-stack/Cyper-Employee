import ShuheAPI from '@shuhejs/shuheapi';
import React from 'react';

import { useTrack } from '@/utils';

import { TRACK_POINT } from '../../../trackPoint';
import BACK_ICON from '../../assets/img/backIcon.png';
import styles from './style.less';

const PAGE_NAME = '还享花账单主页面';

const NavBarCustom = (props) => {
  const track = useTrack(PAGE_NAME);
  const { className } = props;

  const handleNavBackClick = () => {
    track({
      eventKey: TRACK_POINT.DCP_BILL_HOME_NAV_BACK_CLICK.key,
      eventType: TRACK_POINT.DCP_BILL_HOME_NAV_BACK_CLICK.type,
      behaviorName: TRACK_POINT.DCP_BILL_HOME_NAV_BACK_CLICK.value,
    });

    ShuheAPI.popWindow();
  };

  const handleOnlineConsultClick = () => {
    track({
      eventKey: TRACK_POINT.DCP_BILL_HOME_ONLINE_CONSULT_CLICK.key,
      eventType: TRACK_POINT.DCP_BILL_HOME_ONLINE_CONSULT_CLICK.type,
      behaviorName: TRACK_POINT.DCP_BILL_HOME_ONLINE_CONSULT_CLICK.value,
    });

    ShuheAPI.openUrl(
      'huanbei://onlineConsult?enterPageId=enjoyPayHomeNew&enterId=1',
    );
  };

  return (
    <div className={`${className} ${styles.navContainer}`}>
      <div className={styles.navLeft} onClick={handleNavBackClick}>
        <img alt="" className={styles.navLeftImg} src={BACK_ICON} />
      </div>
      <div className={styles.navCenter}>还享花账单</div>
      <div className={styles.navRight} onClick={handleOnlineConsultClick}>
        在线客服
      </div>
    </div>
  );
};

export default NavBarCustom;
