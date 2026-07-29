import React, { useState, useEffect, useRef, useContext } from 'react';
import { EVENT_KEY } from '@/pages/dcp/dcphome/constants';
import Context from '@/pages/dcp/lib/Context';
import './style.less';
import { nextStep } from '@/pages/dcp/lib/nextStep';
import Api from './services';
import ShuheAPI from '@shuhejs/shuheapi';
import { showToast } from '@/utils/index';

function BulletinBoard({ dataSource = {}, dataAll = {} }) {
  const { jumpAndTrack } = useContext(Context);
  const virtualDom = useRef(null);

  const [isScrolling, setIsScrolling] = useState(false);
  const useNewProcess = dataAll.useNewProcess;

  const trackClickEventKey = EVENT_KEY.BULLETIN_BOARD_TRACK_CLICK;

  const urlData = ShuheAPI.allParams()?.sh_bizParams || ShuheAPI.getUrlParams();
  const payChannel = urlData.payChannel;
  const openAcctChannel = urlData.openAcctChannel;
  const openAcctScene = urlData.openAcctScene;

  useEffect(() => {
    const domClientWidth = document.body.clientWidth;
    const virtualDomClientWidth = virtualDom.current.clientWidth;
    setIsScrolling(virtualDomClientWidth > domClientWidth);
  }, [dataSource]);

  const handleJump = () => {
    const { jumpUrl, trackName = '公告' } = dataSource;
    if (!useNewProcess) {
      jumpUrl && jumpAndTrack(jumpUrl, trackName, trackClickEventKey, dataSource);
    } else {
      if (!dataSource.openAccount) {
        jumpUrl && jumpAndTrack(jumpUrl, trackName, trackClickEventKey, dataSource);
      } else {
        preOpen();
      }
    }
  };
  const preOpen = () => {
    let params = {
      stepName: urlData.stepName ? urlData.stepName : 'ACCOUNT_OPEN_GUIDE',
      payChannel: payChannel,
      openAcctChannel: openAcctChannel,
      openAcctScene: openAcctScene,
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
    <div className="bulletin-board-wrapper" onClick={handleJump}>
      <div className={`text ${isScrolling ? ' scroll' : ''}`}>{renderText}</div>
      <div className="virtual-dom" ref={virtualDom}>
        {text}
      </div>
    </div>
  );
}

export default BulletinBoard;
