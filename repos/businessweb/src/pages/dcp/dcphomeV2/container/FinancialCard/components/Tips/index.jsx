import './styles.less';

import ShuheAPI from '@shuhejs/shuheapi';
import React from 'react';

import { EVENT_TYPE } from '@/constant';
import { useTrack } from '@/utils';

import { EVENT_KEY_V2 } from '../../../../constants';

const PAGE_NAME = '还享花主页';

function Tips({ dataSource = {} }) {
  const prefixCls = 'tipsWrapperV2';
  const track = useTrack(PAGE_NAME);

  const { overpaymentRichTextTips, buttonUrl, disable } = dataSource;

  const handleOverpaymentClick = () => {
    track({
      eventKey: EVENT_KEY_V2.OVERPAYMENT_CLICK,
      eventType: EVENT_TYPE.CLICK.val,
      behaviorName: '溢缴款提现_元素点击',
    });

    ShuheAPI.openUrl(buttonUrl);
  };

  return (
    <div className={prefixCls}>
      <div
        className={`${prefixCls}-desc`}
        dangerouslySetInnerHTML={{ __html: overpaymentRichTextTips }}
      />
      {!disable && (
        <div
          className={`${prefixCls}-moreIconV2`}
          onClick={handleOverpaymentClick}
        />
      )}
    </div>
  );
}

export default Tips;
