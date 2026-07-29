import React, { useContext } from 'react';
import { EVENT_KEY } from '@/pages/dcp/dcphome/constants';
import Context from '@/pages/dcp/lib/Context';
import './styles.less';

function Tips({ dataSource = {} }) {
  const { jumpAndTrack } = useContext(Context);
  const { overpaymentTips, buttonUrl, buttonDesc, disable } = dataSource;

  const overpaymentClickEventKey = EVENT_KEY.FINANCIAL_CARD_OVERPAYMENT_CLICK;

  return (
    <div className="tips-wrapper">
      <div dangerouslySetInnerHTML={{ __html: overpaymentTips }} />
      {!disable && <div className="more-icon" onClick={() => jumpAndTrack(buttonUrl, '溢缴款提现', overpaymentClickEventKey)} />}
    </div>
  );
}

export default Tips;
