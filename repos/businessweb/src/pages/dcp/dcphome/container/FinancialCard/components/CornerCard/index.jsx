import React, { useContext } from 'react';
import { EVENT_KEY } from '@/pages/dcp/dcphome/constants';
import Context from '@/pages/dcp/lib/Context';
import './styles.less';

const CornerCard = ({ dataSource, jumpUrl, redTag, expireDate }) => {
  const renderDate = redTag ? expireDate : expireDate;

  const { jumpAndTrack } = useContext(Context);

  const clickEventKey = EVENT_KEY.FINANCIAL_CARD_TEMP_LIMIT_CLICK;
  const handleClick = () => {
    jumpAndTrack(jumpUrl, '额度详情', clickEventKey);
  };

  return (
    <div className="corner-card-wrapper" onClick={handleClick}>
      {dataSource}
      <span className={`date${redTag ? ' warn' : ''}`}>{renderDate}</span>
    </div>
  );
};

export default CornerCard;
