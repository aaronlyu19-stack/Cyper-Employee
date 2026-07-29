import './styles.less';

import React, { useContext, useEffect, useRef, useState } from 'react';

import { ModalWrapper } from '@/components';
import { EVENT_TYPE } from '@/constant';
import { trackWithPageName } from '@/lib';
import { EVENT_KEY } from '@/pages/dcp/dcphomeV2/constants';
import Context from '@/pages/dcp/lib/Context';

import { modalCloseIcon, recommendSelectedIcon, tipIcon } from '../imgs';

const Index = ({
  visible,
  stageList = [],
  recommendStage,
  defaultTips,
  tips,
  button = {},
  onOk,
  onCancel,
  onIconClick,
  editStageTips,
  recommendStageDesc,
  recommendStageCornerMark,
  stageFeeExplain,
}) => {
  const prefixCls = 'modalBox';

  const [selectedIdx, setSelectedIdx] = useState(0);
  const [isScrolling, setIsScrolling] = useState(false);
  const virtualDom = useRef(null);

  const { LAYOUTS } = useContext(Context);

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
    if (!visible) return;

    const curIdx = stageList.findIndex(({ stage }) => stage === recommendStage);
    setSelectedIdx(curIdx);
  }, [stageList, visible]);

  const onSubmit = (idx) => {
    const { stage } = stageList[idx] || {};
    onOk && onOk(stage);
  };

  const onClose = () => {
    const content = `${pageTitle}_分期设置半屏弹层_关闭`;
    trackWithPageName({
      content,
      eventType: EVENT_TYPE.CLICK,
      eventKey: EVENT_KEY.STAGE_MODAL_CLOSE_CLICK,
    });
    onCancel();
  };

  const onSelectStage = (index) => {
    const content = `${pageTitle}_分期设置半屏弹层_选择期数`;
    trackWithPageName({
      content,
      eventType: EVENT_TYPE.CLICK,
      eventKey: EVENT_KEY.STAGE_MODAL_STAGE_CLICK,
      eventParams: { botton_nam: stageList[selectedIdx] },
    });
    setSelectedIdx(index);
  };

  const tryClick = () => {
    const content = `${pageTitle}_分期设置半屏弹层_试一试`;
    trackWithPageName({
      content,
      eventType: EVENT_TYPE.CLICK,
      eventKey: EVENT_KEY.STAGE_MODAL_TRY_CLICK,
    });
    const defaultIdx = stageList.findIndex(
      (item) => item.defaultSelect === true,
    );
    onSelectStage(defaultIdx);
  };

  const { bottomTips, defaultSelect } = stageList[selectedIdx] || {};
  const { buttonDesc } = button;

  const renderModalHeader = () => {
    const headerPrefixCls = `${prefixCls}-header`;

    return (
      <div className={headerPrefixCls}>
        <div className={`${headerPrefixCls}__title`}>分期设置</div>
        <img
          className={`${headerPrefixCls}__closeIcon`}
          src={modalCloseIcon}
          alt="#"
          onClick={onClose}
        />
      </div>
    );
  };

  const renderModalContentNoticeBar = (noticeText) => {
    const noticeBarPrefixCls = `${prefixCls}-content__noticeBar`;

    const renderText = isScrolling
      ? `<span>${noticeText}</span><span>${noticeText}</span>`
      : noticeText;

    return (
      <div className={noticeBarPrefixCls}>
        <div className={`${noticeBarPrefixCls}-leftBlock`} />
        <div
          className={`${noticeBarPrefixCls}-text ${
            isScrolling ? ' scroll' : ''
          }`}
          dangerouslySetInnerHTML={{
            __html: renderText,
          }}
        />
        <div className={`${noticeBarPrefixCls}-virtualDom`} ref={virtualDom}>
          {noticeText}
        </div>
        <div className={`${noticeBarPrefixCls}-rightBlock`} />
      </div>
    );
  };

  const renderModalContentStageItm = (stageItm, idx) => {
    const stageItmPrefixCls = `${prefixCls}-content__stageMethod-list__itm`;
    const { stage = 1 } = stageItm || {};
    const isRecommendStage = recommendStage === stage;
    const isSelectedStage = selectedIdx === idx;

    const fontStyle = {
      color: '#1D96E5',
    };

    return (
      <div
        key={idx}
        className={`${stageItmPrefixCls}  ${
          isSelectedStage ? `${stageItmPrefixCls}-selected` : ''
        }`}
        onClick={() => onSelectStage(idx)}
      >
        <div className={`${stageItmPrefixCls}-content`}>
          <div
            className={`${stageItmPrefixCls}-content__title`}
            style={isSelectedStage ? fontStyle : {}}
          >{`分${stage}期`}</div>
          {isRecommendStage && (
            <div
              className={`${stageItmPrefixCls}-content__desc`}
              style={isSelectedStage ? fontStyle : {}}
            >
              {recommendStageDesc}
            </div>
          )}
        </div>
        {isRecommendStage && (
          <div className={`${stageItmPrefixCls}-recommendTag`}>
            {recommendStageCornerMark}
          </div>
        )}
        {isRecommendStage && isSelectedStage && (
          <img
            className={`${stageItmPrefixCls}-recommendSelected`}
            src={recommendSelectedIcon}
          />
        )}
      </div>
    );
  };

  const renderModalContent = () => {
    const contentPrefixCls = `${prefixCls}-content`;

    const handleClickOkBtn = () => {
      onSubmit(selectedIdx);
      onClose && onClose();
    };

    const handleInfoIconClick = () => {
      onIconClick &&
        onIconClick({
          message: stageFeeExplain,
        });
    };

    return (
      <div className={contentPrefixCls}>
        {editStageTips && renderModalContentNoticeBar(editStageTips)}
        <div className={`${contentPrefixCls}__stageMethod`}>
          <div className={`${contentPrefixCls}__stageMethod-feePerDayDesc`}>
            <div
              className={`${contentPrefixCls}__stageMethod-feePerDayDesc__text`}
            >
              {bottomTips}
            </div>
            {Boolean(stageFeeExplain) && (
              <img
                className={`${contentPrefixCls}__stageMethod-feePerDayDesc__icon`}
                src={tipIcon}
                onClick={handleInfoIconClick}
              />
            )}
          </div>
          <div className={`${contentPrefixCls}__stageMethod-list`}>
            {stageList.map(renderModalContentStageItm)}
          </div>
        </div>
        <div className={`${contentPrefixCls}-recommendArea`}>
          <div className={`${contentPrefixCls}-recommendArea__desc`}>
            <div
              className={`${contentPrefixCls}-recommendArea__desc__text`}
              dangerouslySetInnerHTML={{
                __html: defaultSelect ? defaultTips : tips,
              }}
            />
          </div>
          {!defaultSelect && (
            <div
              className={`${contentPrefixCls}-recommendArea__btn`}
              onClick={tryClick}
            >
              {buttonDesc}
            </div>
          )}
        </div>
        <div className={`${contentPrefixCls}-bottomArea`}>
          <div
            className={`${contentPrefixCls}-bottomArea__btn`}
            onClick={handleClickOkBtn}
          >
            确定
          </div>
        </div>
      </div>
    );
  };

  useEffect(() => {
    const domClientWidth = document.body.clientWidth;
    const virtualDomClientWidth = virtualDom.current?.clientWidth || 0;
    setIsScrolling(virtualDomClientWidth > domClientWidth);
  }, [editStageTips]);

  return (
    <>
      <div className={prefixCls}>
        {renderModalHeader()}
        {renderModalContent()}
      </div>
    </>
  );
};

export default ModalWrapper(Index);
