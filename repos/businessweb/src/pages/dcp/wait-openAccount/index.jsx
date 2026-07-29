import './style.less';

import device from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import React, { useEffect, useRef, useState } from 'react';

import { NavigationBar } from '@/components';
import { EVENT_TYPE } from '@/constant';
import PayBinding from '@/pages/dcp/components/payBinding';
import { jump, jumpHome, showToast, useTrack } from '@/utils/index';

import Dialog from '../components/Dialog';
import progressImg from '../images/progress.png';
import waitImg from '../images/wait-1.png';
import EVENT_KEY from './constants/eventKey';
import Api from './services';

let threeFun;
const WaitOpenAccount = () => {
  const PAGE_NAME = '还享花-开户-结果页_开户中_H5';
  const track = useTrack(PAGE_NAME);

  const [dataInfo, setDataInfo] = useState();
  const [isBtn, setIsBtn] = useState(1);
  const [stepInfo, setStepInfo] = useState({});
  const [sTime, setSTime] = useState();
  const downSecond = useRef();
  const touch = useRef();

  const tips = (dataInfo && dataInfo.tips) || '';

  const [butObj, setButObj] = useState();

  const [isImg, setIsImg] = useState(false);

  const [isDialog, setIsDialog] = useState(false);
  const [dialogInfo, setDialogInfo] = useState();
  const urlData = ShuheAPI.allParams()?.sh_bizParams || ShuheAPI.getUrlParams();
  const { payChannel } = urlData;
  const { openAcctChannel } = urlData;
  const { openAccountId } = urlData;

  const getData = (type) => {
    const params = {
      payChannel,
      openAcctChannel,
      openAccountId,
    };
    Api.getWait(params)
      .then((res) => {
        if (type) {
          if (res.data.openStatus === 'SUCCESS') {
            clearInterval(threeFun);
            const _url = `huanbei://mPaaS/enjoyPayOpenAccountResultSuccess`;
            // 微信小程序环境中直接带res.data给nextStep参数会导致nginx 414，这里截取必要参数缩短URI
            let jumpParams = {
              payChannel: res?.data?.payChannel,
              openAccountId: res?.data?.openAccountId,
            };
            if (device?.weWebview !== true) {
              jumpParams = res.data;
            }
            jump(_url, jumpParams);
          }
          if (res.data.openStatus === 'FAILURE') {
            clearInterval(threeFun);
            const _url = `huanbei://mPaaS/enjoyPayOpenAccountResultFail`;
            // 微信小程序环境中直接带res.data给nextStep参数会导致nginx 414，这里截取必要参数缩短URI
            let jumpParams = {
              payChannel: res?.data?.payChannel,
              openAccountId: res?.data?.openAccountId,
            };
            if (device?.weWebview !== true) {
              jumpParams = res.data;
            }
            jump(_url, jumpParams);
          }
        } else {
          setDataInfo(res.data);
          dataChange(res.data);
        }
      })
      .catch((err) => {
        showToast(err.message);
      });
  };
  const tabClick = (num) => {
    setIsBtn(num);
    track({
      behaviorName: `${isBtn === 1 ? '微信教程' : '支付宝教程'}_曝光`,
      eventKey: EVENT_KEY.COURSE_EXPLOSURE,
      eventType: EVENT_TYPE.EXPLOSURE,
    });
  };
  const dataChange = (data) => {
    setStepInfo(data.stepInfo);
    downTime(data.stepInfo.countdownTotalTime);
    downTimeApi(data.stepInfo.countdownIntervalTime);
    setButObj({
      isTitle: data.jumpThirdButton.bottomTipMark,
      isMark: data.jumpThirdButton.bottomBtnMark,
      buttonData: data.jumpThirdButton,
    });
    track({
      behaviorName: `${isBtn === 1 ? '微信教程' : '支付宝教程'}_曝光`,
      eventKey: EVENT_KEY.COURSE_EXPLOSURE,
      eventType: EVENT_TYPE.EXPLOSURE,
    });
  };

  const downTime = (second) => {
    let countTime = second || 15;
    setSTime(countTime);
    downSecond.current = countTime;
    const fun = () => {
      countTime--;
      setSTime(countTime);
      downSecond.current = countTime;
      if (countTime <= 0) {
        clearInterval(inter);
        setIsImg(true);

        track({
          behaviorName: `开户未出结果_曝光`,
          eventKey: EVENT_KEY.PAGE_WATI_EXPLOSURE,
          eventType: EVENT_TYPE.EXPLOSURE,
        });
        touchs();
      }
    };
    const inter = setInterval(fun, 1000);
  };

  const downTimeApi = (time) => {
    const funApi = () => {
      getData('true');
    };
    threeFun = setInterval(funApi, time * 1000);
  };
  useEffect(() => {
    if (sTime <= 0) {
      clearInterval(threeFun);
    }
  }, [sTime]);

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
    if (urlData.openStatus === 'PROCESSING' || urlData.openStatus === 'NONE') {
      setDataInfo(urlData);
      dataChange(urlData);
    } else {
      getData();
    }
  }, []);

  useEffect(() => {
    setTimeout(() => {
      touchs();
    }, 500);
  }, [isImg, sTime]);

  const onBackClick = () => {
    ShuheAPI.interceptPageClose(true);
    track({
      behaviorName: `退出_点击`,
      eventKey: EVENT_KEY.BACK_CLICK,
      eventType: EVENT_TYPE.CLICK,
    });
    if (downSecond.current > 0 && dataInfo.backIntercept) {
      setDialogInfo({
        title: '',
        content: dataInfo.backIntercept.message,
        closeData: {
          isClose: false,
          onClose: () => {},
        },
        buttonData: [
          {
            buttonName: dataInfo.backIntercept.negativeInfo.text,
            url: '',
            callBack: () => {
              track({
                behaviorName: `退出拦截弹窗_${dataInfo.backIntercept.negativeInfo.text}_点击`,
                eventKey: EVENT_KEY.BACK_INTERCEPT_BTN_CLICK,
                eventType: EVENT_TYPE.CLICK,
              });

              setIsDialog(false);
              document.documentElement.style.overflow = 'scroll';
              jumpHome();
            },
          },
          {
            buttonName: dataInfo.backIntercept.positiveInfo.text,
            url: '',
            callBack: () => {
              track({
                behaviorName: `退出拦截弹窗_${dataInfo.backIntercept.positiveInfo.text}_点击`,
                eventKey: EVENT_KEY.BACK_INTERCEPT_BTN_CLICK,
                eventType: EVENT_TYPE.CLICK,
              });

              setIsDialog(false);
              document.documentElement.style.overflow = 'scroll';
              const _right = dataInfo.backIntercept.positiveInfo;

              if (_right && _right.url) {
                jump(_right.url);
              }
            },
          },
        ],
      });
      setIsDialog(true);
      document.documentElement.style.overflow = 'hidden';
      track({
        behaviorName: `开户中_退出拦截弹窗_曝光`,
        eventKey: EVENT_KEY.BACK_INTERCEPT_EXPLOSURE,
        eventType: EVENT_TYPE.EXPLOSURE,
      });
    } else {
      jumpHome();
    }
  };
  const onlineConsult = () => {
    ShuheAPI.track({ behaviorName: '在线客服' });
    jump('huanbei://onlineConsult');
  };
  const addHandler = (element, type, handler) => {
    if (element.addEventListener)
      element.addEventListener(type, handler, false);
    else if (element.attachEvent) element.attachEvent(`on${type}`, handler);
    else element[`on${type}`] = handler;
  };
  const listenTouchDirection = (target, isPreventDefault) => {
    let startX;
    let startY;
    const handleTouchEvent = (event) => {
      switch (event.type) {
        case 'touchstart': {
          startX = event.touches[0].pageX;
          startY = event.touches[0].pageY;
          break;
        }
        case 'touchend': {
          const spanX = event.changedTouches[0].pageX - startX;
          const spanY = event.changedTouches[0].pageY - startY;
          if (Math.abs(spanX) > Math.abs(spanY)) {
            if (spanX > 30) {
              if (isBtn === 2) {
                tabClick(1);
              }
            } else if (spanX < -30) {
              if (isBtn === 1) {
                tabClick(2);
              }
            }
          }
          break;
        }
        case 'touchmove': {
          const spanX = event.changedTouches[0].pageX - startX;
          const spanY = event.changedTouches[0].pageY - startY;
          if (Math.abs(spanX) > Math.abs(spanY)) {
            event.preventDefault();
          }
          break;
        }
        default: {
          break;
        }
      }
    };
    addHandler(target, 'touchstart', handleTouchEvent);
    addHandler(target, 'touchend', handleTouchEvent);
    addHandler(target, 'touchmove', handleTouchEvent);
  };
  const touchs = () => {
    if (touch.current) {
      listenTouchDirection(touch.current, true);
    }
  };

  const { isWeChat } = ShuheAPI.detectEnv();

  return (
    <>
      {dataInfo && (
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
          <div className="open-account">
            <div className="top-data">
              {!isImg && (
                <div className="progress-time">
                  <img src={waitImg} className="progress-time-bg" />
                  <ul>
                    <li className="time">
                      <span>{sTime}</span>
                      <em>秒</em>
                    </li>
                    <li className="text">制卡倒计时</li>
                  </ul>
                </div>
              )}
              {isImg && (
                <div className="progress-img">
                  <img src={progressImg} width="100%" />
                </div>
              )}
              <p className="top-p">
                {!isImg ? tips.currentTip : tips.unknownTip}
              </p>
              <div className="progress-bar">
                <ul>
                  <li>
                    <i className="bar1 bar1-line" />
                    <span
                      dangerouslySetInnerHTML={{
                        __html: stepInfo.firstStepText,
                      }}
                    />
                  </li>
                  <li>
                    <i className="bar1 bar2-line" />
                    <span
                      dangerouslySetInnerHTML={{
                        __html: stepInfo.secondStepText,
                      }}
                    />
                  </li>
                  <li>
                    <i className="bar2 bar3-line" />
                    <span
                      dangerouslySetInnerHTML={{
                        __html: stepInfo.thirdStepProcessingText,
                      }}
                    />
                  </li>
                  <li>
                    <i className="bar3" />
                    <span
                      dangerouslySetInnerHTML={{
                        __html: stepInfo.fourthStepProcessingText,
                      }}
                    />
                  </li>
                </ul>
              </div>
            </div>
            <div className="hui-line" />
            {isWeChat ? (
              <div className="course-box">
                <p className="course-title">
                  <em>使用教程</em>{' '}
                </p>
                <div className="touchbox">
                  <img src={dataInfo.weChatBindPictureUrl} width="100%" />
                </div>
              </div>
            ) : (
              <div className="course-box">
                <p className="course-title">
                  <em>使用教程</em>{' '}
                  <span>
                    <i
                      className={isBtn === 1 ? 'on' : ''}
                      onClick={() => tabClick(1)}
                    >
                      绑定微信
                    </i>
                    <i
                      className={isBtn === 2 ? 'on' : ''}
                      onClick={() => tabClick(2)}
                    >
                      绑定支付宝
                    </i>
                  </span>
                </p>
                <div className="touchbox" ref={touch}>
                  <div className={isBtn === 1 ? 'box box1' : 'box box2'}>
                    <i>
                      <img src={dataInfo.weChatBindPictureUrl} width="100%" />
                    </i>
                    <i>
                      <img src={dataInfo.aliPayBindPictureUrl} width="100%" />
                    </i>
                  </div>
                </div>
              </div>
            )}
            {butObj && (
              <PayBinding
                isTitle="true"
                isMark="true"
                dataInfo={butObj}
                pageName={PAGE_NAME}
              />
            )}
            {isDialog && <Dialog dialogInfo={dialogInfo} />}
          </div>
        </>
      )}
    </>
  );
};

export default WaitOpenAccount;
