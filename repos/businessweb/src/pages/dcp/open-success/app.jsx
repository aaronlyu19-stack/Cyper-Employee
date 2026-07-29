import device from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import React, { useEffect, useState } from 'react';

import { NavigationBar } from '@/components';
import { EVENT_TYPE } from '@/constant';
import Dialog from '@/pages/dcp/components/Dialog';
import PayBinding from '@/pages/dcp/components/payBinding';
import closeIcon from '@/pages/dcp/images/close.png';
import openAccount2 from '@/pages/dcp/images/open-account-2.png';
import openAccount3 from '@/pages/dcp/images/open-account-3.png';
import openAccount4 from '@/pages/dcp/images/open-account-4.png';
import { copy, jump, jumpHome, showToast, useTrack } from '@/utils/index';

import EVENT_KEY from './constants/eventKey';
import Api from './services';

const App = () => {
  const PAGE_NAME = '还享花-开户-结果页_开户成功_H5';
  const track = useTrack(PAGE_NAME);

  const urlData = ShuheAPI.allParams()?.sh_bizParams || ShuheAPI.getUrlParams();
  const _payChannel = urlData.payChannel;
  // const { openAcctChannel } = urlData;
  // const { openAcctScene } = urlData;

  const [dataInfo, setDataInfo] = useState({});

  const [closeDialog, setCloseDialog] = useState(false);
  const [dialogInfo, setDialogInfo] = useState();

  const [isShow, setIsShow] = useState(false);

  const [dataObj, setDataObj] = useState({});
  const [cardShow, setCardShow] = useState(false);
  const [closeSuccessOpenPopUp, setCloseSuccessOpenPopUp] = useState(false);
  const [successOpenPopUpInfo, setSuccessOpenPopUpInfo] = useState();
  const [bindBtn, setBindBtn] = useState(false);
  const [bindType, setBindType] = useState();

  const card = dataObj.mainCardInfo || {};
  const imgUrl = dataObj.middleResourceNichePicUrl || '';
  let firstText = true;

  let availableArr = '';
  let unencryptedCardNo = '';
  let lencryptedCardNo = '';
  if (card.availableStr) {
    availableArr = card.availableStr.split('.');
  }
  if (card.cardNo) {
    unencryptedCardNo = card.cardNo.replace(/(.{4})/g, '$1&nbsp;');
    lencryptedCardNo = card.cardNo.replace(
      /^(.{4})(?:\d+)(.{3})$/,
      '$1 **** **** $2',
    );
  }

  const getData = () => {
    Api.getOpenSuccess({ payChannel: _payChannel })
      .then((res) => {
        setDataObj(res.data);
        const _data = {
          isTitle: res.data.jumpThirdButton.bottomTipMark,
          isMark: res.data.jumpThirdButton.bottomBtnMark,
          buttonData: res.data.jumpThirdButton,
        };
        setDataInfo(_data);
        if (res.data.successOpenPopUpInfo) {
          setSuccessOpenPopUpInfo(res.data.successOpenPopUpInfo);
          setCloseSuccessOpenPopUp(true);
          document.documentElement.style.position = 'fixed';
          track({
            behaviorName: '开户成功弹窗_曝光',
            eventKey: EVENT_KEY.SUCCESS_TAN_EXPLOSURE,
            eventType: EVENT_TYPE.EXPLOSURE,
          });
        }
        setIsShow(true);
      })
      .catch((err) => {
        showToast(err.message);
      });
  };

  const toggleEyeStatus = () => {
    const trackName = cardShow ? '隐藏卡号_点击' : '显示卡号_点击';
    track({
      behaviorName: trackName,
      eventKey: EVENT_KEY.CARD_SHOW_HIDE,
      eventType: EVENT_TYPE.CLICK,
    });
    setCardShow(!cardShow);
  };
  const copyCard = () => {
    track({
      behaviorName: '复制卡号_点击',
      eventKey: EVENT_KEY.COPY_CARD_CLICK,
      eventType: EVENT_TYPE.CLICK,
    });
    copy(card.cardNo, '卡号已复制');
  };
  const toast = (obj, type) => {
    setBindType(type);
    track({
      behaviorName: `开户成功弹窗_${obj.text}_点击`,
      eventKey: EVENT_KEY.SUCCESS_TANBTN_EXPLOSURE,
      eventType: EVENT_TYPE.CLICK,
    });
    if (
      firstText &&
      dataObj.bindCardTipPupop &&
      Object.keys(dataObj.bindCardTipPupop).length > 0
    ) {
      setCloseSuccessOpenPopUp(false);
      document.documentElement.style.position = '';
      setDialogInfo({
        title: dataObj.bindCardTipPupop.title,
        content: dataObj.bindCardTipPupop.message,
        subContent: '',
        closeData: {
          isClose: false,
          onClose: () => {
            closeClick();
          },
        },
        buttonData: [
          {
            buttonName: dataObj.bindCardTipPupop.negativeInfo.text,
            url: '',
            callBack: () => {
              setCloseDialog(false);
              document.documentElement.style.position = '';
              firstText = false;
              setBindBtn(true);
            },
          },
          {
            buttonName: dataObj.bindCardTipPupop.positiveInfo.text,
            url: '',
            isCountDown: dataObj.bindCardTipPupop.needCountDown
              ? dataObj.bindCardTipPupop.countDownTimes
              : false,
            callBack: () => {
              setCloseDialog(false);
              document.documentElement.style.position = '';
              setBindBtn(true);
            },
          },
        ],
      });
      setCloseDialog(true);
      document.documentElement.style.position = 'fixed';
    } else {
      setBindBtn(true);
    }
    setCloseSuccessOpenPopUp(false);
  };
  const bindPay = () => {
    setBindBtn(true);
  };
  const closeFun = () => {
    track({
      behaviorName: '开户成功弹窗_关闭点击',
      eventKey: EVENT_KEY.CLOSE_CLICK,
      eventType: EVENT_TYPE.CLICK,
    });
    setCloseSuccessOpenPopUp(false);
    document.documentElement.style.position = '';
  };
  const closeClick = () => {
    setCloseDialog(false);
    document.documentElement.style.position = '';
  };

  useEffect(() => {
    if (device.weWebview) {
      // 在微信小程序webview环境下设置导航栏title
      // 微信小程序会读取document.title作为导航栏标题
      document.title = '还享花';
    }
    track({
      behaviorName: `⻚⾯曝光`,
      eventKey: EVENT_KEY.PAGE_EXPLOSURE,
      eventType: EVENT_TYPE.EXPLOSURE,
    });
    getData();
    ShuheAPI.updateNavigationBar({
      title: '还享花',
    });
  }, []);
  const onBackClick = () => {
    ShuheAPI.interceptPageClose(true);
    track({
      behaviorName: '退出_点击',
      eventKey: EVENT_KEY.OPEN_SUCCESS_BACK,
      eventType: EVENT_TYPE.CLICK,
    });
    ShuheAPI.interceptPageClose(false);
    jumpHome();
  };
  const onlineConsult = () => {
    track({
      behaviorName: '在线客服_点击',
      eventKey: EVENT_KEY.CONSULT_CLICK,
      eventType: EVENT_TYPE.CLICK,
    });
    jump('huanbei://onlineConsult');
  };

  const checkIfShowZFB = (btnObj) => {
    // 微信环境无法打开支付宝，将支付宝入口去除
    const { isWeChat } = ShuheAPI.detectEnv();
    return isWeChat ? !((btnObj || {}).text || '').includes('支付宝') : true;
  };

  return (
    <>
      <div className="open-success">
        {isShow && (
          <>
            {!device.weWebview && (
              <NavigationBar
                showBackIcon
                onBackClick={onBackClick}
                title="还享花"
                menus={[
                  {
                    label: '在线客服',
                    onClick: onlineConsult,
                  },
                ]}
              />
            )}
            <div className="title-box">
              <p className="title-1">额度激活成功</p>
              <p className="title-2">绑定到微信支付宝即可使用额度</p>
            </div>
            <div className="card-box">
              <ul>
                <li className="card-box-title">
                  <img src={openAccount2} /> <em>全场景信用支付</em>{' '}
                  <img src={openAccount3} />
                  <img src={openAccount4} />
                </li>
                <li className="card-box-small">最高可授信额度</li>
                <li className="card-box-price">
                  <i>&yen;</i>
                  <span>
                    {availableArr[0]}
                    {availableArr.length > 1 && <em>.{availableArr[1]}</em>}
                  </span>
                </li>
                <li className="card-box-number">
                  <span
                    dangerouslySetInnerHTML={{
                      __html: cardShow ? unencryptedCardNo : lencryptedCardNo,
                    }}
                  />
                  <i
                    onClick={toggleEyeStatus}
                    className={cardShow ? 'isShow' : ''}
                  />{' '}
                  <button type="button" onClick={copyCard}>
                    复制卡号
                  </button>
                </li>
              </ul>
            </div>
            {imgUrl && (
              <div className="banner-box">
                <img src={imgUrl} />
              </div>
            )}
            {dataInfo && (
              <PayBinding
                dataInfo={dataInfo}
                bindBtn={bindBtn}
                bindType={bindType}
                eventKey={EVENT_KEY}
                eventType={EVENT_TYPE}
                pageName={PAGE_NAME}
              />
            )}
            {successOpenPopUpInfo && closeSuccessOpenPopUp && (
              <div className="success-box">
                <div className="content-box">
                  <h3>
                    {successOpenPopUpInfo.title}
                    <img src={closeIcon} onClick={closeFun} />
                  </h3>
                  <p>{successOpenPopUpInfo.message}</p>
                  <p className="submessage">
                    {successOpenPopUpInfo.subMessage}
                  </p>
                  <div className="btn-box">
                    {successOpenPopUpInfo.negativeInfo &&
                      checkIfShowZFB(successOpenPopUpInfo.negativeInfo) && (
                        <button
                          type="button"
                          onClick={() => {
                            toast(successOpenPopUpInfo.negativeInfo, 1);
                          }}
                        >
                          {successOpenPopUpInfo.negativeInfo.text}
                        </button>
                      )}
                    {successOpenPopUpInfo.positiveInfo &&
                      checkIfShowZFB(successOpenPopUpInfo.positiveInfo) && (
                        <button
                          type="button"
                          onClick={() => {
                            if (
                              successOpenPopUpInfo.positiveInfo.bindPay ===
                              false
                            ) {
                              setCloseSuccessOpenPopUp(false);
                              jump(successOpenPopUpInfo.positiveInfo.url);
                              return;
                            }
                            toast(successOpenPopUpInfo.positiveInfo, 2);
                          }}
                        >
                          {successOpenPopUpInfo.positiveInfo.text}
                        </button>
                      )}
                  </div>
                </div>
              </div>
            )}
            {closeDialog && firstText && (
              <Dialog dialogInfo={dialogInfo} bindPay={bindPay} />
            )}
          </>
        )}
      </div>
    </>
  );
};

export default App;
