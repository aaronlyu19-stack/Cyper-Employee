import React, { useState, useEffect, useContext } from 'react';
import { trackWithPageName } from '@/lib';
import { EVENT_TYPE } from '@/constant';
import { EVENT_KEY } from '@/pages/dcp/dcphome/constants';
import Context from '@/pages/dcp/lib/Context';
import { ModalWrapper, ConfirmModal } from '@/components';
import closeIcon from './img/icon_close.png';
import './styles.less';

const Index = ({ visible, title, statusTitle, status, stageList = [], recommendStage, currentStage, defaultTips, tips, icon, btnDisableText, button = {}, btnText, onOk, onCancel }) => {
  const [selectedIdx, setSelectedIdx] = useState(0);
  const [modalShow, setModalShow] = useState(false);

  const { LAYOUTS, popList, updatePopList } = useContext(Context);

  const pageTitle = LAYOUTS?.title || document.title;
  const exposureEventKey = EVENT_KEY.STAGE_MODAL_EXPOSURE;

  useEffect(() => {
    trackWithPageName({
      pageTitle: `${pageTitle}_分期设置半屏弹层`,
      eventType: EVENT_TYPE.EXPLOSURE,
      eventKey: exposureEventKey,
    });
  }, []);

  useEffect(() => {
    setModalShow(popList.confirmPop);
  }, [popList.confirmPop]);

  useEffect(() => {
    if (!visible) return;

    const curIdx = stageList.findIndex(({ stage }) => stage === recommendStage);
    setSelectedIdx(curIdx);
  }, [stageList, visible]);

  const onClose = () => {
    const content = `${pageTitle}_分期设置半屏弹层_关闭`;
    trackWithPageName({ content, eventType: EVENT_TYPE.CLICK, eventKey: EVENT_KEY.STAGE_MODAL_CLOSE_CLICK });
    onCancel();
  };

  const onSubmit = () => {
    const { stage } = stageList[selectedIdx] || {};
    if (stage < currentStage) {
      toggleModal({ confirmPop: true });
    } else {
      const content = `${pageTitle}_分期设置半屏弹层_确定`;
      trackWithPageName({ content, eventType: EVENT_TYPE.CLICK, eventKey: EVENT_KEY.STAGE_MODAL_CONFIRM_BTN_CLICK });
      onOk && onOk(stage);
    }
  };

  const onSelectStage = (index) => {
    const content = `${pageTitle}_分期设置半屏弹层_选择期数`;
    trackWithPageName({ content, eventType: EVENT_TYPE.CLICK, eventKey: EVENT_KEY.STAGE_MODAL_STAGE_CLICK, eventParams: { botton_nam: stageList[selectedIdx] } });
    setSelectedIdx(index);
  };

  const toggleModal = (val) => {
    updatePopList(popList, val);
  };

  const tryClick = () => {
    const content = `${pageTitle}_分期设置半屏弹层_试一试`;
    trackWithPageName({ content, eventType: EVENT_TYPE.CLICK, eventKey: EVENT_KEY.STAGE_MODAL_TRY_CLICK });
    const defaultIdx = stageList.findIndex((item) => item.defaultSelect === true);
    onSelectStage(defaultIdx);
  };

  const modalConfig = {
    position: 'center',
    visible: modalShow,
    modalName: `${pageTitle}_分期设置半屏弹层温馨提示`,
    title: '温馨提示',
    content: `当前交易分${currentStage}期，若修改为${stageList[selectedIdx] && stageList[selectedIdx].stage}期，每月还款压力将会增加哦`,
    btnList: [
      {
        type: 'default',
        text: '我再想想',
        onClick: () => {
          const content = `${pageTitle}_分期设置半屏弹层温馨提示_我再想想`;
          trackWithPageName({ content, eventType: EVENT_TYPE.CLICK, eventKey: EVENT_KEY.STAGE_MODAL_CONFIRM_BTN_CLICK });
          toggleModal({ confirmPop: false });
        },
      },
      {
        type: 'primary',
        text: '确认修改',
        onClick: () => {
          const content = `${pageTitle}_分期设置半屏弹层温馨提示_确认修改`;
          trackWithPageName({ content, eventType: EVENT_TYPE.CLICK, eventKey: EVENT_KEY.STAGE_MODAL_CONFIRM_EDIT_CLICK });
          const { stage } = stageList[selectedIdx] || {};
          onOk && onOk(stage);
        },
      },
    ],
  };
  const { bottomTips, hundredYuanFeePerDayDesc, defaultSelect } = stageList[selectedIdx] || {};
  const { buttonDesc } = button;
  return (
    <>
      <div className="modal-box">
        <div className="modal-box__title">
          <img className="close-icon" src={closeIcon} alt="#" onClick={onClose} />
          分期设置
        </div>
        <div className="modal-box__content">
          <div className="stage-status">
            <div className="label">{statusTitle}</div>
            <div className="value">{status}</div>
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
              {icon && <img src={icon} alt="" />}
              <div dangerouslySetInnerHTML={{ __html: defaultSelect ? defaultTips : tips }} />
            </div>
            {!defaultSelect && (
              <div className="recommend-btn" onClick={tryClick}>
                {buttonDesc}
              </div>
            )}
          </div>
        </div>
        <div className="tip">
          {bottomTips}
          <br />
          {hundredYuanFeePerDayDesc}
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
