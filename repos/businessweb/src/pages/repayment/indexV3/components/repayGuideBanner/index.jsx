import { useEffect } from 'react';

import { useTrack } from '@/utils';

import { bookIcon, repayGuideBannerBg } from '../../../img';
import { REPAYMENT_PAGE_TRACK_POINT } from '../../trackPoint';
import styles from './index.less';

const RepayGuideBanner = (props) => {
  const track = useTrack(REPAYMENT_PAGE_TRACK_POINT.PAGE_NAME);
  const { onClick, imgSrc, enalbeV2Style = true } = props || {};

  const handleBannerClick = (evt) => {
    track({
      eventKey:
        REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_REPAY_GUIDE_BANNER_CLICK.key,
      eventType:
        REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_REPAY_GUIDE_BANNER_CLICK.type,
      behaviorName:
        REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_REPAY_GUIDE_BANNER_CLICK.value(),
    });
    onClick && onClick(evt);
  };

  useEffect(() => {
    track({
      eventKey:
        REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_REPAY_GUIDE_BANNER_EXPOSURE.key,
      eventType:
        REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_REPAY_GUIDE_BANNER_EXPOSURE.type,
      behaviorName:
        REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_REPAY_GUIDE_BANNER_EXPOSURE.value(),
    });
  }, []);

  const renderV2Style = () => {
    return (
      <div className={`${styles.repayGuideBannerBox}`}>
        <div
          onClick={handleBannerClick}
          className={`${styles.repayGuideBannerV2}`}
        >
          <img
            className={`${styles.guideBookIcon}`}
            src={bookIcon}
            alt="还款指南"
          />

          <span className={styles.guideBookText}>还款指南</span>
        </div>
      </div>
    );
  };

  return enalbeV2Style ? (
    renderV2Style()
  ) : (
    <div className={styles.repayGuideBanner} onClick={handleBannerClick}>
      <img
        className={styles.repayGuideBannerImg}
        src={imgSrc || repayGuideBannerBg}
      />
    </div>
  );
};

export default RepayGuideBanner;
