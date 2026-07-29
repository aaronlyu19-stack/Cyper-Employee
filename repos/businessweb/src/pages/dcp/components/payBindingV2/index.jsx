import device from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import React, { useContext, useEffect, useState } from 'react';

import { MessageBox } from '@/components';
import upIcon from '@/pages/dcp/images/up-icon.png';
import Context from '@/pages/dcp/lib/Context';
import { nextStep } from '@/pages/dcp/lib/nextStep';
import { jump, showToast, useTrack } from '@/utils/index';

import PopUpV2 from '../popUpV2';
import Api from './services';
import styles from './style.less';

function PayBinding(props) {
  const { dataInfo = {}, bindBtn, bindType, eventKey, eventType } = props;
  const { isTitle } = dataInfo;
  const { isMark } = dataInfo;
  const leftBtn = dataInfo.buttonData && dataInfo.buttonData.leftButton;
  const rightBtn = dataInfo.buttonData && dataInfo.buttonData.rightButton;

  const ctx = useContext(Context);
  const pageName = props.pageName || ctx.pageName || '';
  const track = useTrack(pageName);

  const [isPopUp, setIsPopUp] = useState(false);
  const [popUpData, setPopUpData] = useState();
  const [payChannel, setPayChannel] = useState();

  const [modalData, setModalData] = useState(false);
  const [modalDataConfig, setModalDataConfig] = useState();

  const urlData = ShuheAPI.allParams()?.sh_bizParams || ShuheAPI.getUrlParams();
  const { openAcctChannel } = urlData;
  const { openAcctScene } = urlData;

  const [bindPayStatus, setPayStatus] = useState();
  const [bindPayData, setPayData] = useState();

  const popUpBind = (obj, type) => {
    getData(obj, type);
  };

  /**
   * 按钮请求方法
   * obj 传参对象
   * type 事件类型 == 1 不再提示
   */
  const getData = (obj, type) => {
    const params = {
      payChannel: obj.payChannel,
      scene: obj.scene,
      cardNo: obj.cardNo,
    };
    Api.getPayButton(params)
      .then((res) => {
        const resData = res.data;
        setPayChannel(res.data.payChannel);
        const bindPayStep = resData.bindStep;
        const { resultType } = res.data;
        if (bindPayStep) {
          if (bindPayStep === 'BIND_ONEKEY') {
            let baseUrl = 'huanbei://enjoyPayHomeNew?__popToRoot=1';
            // 在微信小程序环境时，支付宝一键绑卡时传给百信H5的回跳地址为dcp首页
            if (device?.weWebview && resData?.payChannel === 'ALIPAY') {
              const dcpHomeUrl = location.origin + location.pathname;
              const miniprogramUrl = `pages/webview/index?url=${dcpHomeUrl}`;
              const encodeUrl = encodeURIComponent(miniprogramUrl);
              baseUrl = `https://c.lattebank.com/miscweb/taroweb-transition?pageLink=${encodeUrl}`;
            }
            const _params = {
              payChannel: resData.payChannel,
              clBankUrl: baseUrl,
            };
            Api.oneClickBind(_params)
              .then((binRes) => {
                if (
                  resData.payChannel === leftBtn.payChannel &&
                  leftBtn.bindThirdPayDialog
                ) {
                  setPayData(leftBtn.bindThirdPayDialog);
                }
                if (
                  resData.payChannel === rightBtn.payChannel &&
                  rightBtn.bindThirdPayDialog
                ) {
                  setPayData(rightBtn.bindThirdPayDialog);
                }
                setPayStatus(true);
                const openBackUrl = binRes.data.backUrl;
                if (openBackUrl.includes('http')) {
                  // 调用客户端中间页打开外部链接
                  const param = {
                    relativeUrl: openBackUrl,
                  };
                  // 若环境为微信小程序，则不调用客户端中间页直接打开H5链接，但是用户无法从H5直接返回DCP首页
                  if (device?.weWebview) {
                    jump(openBackUrl);
                  } else {
                    ShuheAPI.openModule({
                      name: 'loanOpenExAccount',
                      params: param,
                      options: {},
                      callback: (resp) => {
                        return resp;
                      },
                    });
                  }
                } else {
                  jump(openBackUrl);
                }
                if (type === 1) {
                  setNoTip();
                }
              })
              .catch((err) => {
                showToast(err.message);
              });
          }
          if (bindPayStep === 'BIND_JUMP_THIRD') {
            if (
              resData.payChannel === leftBtn.payChannel &&
              leftBtn.bindThirdPayDialog
            ) {
              resDialog(leftBtn.bindThirdPayDialog);
            }
            if (
              resData.payChannel === rightBtn.payChannel &&
              rightBtn.bindThirdPayDialog
            ) {
              resDialog(rightBtn.bindThirdPayDialog);
            }
            jump(resData.jumpUrl, resData);
          }
          if (bindPayStep === 'BIND_QUERY') {
            Api.bindQuery({
              ...urlData,
              payChannel: resData.payChannel,
              scene: obj.scene,
            })
              .then((res) => {
                setPopUpData(res.data);
                setIsPopUp(true);
                document.documentElement.style.overflow = 'hidden';
              })
              .catch((err) => {
                showToast(err.message);
              });
          }
          if (bindPayStep === 'OPEN_ACCOUNT') {
            resDialog(resData.dialog, 'OPEN_ACCOUNT');
            // 数据待调试，
          }
          return false;
        }
        if (resultType) {
          if (resultType === 'DIALOG') {
            resDialog(resData.dialog, 'DIALOG');
            // 数据待调试
          }
          if (resultType === 'TOAST') {
            showToast(resData.toastMessage);
            setTimeout(() => {
              jump(resData.jumpUrl, resData);
            }, 2000);
          }
          if (resultType === 'JUMP') {
            jump(resData.jumpUrl, resData);
          }
          return false;
        }
        if (resData.jumpUrl) {
          jump(resData.jumpUrl, resData);
        }
      })
      .catch((err) => {
        showToast(err.message);
      });
  };
  const jumpLink = (obj) => {
    if (obj.disabled) return false;

    if (eventKey && eventType) {
      track({
        behaviorName: `${obj.text}_点击`,
        eventKey: eventKey.BOTTOM_BIND_BUTTON_CLICK,
        eventType: eventType.CLICK,
      });
    }

    if (
      dataInfo instanceof Object &&
      Object.prototype.hasOwnProperty.call(dataInfo, 'useNewProcess')
    ) {
      if (!dataInfo.useNewProcess) {
        if (device?.weWebview) {
          bindPayFun(obj);
        } else {
          jump(obj.url);
        }
      } else {
        bindPayFun(obj);
      }
    } else {
      bindPayFun(obj);
    }
  };
  const bindPayFun = (obj) => {
    if (obj.bindPay) {
      getData(obj);
    } else {
      jump(obj.url);
    }
  };

  const setNoTip = () => {
    Api.noTip({ pupUpType: 'BIND_CRAD' }).then((res) => {});
  };

  const closePopUp = (key, type) => {
    if (bindPayStatus) {
      onPayPopupClose(key, type);
      return false;
    }
    setIsPopUp(false);
    document.documentElement.style.overflow = 'scroll';
  };

  const onPayPopupClose = (key, type) => {
    resDialog(bindPayData, '', key, type);
  };

  const resDialog = (_b, type, trackEventKey, trackEventType) => {
    if (!_b) return;
    const _backConfig = {
      position: 'center',
      visible: modalData,
      modalName: `绑卡按钮弹框`,
      title: _b.title,
      content: _b.message,
      btnList: [],
    };
    if (_b.negativeInfo) {
      const _leftBtn = {
        type: 'default',
        text: _b.negativeInfo.text,
        onClick: () => {
          if (trackEventKey && trackEventType) {
            track({
              behaviorName: `绑定结果回收弹窗_${_b.negativeInfo.text}_点击`,
              eventKey: trackEventKey.BIND_PAY_POPUP_CLICK,
              eventType: trackEventType.CLICK,
            });
          }

          setModalData(false);
          setPayStatus(false);
          if (type == 'OPEN_ACCOUNT') {
            preOpen();
          } else if (_b.negativeInfo.url) {
            // 微信小程序中不带额外参数，直接使用链接中带有的query参数，防止因参数过长nginx网关拒绝
            if (device.weWebview) {
              jump(_b.negativeInfo.url);
            } else {
              jump(_b.negativeInfo.url, dataInfo);
            }
          }
        },
      };
      _backConfig.btnList.push(_leftBtn);
    }
    if (_b.positiveInfo) {
      const _rightBtn = {
        type: 'primary',
        text: _b.positiveInfo.text,
        onClick: () => {
          if (trackEventKey && trackEventType) {
            track({
              behaviorName: `绑定结果回收弹窗_${_b.positiveInfo.text}_点击`,
              eventKey: trackEventKey.BIND_PAY_POPUP_CLICK,
              eventType: trackEventType.CLICK,
            });
          }
          setModalData(false);
          setPayStatus(false);
          if (type === 'OPEN_ACCOUNT') {
            preOpen();
          } else if (_b.positiveInfo.url) {
            // 微信小程序中不带额外参数，直接使用链接中带有的query参数，防止因参数过长nginx网关拒绝
            if (device.weWebview) {
              jump(_b.positiveInfo.url);
            } else {
              jump(_b.positiveInfo.url, dataInfo);
            }
          }
        },
      };
      _backConfig.btnList.push(_rightBtn);
    }

    setModalDataConfig(_backConfig);
    setModalData(true);

    if (trackEventKey && trackEventType) {
      track({
        behaviorName: `绑定结果回收弹窗_曝光`,
        eventKey: trackEventKey.BIND_PAY_POPUP_EXPLOSURE,
        eventType: trackEventType.CLICK,
      });
    }
  };
  const preOpen = () => {
    const params = {
      stepName: 'ACCOUNT_OPEN_GUIDE',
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

  useEffect(() => {
    const currentBox = document.getElementById('payBindingBox');
    const parentBox = currentBox.parentNode;
    const currentBoxH = currentBox.clientHeight;
    parentBox.style.paddingBottom = `${currentBoxH - 30}px`;
  }, []);
  useEffect(() => {
    if (bindBtn) {
      let info = '';
      if (bindType == 1) {
        info = dataInfo.buttonData.leftButton;
      }
      if (bindType == 2) {
        info = dataInfo.buttonData.rightButton;
      }
      getData(info, 1);
    }
  }, [bindBtn]);

  const checkIfShowZFB = (btnObj) => {
    // 微信环境无法打开支付宝，将支付宝入口去除
    const isWeChat = device.wechat;
    return isWeChat ? !((btnObj || {}).text || '').includes('支付宝') : true;
  };

  return (
    <>
      {dataInfo && (
        <>
          <div className={styles.payBindingBox} id="payBindingBox">
            {isTitle && (
              <div className={styles.payText}>
                绑定成功即可获得 <span>{isTitle}</span> <img src={upIcon} />
              </div>
            )}
            <div className={styles.payBtn}>
              {leftBtn && checkIfShowZFB(leftBtn) && (
                <span
                  className={
                    leftBtn.disabled ? `${styles.wxBtn} opacity5` : styles.wxBtn
                  }
                  onClick={() => {
                    jumpLink(leftBtn);
                  }}
                >
                  <img src={leftBtn.iconUrl} />
                  {leftBtn.text}
                </span>
              )}
              {rightBtn && checkIfShowZFB(rightBtn) && (
                <span
                  className={
                    rightBtn.disabled
                      ? `${styles.zfbBtn} opacity5`
                      : styles.zfbBtn
                  }
                  onClick={() => {
                    jumpLink(rightBtn);
                  }}
                >
                  <img src={rightBtn.iconUrl} />
                  {rightBtn.text}
                  {isMark && (
                    <em>
                      {isMark}
                      <i />
                    </em>
                  )}
                </span>
              )}
            </div>
          </div>
          {isPopUp && (
            <PopUpV2
              dataInfo={popUpData}
              closePopUp={closePopUp}
              payChannel={payChannel}
              pageName={pageName}
              popUpBind={popUpBind}
            />
          )}
          {modalData && (
            <MessageBox {...{ ...modalDataConfig, visible: modalData }} />
          )}
        </>
      )}
    </>
  );
}

export default PayBinding;
