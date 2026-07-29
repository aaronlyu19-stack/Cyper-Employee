import device from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import React, { useEffect, useState } from 'react';

import { NavigationBar } from '@/components';
import { EVENT_TYPE } from '@/constant';
import { AgreementModal } from '@/pages/dcp/components';
import { nextStep } from '@/pages/dcp/lib/nextStep';
import { back, jump, showToast, useTrack } from '@/utils/index';

import Dialog from '../components/Dialog';
import EVENT_KEY from './constants/eventKey';
import Api from './services';

const App = () => {
  const track = useTrack('还享花-引导页_H5');
  const [dataObj, setDataObj] = useState();
  const [agreement, setAgreement] = useState();
  const [isSelect, setIsSelect] = useState(false);
  const [isSelectBind, setIsSelectBind] = useState(false);
  const [isDialog, setIsDialog] = useState(false);
  const [dialogInfo, setDialogInfo] = useState();
  const [showMe, setShowMe] = useState(false);
  const [popContractBean, setPopContractBean] = useState();
  const [assetLoanAgreement, setAssetLoanAgreement] = useState();
  const [contractUncheckedStyle, setContractUncheckedStyle] = useState();
  const [firstClick, setFirstClick] = useState(true);
  const [pageTitle, setPageTitle] = useState('还享花激活');

  const [isBtn, setIsBtn] = useState(true);

  const urlData = ShuheAPI.allParams()?.sh_bizParams || ShuheAPI.getUrlParams();
  const { payChannel } = urlData;
  const { openAcctChannel } = urlData;
  const { openAcctScene } = urlData;

  // 映射选择的协议的icon图标的样式
  const selectedProtocolMap = {
    HXH: isSelect,
    ZFB: isSelectBind,
  };

  const isSelectClick = (type, protocolName) => {
    track({
      behaviorName: `${protocolName}勾选框_${
        isSelect ? '取消勾选' : '勾选'
      }_点击`,
      eventKey: EVENT_KEY.XY_SELECT_CLICK,
      eventType: EVENT_TYPE.ITEM_CLICK,
    });
    switch (type) {
      case 'HXH':
        setIsSelect(!isSelect);
        break;
      case 'ZFB':
        setIsSelectBind(!isSelectBind);
        break;
      default:
        break;
    }
  };
  const openAgreement = (url, protocolName) => {
    track({
      behaviorName: `${protocolName}链接_点击`,
      eventKey: EVENT_KEY.XY_URL_CLICK,
      eventType: EVENT_TYPE.CLICK,
    });
    jump(url);
  };
  const btnClick = () => {
    if (!isBtn) return false;
    setIsBtn(false);
    setTimeout(() => {
      setIsBtn(true);
    }, 1000);
    track({
      behaviorName: `${dataObj.pageBaseInfo.guidanceButtonDesc}_点击`,
      eventKey: EVENT_KEY.BUTTON_CLICK,
      eventType: EVENT_TYPE.CLICK,
    });
    if (!dataObj.forcePopUp && !agreement) {
      preOpen(isSelectBind);
      return false;
    }
    if (dataObj.forcePopUp) {
      track({
        behaviorName: `协议弹窗_⻚面曝光`,
        eventKey: EVENT_KEY.BAN_XIEYI_EXPLOSURE,
        eventType: EVENT_TYPE.EXPLOSURE,
      });
      if (firstClick) {
        setShowMe(true);
      } else {
        preOpen(isSelectBind);
      }
    } else if (!isSelect) {
      setIsDialog(true);
      document.documentElement.style.overflow = 'hidden';
      // const _tipTypes = {
      //   NONE: '只弹窗',
      //   CHECKED: '帮勾选',
      //   CHECKEDANDSUBMIT: '帮勾选并往下走一步',
      // };
      // const _desc = _tipTypes[contractUncheckedStyle.type];

      track({
        behaviorName: `协议未勾选提示弹框_曝光`,
        eventKey: EVENT_KEY.XIEYI_UNSELECT_EXPLOSURE,
        eventType: EVENT_TYPE.EXPLOSURE,
      });

      setDialogInfo({
        title: contractUncheckedStyle.title || '',
        content: contractUncheckedStyle.message,
        closeData: {
          isClose: false,
          onClose: () => {},
        },
        buttonData: [
          {
            buttonName: contractUncheckedStyle.negativeInfo.text,
            url: '',
            callBack: () => {
              // track({ behaviorName: `协议未勾选提示弹框_${_desc}_${contractUncheckedStyle.negativeInfo.text}_点击`, eventKey: EVENT_KEY.XIEYI_UNSELECT_CLICK, eventType: EVENT_TYPE.CLICK });
              track({
                behaviorName: `协议未勾选提示弹框_点击`,
                eventKey: EVENT_KEY.XIEYI_UNSELECT_CLICK,
                eventType: EVENT_TYPE.CLICK,
              });
              setIsDialog(false);
              document.documentElement.style.overflow = 'scroll';
              jump(contractUncheckedStyle.positiveInfo.url);
            },
          },
          {
            buttonName: contractUncheckedStyle.positiveInfo.text,
            url: '',
            callBack: () => {
              // track({ behaviorName: `协议未勾选提示弹框_${_desc}_${contractUncheckedStyle.positiveInfo.text}_点击`, eventKey: EVENT_KEY.XIEYI_UNSELECT_CLICK, eventType: EVENT_TYPE.CLICK });
              track({
                behaviorName: `协议未勾选提示弹框_点击`,
                eventKey: EVENT_KEY.XIEYI_UNSELECT_CLICK,
                eventType: EVENT_TYPE.CLICK,
              });
              closeAndAgreeClick();
            },
          },
        ],
      });
    } else {
      preOpen(isSelectBind);
    }
  };
  const handleCloseModal = () => {
    setShowMe(false);
    track({
      behaviorName: `协议弹窗_退出点击`,
      eventKey: EVENT_KEY.BAN_XIEYI_CLOSE,
      eventType: EVENT_TYPE.CLICK,
    });
  };

  const handleConfirm = () => {
    setShowMe(false);
    setFirstClick(false);
    track({
      behaviorName: `协议弹窗_${popContractBean.popButtonName}_点击`,
      eventKey: EVENT_KEY.BAN_BTN_CLICK,
      eventType: EVENT_TYPE.CLICK,
    });
    preOpen(isSelectBind);
  };

  const closeAndAgreeClick = () => {
    if (contractUncheckedStyle.type === 'CHECKED') {
      setIsSelect(true);
      setIsSelectBind(true);
    }
    if (contractUncheckedStyle.type === 'CHECKEDANDSUBMIT') {
      setIsSelect(true);
      setIsSelectBind(true);
      preOpen(true);
    }
    setIsDialog(false);
    document.documentElement.style.overflow = 'scroll';
  };
  const preOpen = (alipayCheck) => {
    const params = {
      stepName: urlData.stepName ? urlData.stepName : 'ACCOUNT_OPEN_GUIDE',
      payChannel,
      openAcctChannel,
      openAcctScene,
      alipayProtocolChecked: alipayCheck,
    };
    Api.getLeadBtn(params)
      .then((res) => {
        if (res.data.nextStep) {
          // 微信小程序环境中直接带res.data给nextStep参数会导致nginx 414，这里截取必要参数缩短URI
          let nextStepParams = {
            openAccountId: res?.data?.openAccountId,
            payChannel: res?.data?.payChannel,
            bank: res?.data?.bank,
            nextStep: res?.data?.nextStep,
          };
          if (!device.weWebview) nextStepParams = res.data;
          nextStep(
            res.data.nextStep,
            nextStepParams,
            res.data.resultPageJumpUrl,
          );
        }
      })
      .catch((err) => {
        showToast(err.message);
      });
  };

  const getDetail = () => {
    Api.getLeadPage({
      openAcctChannel,
    })
      .then((res) => {
        const _r = res.data;
        if (!_r.pageBaseInfo) {
          _r.pageBaseInfo = {
            guidanceButtonDesc: '马上获取卡号',
            guidancePageTopDesc: '还享花',
          };
        }
        setDataObj(_r);
        if (!res.data.forcePopUp && res.data.bottomContractList) {
          setAgreement(res.data.bottomContractList);
          setIsSelect(res.data.bottomContractList[0]?.checked);
          setIsSelectBind(res.data.bottomContractList[1]?.checked);
          setContractUncheckedStyle(res.data.contractUncheckedStyle);
        }
        if (res.data.dcpAgreement) {
          setPopContractBean(res.data.dcpAgreement.popContractBeanList[0]);
          setAssetLoanAgreement(res.data.dcpAgreement.popContractBeanList);
        }

        ShuheAPI.updateNavigationBar({
          title: res.data.pageBaseInfo.guidancePageTopDesc || '',
        });
        setPageTitle(res.data.pageBaseInfo.guidancePageTopDesc || '');
      })
      .catch((err) => {
        showToast(err.message);
      });
  };
  const onBackClick = () => {
    ShuheAPI.interceptPageClose(true);
    track({
      behaviorName: '退出_点击',
      eventKey: EVENT_KEY.BACK_CLICK,
      eventType: EVENT_TYPE.CLICK,
    });
    if (dataObj.backIntercept) {
      track({
        behaviorName: '退出拦截弹窗_曝光',
        eventKey: EVENT_KEY.BACK_EXPLOSURE,
        eventType: EVENT_TYPE.EXPLOSURE,
      });
      setDialogInfo({
        title: '',
        content: dataObj.backIntercept.message,
        closeData: {
          isClose: false,
          onClose: () => {},
        },
        buttonData: [
          {
            buttonName: dataObj.backIntercept.negativeInfo.text,
            url: '',
            callBack: () => {
              track({
                behaviorName: `退出拦截弹窗_${dataObj.backIntercept.negativeInfo.text}_点击`,
                eventKey: EVENT_KEY.BACK_BTN_CLICK,
                eventType: EVENT_TYPE.CLICK,
              });
              setIsDialog(false);
              document.documentElement.style.overflow = 'scroll';
              ShuheAPI.interceptPageClose(false);
              back();
            },
          },
          {
            buttonName: dataObj.backIntercept.positiveInfo.text,
            url: '',
            callBack: () => {
              setIsDialog(false);
              document.documentElement.style.overflow = 'scroll';
              if (dataObj.backIntercept.positiveInfo.url) {
                jump(dataObj.backIntercept.positiveInfo.url);
              }
              track({
                behaviorName: `退出拦截弹窗_${dataObj.backIntercept.positiveInfo.text}_点击`,
                eventKey: EVENT_KEY.BACK_BTN_CLICK,
                eventType: EVENT_TYPE.CLICK,
              });
            },
          },
        ],
      });
      setIsDialog(true);
      document.documentElement.style.overflow = 'hidden';
    } else {
      ShuheAPI.interceptPageClose(false);
      back();
    }
  };
  useEffect(() => {
    if (device.weWebview) {
      // 在微信小程序webview环境下设置导航栏title
      // 微信小程序会读取document.title作为导航栏标题
      document.title = '还享花激活';
    }
    getDetail();
    track({
      behaviorName: `⻚⾯曝光`,
      eventKey: EVENT_KEY.PAGE_EXPLOSURE,
      eventType: EVENT_TYPE.EXPLOSURE,
    });
  }, []);

  return (
    <>
      {dataObj && (
        <>
          {!device.weWebview && (
            <NavigationBar
              showBackIcon
              onBackClick={onBackClick}
              title={pageTitle}
            />
          )}
          <div className="lead-page">
            <div className="img-list">
              <img src={dataObj.imageUrl} width="100%" />
            </div>
            <div className="fixed-buttom">
              {!dataObj.forcePopUp && agreement && (
                <div>
                  {agreement.map((protocolItem) => {
                    return (
                      <p className="xeyi-box">
                        {!protocolItem.hiddenCheckBox && (
                          <i
                            className={
                              selectedProtocolMap[protocolItem.protocolName]
                                ? 'icon-on'
                                : ''
                            }
                            onClick={() =>
                              isSelectClick(
                                protocolItem.protocolName,
                                protocolItem.contractName,
                              )
                            }
                          />
                        )}
                        {protocolItem.contractTip}
                        {protocolItem.contractName && (
                          <span
                            onClick={() => {
                              openAgreement(
                                protocolItem.contractUrl,
                                protocolItem.contractName,
                              );
                            }}
                          >
                            {protocolItem.contractName}
                          </span>
                        )}
                        {protocolItem.contractSuffix}
                      </p>
                    );
                  })}
                </div>
              )}
              {dataObj.pageBaseInfo && (
                <span className="btn-box" onClick={btnClick}>
                  {dataObj.pageBaseInfo.guidanceButtonDesc}
                  {dataObj.activateTips && (
                    <em>
                      <div className="btn-box-text">
                        <span style={{ position: 'relative', top: '1px' }}>
                          {dataObj.activateTips}
                        </span>
                      </div>
                      <i />
                    </em>
                  )}
                </span>
              )}
            </div>
          </div>
          {isDialog && <Dialog dialogInfo={dialogInfo} />}
          {popContractBean && (
            <AgreementModal
              visible={showMe}
              showClose
              title={popContractBean.title}
              agreementUrl={popContractBean.protocolUrl}
              // preStaticDesc='我是一句话'
              needCountDown={popContractBean.needCountDown}
              countDownSeconds={popContractBean.countDownTimes}
              btnTxt={popContractBean.popButtonName}
              onClose={handleCloseModal}
              onConfirm={handleConfirm}
              staticAgreementList={assetLoanAgreement}
            />
          )}
        </>
      )}
    </>
  );
};

export default App;
