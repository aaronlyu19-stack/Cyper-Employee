import './style.less';

import React, { useEffect, useState } from 'react';

import { EVENT_TYPE } from '@/constant';
import Dialog from '@/pages/dcp/components/Dialog';
import backYanIcon from '@/pages/dcp/images/back-yan.png';
import closeIcon from '@/pages/dcp/images/close.png';
import openYanIcon from '@/pages/dcp/images/open-yan.png';
import { copy, jump, useTrack } from '@/utils/index';

import { getNavigationBarInfo } from '../../lib';
import { EVENT_KEY } from './constants';

const _bindDesc = '引导绑卡-落地页';
let firstText = true;
function PopUp(props) {
  const { dataInfo, closePopUp, payChannel, popUpBind, pageName } = props;

  const track = useTrack(pageName);

  const _H = window.screen.height;
  const [popUpH, setPopUpH] = useState();

  getNavigationBarInfo().then((result) => {
    const { statusBarHeight, navigationBarHeight } = result;
    // px 和 vh 混用在微信中展示有问题，统一改成vh单位
    const _popUpH =
      ((_H -
        (Number(statusBarHeight) + Number(navigationBarHeight)) / 2 -
        230) /
        _H) *
      100;
    setPopUpH(_popUpH);
  });

  let unencryptedCardNo = '';
  let lencryptedCardNo = '';
  const courseImg =
    payChannel === 'WECHAT'
      ? dataInfo.weChatBindPictureUrl
      : dataInfo.aliPayBindPictureUrl;
  if (dataInfo.mainCardBindInfo.cardNo) {
    // unencryptedCardNo = dataInfo.cardNo.replace(/(.{4})/g, '$1&nbsp;');
    unencryptedCardNo = dataInfo.mainCardBindInfo.cardNo;
    lencryptedCardNo = dataInfo.mainCardBindInfo.cardNo.replace(
      /^(.{4})(?:\d+)(.{3})$/,
      '$1 **** **** $2',
    );
  }
  const [btnData, setBtnData] = useState();
  const [cardShow, setCardShow] = useState(false);

  const [closeDialog, setCloseDialog] = useState(false);
  const [dialogInfo, setDialogInfo] = useState();
  let bindCardTipPupop = '';

  if (
    dataInfo.bindCardTipPupop &&
    Object.keys(dataInfo.bindCardTipPupop).length > 0
  ) {
    bindCardTipPupop = dataInfo.bindCardTipPupop;
  }

  const toggleEyeStatus = () => {
    track({
      behaviorName: `${_bindDesc}_${cardShow ? '隐藏卡号' : '显示卡号'}_点击`,
      eventKey: EVENT_KEY.CARDNO_CHANGE_CLICK,
      eventType: EVENT_TYPE.CLICK,
    });
    setCardShow(!cardShow);
  };
  const copyCard = () => {
    track({
      behaviorName: `${_bindDesc}_复制卡号_点击`,
      eventKey: EVENT_KEY.CARDNO_COPY_CLICK,
      eventType: EVENT_TYPE.CLICK,
    });

    copy(dataInfo.mainCardBindInfo.cardNo, '卡号已复制');
  };
  const openUrl = () => {
    track({
      behaviorName: `${_bindDesc}_${dataInfo.mainCardBindInfo.jumpName}_点击`,
      eventKey: EVENT_KEY.UPDATE_INFO_CLICK,
      eventType: EVENT_TYPE.CLICK,
    });
    jump(dataInfo.mainCardBindInfo.jumpUrl, dataInfo.mainCardBindInfo);
  };
  const [isNum, setIsNum] = useState(false);
  const jumpUrl = () => {
    if (isNum) return false;
    setIsNum(true);

    track({
      behaviorName: `${_bindDesc}_${btnData.text}_点击`,
      eventKey: EVENT_KEY.BIND_INFO_CLICK,
      eventType: EVENT_TYPE.CLICK,
    });
    if (
      firstText &&
      bindCardTipPupop &&
      Object.keys(bindCardTipPupop).length > 0
    ) {
      setDialogInfo({
        title: bindCardTipPupop.title,
        content: bindCardTipPupop.message,
        subContent: '',
        closeData: {
          isClose: false,
          onClose: () => {
            setCloseDialog(false);
            document.documentElement.style.overflow = 'scroll';
          },
        },
        buttonData: [
          {
            buttonName: bindCardTipPupop.negativeInfo.text,
            url: '',
            callBack: () => {
              // setCloseDialog(false);
              // document.documentElement.style.overflow = 'scroll';
              firstText = false;
              onBindPay(1);
            },
          },
          {
            buttonName: bindCardTipPupop.positiveInfo.text,
            url: '',
            isCountDown: bindCardTipPupop.needCountDown
              ? bindCardTipPupop.countDownTimes
              : false,
            callBack: () => {
              onBindPay();
              // setCloseDialog(false);
              // document.documentElement.style.overflow = 'scroll';
              // if (btnData.bindPay) {
              //   popUpBind(btnData);
              // } else {
              //   jump(btnData.url);
              // }
            },
          },
        ],
      });
      setCloseDialog(true);
    } else if (btnData.bindPay) {
      popUpBind(btnData);
    } else {
      jump(btnData.url);
    }

    setTimeout(() => {
      setIsNum(false);
    }, 1000);
  };

  const onBindPay = (type) => {
    setCloseDialog(false);
    document.documentElement.style.overflow = 'scroll';
    if (btnData.bindPay) {
      popUpBind(btnData, type);
    } else {
      jump(btnData.url);
    }
  };

  const onClosePopup = () => {
    track({
      behaviorName: `${_bindDesc}_退出_点击`,
      eventKey: EVENT_KEY.BACK_CLICK,
      eventType: EVENT_TYPE.CLICK,
    });
    closePopUp(EVENT_KEY, EVENT_TYPE);
  };

  useEffect(() => {
    track({
      behaviorName: `${_bindDesc}_⻚⾯曝光`,
      eventKey: EVENT_KEY.PAGE_EXPLOSURE,
      eventType: EVENT_TYPE.EXPLOSURE,
    });
    if (payChannel) {
      track({
        behaviorName: `${_bindDesc}_${
          payChannel === 'WECHAT' ? '微信教程' : '⽀付宝教程'
        }_曝光`,
        eventKey: EVENT_KEY.BIND_INFO_EXPLOSURE,
        eventType: EVENT_TYPE.EXPLOSURE,
      });
    }
  }, []);

  useEffect(() => {
    if (dataInfo.jumpThirdButton.leftButton) {
      if (dataInfo.jumpThirdButton.leftButton.payChannel === payChannel) {
        setBtnData(dataInfo.jumpThirdButton.leftButton);
      }
    }
    if (dataInfo.jumpThirdButton.rightButton) {
      if (dataInfo.jumpThirdButton.rightButton.payChannel === payChannel) {
        setBtnData(dataInfo.jumpThirdButton.rightButton);
      }
    }
  }, [dataInfo]);

  return (
    <>
      {dataInfo && (
        <div className="fixed-popup">
          <div className="popup-box">
            <h3>
              {payChannel === 'WECHAT' ? '绑定到微信' : '绑定到支付宝'}{' '}
              <img src={closeIcon} onClick={onClosePopup} />
            </h3>
            <div className="popup-img-box" style={{ maxHeight: `${popUpH}vh` }}>
              <ul>
                <li>
                  <em>银行卡卡号：</em>{' '}
                  <div className="popup-card-box">
                    <i
                      dangerouslySetInnerHTML={{
                        __html: cardShow ? unencryptedCardNo : lencryptedCardNo,
                      }}
                    />{' '}
                    {cardShow ? (
                      <img src={backYanIcon} onClick={toggleEyeStatus} />
                    ) : (
                      <img src={openYanIcon} onClick={toggleEyeStatus} />
                    )}
                  </div>
                  <span onClick={copyCard}>复制卡号</span>
                </li>
                <li>
                  <em>预留手机号：{dataInfo.mainCardBindInfo.mobile}</em>
                </li>
                <li className="li-text">
                  {/* <i onClick={openUrl}>{dataInfo.mainCardBindInfo.jumpName}</i> */}
                  手机号不用了，<i onClick={openUrl}>点击更新预留信息</i>
                </li>
              </ul>
              <div className="hui-line" />
              <p className="p-title">绑定教程</p>
              <img src={courseImg} width="100%" />
            </div>
            {btnData && (
              <div className="open-box">
                <button type="button" onClick={jumpUrl}>
                  {btnData.text}
                </button>
              </div>
            )}
          </div>
          {closeDialog && firstText && (
            <Dialog dialogInfo={dialogInfo} bindPay={onBindPay} />
          )}
        </div>
      )}
    </>
  );
}

export default PopUp;
