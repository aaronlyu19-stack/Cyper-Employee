import './styles.less';

import ShuheAPI from '@shuhejs/shuheapi';
import { parseUrl } from '@shuhejs/utils';
import React, { useContext, useEffect, useState } from 'react';

import { Subscript } from '@/components';
import Dialog from '@/components/Dialog';
import { beginBusinessFlow, trackWithPageName } from '@/lib';
import { EVENT_KEY } from '@/pages/dcp/dcphome/constants';
import {
  getConfirmPageData,
  getStageDetais,
  setMemory,
  updateTradeStage,
} from '@/pages/dcp/dcphome/services';
import Context from '@/pages/dcp/lib/Context';
import { getUrlQueries, showToast } from '@/utils/index';

import { ModalSettle } from '../../../../../components';
import { StageModal } from '../../components'; // eslint-disable-line

const TypeList = ({ dataSource = {} }) => {
  const { p_o } = ShuheAPI.allParams();
  const { jumpAndTrack, popList = {}, updatePopList } = useContext(Context);
  const [typeList, setTypeList] = useState([]);
  const [modalShow, setModalShow] = useState(false);
  const [stageInfo, setStageInfo] = useState({});
  const [cornerVisible, setCornerVisible] = useState(false);
  const [dialogVisible, setDialogVisible] = useState(false);
  const [dialogInfo, setDialogInfo] = useState({});
  const [jumpParams, setJumpParams] = useState({});
  const [modalSettleVisible, setModalSettleVisible] = useState(false);
  const [modalSettleConfig, setModalSettleConfig] = useState({});

  const stageClickEventKey = EVENT_KEY.FINANCIAL_CARD_STAGE_CLICK;
  const myBillClickEventKey = EVENT_KEY.FINANCIAL_CARD_MY_BILL_CLICK;
  const fastRepayClickEventKey = EVENT_KEY.FINANCIAL_CARD_FAST_REPAY_CLICK;
  const couponClickEventKey = EVENT_KEY.FINANCIAL_CARD_COUPON_CLICK;

  useEffect(() => {
    const {
      stageButton,
      stageContent = '',
      myBillButton,
      myBillContent = '',
      fastRepayButton,
      fastRepayAmount = '',
      iconDesc,
      couponButton,
      couponContent = '',
      couponCount,
    } = dataSource;
    const curTypeList = [];

    stageButton &&
      curTypeList.push({
        ...stageButton,
        content: stageContent,
        trackName: '分期设置',
        eventKey: stageClickEventKey,
      });
    myBillButton &&
      curTypeList.push({
        ...myBillButton,
        content: myBillContent,
        trackName: '我的账单',
        eventKey: myBillClickEventKey,
      });
    fastRepayButton &&
      curTypeList.push({
        ...fastRepayButton,
        buttonDesc: fastRepayButton.buttonDescH5,
        content: fastRepayAmount,
        trackName: '快速还款',
        type: 'fastRepay',
        eventKey: fastRepayClickEventKey,
        subScript: iconDesc,
      });
    couponButton &&
      curTypeList.push({
        ...couponButton,
        content: couponContent,
        trackName: '优惠券',
        eventKry: couponClickEventKey,
      });
    setTypeList(curTypeList);
    setCornerVisible(couponCount > 0);
  }, [dataSource]);

  useEffect(() => {
    if (Object.keys(stageInfo).length > 0) {
      updatePopList(popList, { stagePop: true });
    }
  }, [stageInfo]);

  useEffect(() => {
    setModalShow(popList.stagePop);
  }, [popList.stagePop]);

  const toggleModal = (val) => {
    updatePopList(popList, val);
  };

  const getStageModalInfo = () => {
    getStageDetais({ fromH5: true }, { showLoading: true })
      .then(({ data = {} }) => {
        setStageInfo(data);
        toggleModal({ stagePop: true });
      })
      .catch(({ message }) => {
        showToast(message || '系统忙不过来了，请稍后重试');
      });
  };

  const onClick = (itemData) => {
    const { url, disable, trackName, eventKey, type } = itemData;

    if (disable) return;
    if (!url) {
      getStageModalInfo();
      return false;
    }

    const { billtype } = getUrlQueries(url);

    // 处理提前还款审核弹窗
    const handleEarlySettleAudit = ({ popInfo = {} }) => {
      const {
        backgroundImageUrl = '',
        message = '',
        orderDesc = '',
        title = '',
        positiveInfo,
        negativeInfo,
      } = popInfo;
      const buttons = [];

      const onBtnClick = () => setModalSettleVisible(false);
      [negativeInfo, positiveInfo].forEach((itm) => {
        if (itm) {
          const { text, action } = itm || {};
          buttons.push({
            name: text,
            onClick: () => onBtnClick(text, action),
          });
        }
      });
      const config = {
        bgUrl: backgroundImageUrl,
        title,
        content: message,
        desc: orderDesc,
        buttons,
      };
      setModalSettleVisible(true);
      setModalSettleConfig(config);
    };

    if (type === 'fastRepay' && billtype) {
      // 账单不会有billtype, 还款确认页会进这个逻辑
      getConfirmPageData({ type: billtype })
        .then(({ data = {} }) => {
          const { confirmInfo } = data;
          console.log('fastRepayData', data);
          if (data.showDialog) {
            handleEarlySettleAudit(data);
          } else {
            const newData = JSON.stringify(data);
            setMemory({ key: newData }).then(({ data: res }) => {
              trackWithPageName({
                pageTitle: '还享花主页快速还款设置缓存成功',
                pageData: newData,
              });
              const { key } = res;
              let urlToConfirm = url;
              if (url.indexOf('http') > -1) {
                urlToConfirm = `huanbei://wm?relativeUrl=${encodeURIComponent(
                  url,
                )}&confirmKey=${key}`;
              } else {
                const { queryObj: tmpQueryObj, url: tmpUrl } = parseUrl(url);
                const { url: resUrl } = parseUrl(tmpUrl, {
                  confirmKey: key,
                  ...tmpQueryObj,
                });
                urlToConfirm = resUrl;
              }
              // 若有提前还款的信息则弹出拦截弹窗
              if (confirmInfo) {
                setJumpParams({
                  url: urlToConfirm,
                  options: { beginFlow: true },
                });
                setDialogInfo(confirmInfo);
                setDialogVisible(true);
                return;
              }
              beginBusinessFlow({
                url: urlToConfirm,
                options: { beginFlow: true },
              });
            });
          }
        })
        .catch(({ message }) => {
          showToast(message || '系统忙不过来了，请稍后重试');
        });
      return false;
    } else {
      console.log('jumpAndTrack:', url, ' EventKey:', eventKey);
      jumpAndTrack(url, trackName, eventKey);
      return false;
    }
  };

  const updateStage = (stage) => {
    updateTradeStage({ stage })
      .then(({ data = {} }) => {
        const newStage = data.stageContent;
        const newTypeList = typeList;
        newTypeList[0].content = newStage;
        setTypeList(newTypeList);
      })
      .catch(({ message }) => {
        showToast(message || '系统忙不过来了，请稍后重试');
      })
      .finally(() => {
        toggleModal({ confirmPop: false, stagePop: false });
      });
  };

  const modalConfig = {
    ...stageInfo,
    position: 'bottom',
    visible: modalShow,
    onOk: (stage) => updateStage(stage),
    onCancel: () => toggleModal({ stagePop: false }),
    btnText: '确定',
  };

  const itemNum = typeList.length > 0 ? typeList.length : 4;
  const itemWidthPoint = 1 / itemNum;
  const itemWidth = itemWidthPoint * 100;
  return (
    <>
      <div
        className="type-list-wrapper"
        style={
          cornerVisible && dataSource.couponTag ? { paddingTop: '6px' } : {}
        }
      >
        {typeList.map((itm, index) => (
          <div
            className="type-list-item"
            key={index}
            style={{ width: `${itemWidth}%` }}
            onClick={() => onClick(itm)}
          >
            {itm.buttonDesc && (
              <div
                className="title"
                dangerouslySetInnerHTML={{ __html: itm.buttonDesc }}
              />
            )}
            {itm.subScript && <Subscript dataSource={itm.subScript} />}
            <div
              className="sub-title"
              dangerouslySetInnerHTML={{ __html: itm.content }}
            />
            {cornerVisible &&
              itm.buttonDesc === '优惠券' &&
              dataSource.couponTag && (
                <div
                  className="corner"
                  style={p_o === 'a' ? { paddingTop: '2px' } : {}}
                >
                  <div className="text">{dataSource.couponTag}</div>
                </div>
              )}
          </div>
        ))}
      </div>
      {modalShow && <StageModal {...modalConfig} />}
      {dialogVisible && (
        <Dialog
          visible={dialogVisible}
          dialogClassName="modalContainer"
          dialogWrapClassName="modalWrap"
        >
          <div className="message-box-modal">
            <div className="message-box-modal__title">{dialogInfo.title}</div>
            <div className="message-box-modal__content">
              {dialogInfo.message}
            </div>
            <div className="message-box-modal__btn-area">
              <button
                type="button"
                className="btn default"
                onClick={() => {
                  console.log('jumpParams', jumpParams);
                  beginBusinessFlow(jumpParams);
                  setDialogVisible(false);
                }}
              >
                继续还款
              </button>
              <button
                type="button"
                className="btn primary"
                onClick={() => setDialogVisible(false)}
              >
                再想想
              </button>
            </div>
          </div>
        </Dialog>
      )}
      <ModalSettle visible={modalSettleVisible} {...modalSettleConfig} />
    </>
  );
};

export default TypeList;
