import './index.less';

import { useState } from 'react';

import { useTrack } from '@/utils';

import { TRADE_RECORD_COUPON_INFO_PAGE_TRACK_POINT } from '../../trackPoint';

interface CouponProps {
  name: string;
  campaignName: string;
  effectiveTime: string;
  mainTitle: string;
  useCondDetail: string;
  operation: string;
  detailTitle: string;
  detail: string;
}

export default function Coupon(props: CouponProps) {
  const track = useTrack(TRADE_RECORD_COUPON_INFO_PAGE_TRACK_POINT.PAGE_NAME);

  const {
    name,
    campaignName,
    effectiveTime,
    mainTitle,
    useCondDetail,
    operation,
    detailTitle,
    detail,
  } = props;

  const [detailShow, setDetailShow] = useState(false);

  const handleToggle = () => {
    track({
      eventKey:
        TRADE_RECORD_COUPON_INFO_PAGE_TRACK_POINT.COUPON_DETAIL_CLICK.key,
      eventType:
        TRADE_RECORD_COUPON_INFO_PAGE_TRACK_POINT.COUPON_DETAIL_CLICK.type,
      behaviorName:
        TRADE_RECORD_COUPON_INFO_PAGE_TRACK_POINT.COUPON_DETAIL_CLICK.value(),
    });

    setDetailShow((prev) => !prev);
  };

  return (
    <div className={`couponWrap USED`}>
      <div className={`couponInfo`}>
        <div className="infoLeft">
          <div className="modify-triangle" />
          <div className="leftContainer">
            {mainTitle ? <p className={`main-title`}>{mainTitle}</p> : null}
            <p className="name">{name}</p>
          </div>
        </div>
        <div className="infoRight">
          <div
            className={`rightContainer${
              useCondDetail ? ' rightContainer--dashed' : ''
            }`}
          >
            <div className="campaignName">
              <span>
                {campaignName.length > 30
                  ? `${campaignName.slice(0, 29)}...`
                  : campaignName}
              </span>
            </div>

            {effectiveTime ? (
              <div className="effective-time">有效期: {effectiveTime}</div>
            ) : null}
            {detail ? (
              <div className="use-condition">使用条件: {detail}</div>
            ) : null}
            {operation ? (
              <div className="operationWrap">
                <div className="operation">{operation}</div>
              </div>
            ) : null}
          </div>
          {useCondDetail && (
            <div className="detailControl" onClick={handleToggle}>
              <p>{detailTitle}</p>
              <div className={detailShow ? 'dropUp' : 'dropDown'} />
            </div>
          )}
        </div>
        <div className="modify-circle" />
      </div>
      {useCondDetail && (
        <div className={`detail ${detailShow ? 'detailShow' : ''}`}>
          {useCondDetail}
        </div>
      )}
    </div>
  );
}
