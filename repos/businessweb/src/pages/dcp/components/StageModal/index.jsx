import React, { useRef, useState, useEffect, useContext } from 'react';
import ShuheAPI from '@shuhejs/shuheapi';
import { trackWithPageName } from '@/lib';
import { EVENT_TYPE } from '@/constant';
import Context from '@/pages/dcp/lib/Context';
import { ModalWrapper, ConfirmModal } from '@/components';
import { useTrack } from '@/utils';
import closeIcon from '../../images/close.png';
import './styles.less';

const Index = ({ visible, btnDisableText, btnText, onOk, onCancel, isOpen, pageName = '' }) => {
  const track = useTrack(pageName);

  const [selectedIdx, setSelectedIdx] = useState(0);
  const [modalShow, setModalShow] = useState(false);

  const { baseData, popList, updatePopList, stageData = {}, eventKey } = useContext(Context);
  const { stageList = [], recommendStage, currentStage, defaultTips, tips, icon, button = {} } = stageData;

  const pageTitle = baseData?.title || document.title;
  const tipsDom = useRef();
  const [isRoll, setIsRoll] = useState(false);

  useEffect(() => {
    document.documentElement.style.overflow = visible ? 'hidden' : 'scroll';
    if (visible) {
      scrollTip();
    }
  }, [visible]);

  useEffect(() => {
    if (!visible) return;
    const curIdx = stageList.findIndex(({ stage }) => stage === recommendStage);
    setSelectedIdx(curIdx);
  }, [stageList, visible]);

  const onClose = () => {
    onCancel();
  };

  const onSubmit = () => {
    track({ behaviorName: `分期选择半屏弹层_确定_点击`, eventKey: eventKey.STAGE_POPOUT_SUBMIT_CLICK, eventType: EVENT_TYPE.CLICK });
    const stageInfo = stageList[selectedIdx] || {};
    if (!isOpen && stageInfo.stage < currentStage) {
      ShuheAPI.track({ behaviorName: `分期选择半屏弹层温馨提示_曝光`, eventKey: eventKey.STAGE_CONFIRM_EXPLOSURE, eventType: EVENT_TYPE.EXPLOSURE });
      toggleModal(true);
    } else {
      onOk && onOk(stageInfo);
    }
  };

  const onSelectStage = (index) => {
    track({ behaviorName: `分期选择半屏弹层_选择期数_点击`, eventKey: eventKey.STAGE_POPOUT_SELECT_CLICK, eventType: EVENT_TYPE.CLICK });
    setSelectedIdx(index);
  };

  const toggleModal = (val) => {
    setModalShow(val);
  };

  const tryClick = () => {
    track({ behaviorName: `分期选择半屏弹层_试一试_点击`, eventKey: eventKey.STAGE_POPOUT_TRY_CLICK, eventType: EVENT_TYPE.CLICK });
    const defaultIdx = stageList.findIndex((item) => item.defaultSelect === true);
    onSelectStage(defaultIdx);
  };

  const modalConfig = {
    position: 'center',
    visible: modalShow,
    modalName: `${pageTitle}_分期设置半屏弹层温馨提示`,
    // title: '温馨提示',
    content: `当前交易分${currentStage}期，若修改为${stageList[selectedIdx] && stageList[selectedIdx].stage}期，每月还款压力将会增加哦`,
    btnList: [
      {
        type: 'default',
        text: '我再想想',
        onClick: () => {
          ShuheAPI.track({ behaviorName: `分期选择半屏弹层温馨提示_我再想想_点击`, eventKey: eventKey.STAGE_POPOUT_TRY_CLICK, eventType: EVENT_TYPE.CLICK });
          toggleModal(false);
        },
      },
      {
        type: 'primary',
        text: '确认修改',
        onClick: () => {
          ShuheAPI.track({ behaviorName: `分期选择半屏弹层温馨提示_确认修改_点击`, eventKey: eventKey.STAGE_POPOUT_TRY_CLICK, eventType: EVENT_TYPE.CLICK });
          const stageInfo = stageList[selectedIdx] || {};
          toggleModal(false);
          onOk && onOk(stageInfo);
        },
      },
    ],
  };
  //tips滚动设置
  const scrollTip = () => {
    const _box = tipsDom.current;
    const _info = tipsDom.current.children[0];
    if (_info.clientWidth >= _box.clientWidth - 20) {
      setIsRoll(true);
    }
  };

  const { bottomTips, hundredYuanFeePerDayDesc, defaultSelect } = stageList[selectedIdx] || {};
  const { buttonDesc } = button;
  return (
    <>
      <div className="modal-box flex-end">
        <div className="modal-box__title">
          <img className="close-icon" src={closeIcon} alt="#" onClick={onClose} />
          分期设置
        </div>
        <div className="tip" ref={tipsDom}>
          <span className={isRoll ? 'tips-loop' : ''}>
            {bottomTips}
            {hundredYuanFeePerDayDesc}
          </span>
        </div>
        <div className="modal-box__content">
          <div className="stage-status">
            <div className="label">{stageData.statusTitle}</div>
            <div className="value">{stageData.status}</div>
          </div>
          <div className="stage-method">
            <div className="stage-method-title">设置分期方式</div>
            <div className="stage-method-list">
              {stageList.map(({ rate, rateDesc, stage, stageDesc, stageSelectedDesc, StageModal, defaultSelect, tag }, index) => (
                <div className={`stage-method-item${selectedIdx === index ? ' selected' : ''}`} key={index} onClick={() => onSelectStage(index)}>
                  <div className="stage-value" dangerouslySetInnerHTML={{ __html: selectedIdx === index ? stageSelectedDesc : stageDesc }} />
                  <div className="stage-desc">
                    {rateDesc}
                    <div>{rate}</div>
                  </div>
                  {tag && (
                    <div className="subscript">
                      <div>{tag}</div>
                    </div>
                  )}
                </div>
              ))}
            </div>
          </div>
          <div className="recommend-content">
            <div className="recommend-text">
              {/* {icon && <img src={icon} alt="" />} */}
              <div dangerouslySetInnerHTML={{ __html: defaultSelect ? defaultTips : tips }} />
            </div>
            {!defaultSelect && (
              <div className="recommend-btn" onClick={tryClick}>
                {buttonDesc}
              </div>
            )}
          </div>
        </div>

        <div className={`modal-box__btn-area`} onClick={onSubmit}>
          {btnText}
        </div>
      </div>
      {modalShow && <ConfirmModal {...modalConfig} />}
    </>
  );
};

export default ModalWrapper(Index);
