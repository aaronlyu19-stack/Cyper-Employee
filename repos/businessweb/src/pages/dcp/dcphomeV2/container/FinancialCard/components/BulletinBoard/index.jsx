import './style.less';

import ShuheAPI from '@shuhejs/shuheapi';
import React, { useContext, useEffect, useRef, useState } from 'react';

import { EVENT_KEY } from '@/pages/dcp/dcphome/constants';
import Context from '@/pages/dcp/lib/Context';
import { nextStep } from '@/pages/dcp/lib/nextStep';
import { showToast } from '@/utils/index';

import Api from './services';

function BulletinBoard({ dataSource = {}, dataAll = {} }) {
  const prefixCls = 'bulletinBoardWrapperV2';
  const { jumpAndTrack } = useContext(Context);
  const virtualDom = useRef(null);

  const [isScrolling, setIsScrolling] = useState(false);
  const { useNewProcess } = dataAll;

  const trackClickEventKey = EVENT_KEY.BULLETIN_BOARD_TRACK_CLICK;

  const urlData = ShuheAPI.allParams()?.sh_bizParams || ShuheAPI.getUrlParams();
  const { payChannel } = urlData;
  const { openAcctChannel } = urlData;
  const { openAcctScene } = urlData;

  useEffect(() => {
    const domClientWidth = document.body.clientWidth;
    const virtualDomClientWidth = virtualDom.current.clientWidth;
    setIsScrolling(virtualDomClientWidth > domClientWidth);
  }, [dataSource]);

  const handleJump = () => {
    const { jumpUrl, trackName = '公告' } = dataSource;
    if (!useNewProcess) {
      jumpUrl &&
        jumpAndTrack(jumpUrl, trackName, trackClickEventKey, dataSource);
    } else if (!dataSource.openAccount) {
      jumpUrl &&
        jumpAndTrack(jumpUrl, trackName, trackClickEventKey, dataSource);
    } else {
      preOpen();
    }
  };
  const preOpen = () => {
    const params = {
      stepName: urlData.stepName ? urlData.stepName : 'ACCOUNT_OPEN_GUIDE',
      payChannel,
      openAcctChannel,
      openAcctScene,
    };
    Api.getLeadBtn(params)
      .then((res) => {
        if (res.data.nextStep) {
          nextStep(res.data.nextStep, res.data, res.data.resultPageJumpUrl);
        }
      })
      .catch((err) => {
        showToast(err.message);
      });
  };

  const { text } = dataSource;
  const renderText = isScrolling ? ` ${text} ${text}` : text;
  return (
    <div className={prefixCls} onClick={handleJump}>
      <div className={`${prefixCls}-text ${isScrolling ? ' scroll' : ''}`}>
        {renderText}
      </div>
      <div className={`${prefixCls}-virtualDom`} ref={virtualDom}>
        {text}
      </div>
    </div>
  );
}

export default BulletinBoard;
