import { Loading, Toast } from '@shuhecomp/polyfill-js';
import React, { useEffect, useRef, useState } from 'react';

import { EVENT_TYPE } from '@/constant';
import Dialog from '@/pages/dcp/components/Dialog';
import closeIcon from '@/pages/dcp/images/close.png';
import { copy, jump, useTrack } from '@/utils/index';

import {
  CopyModal,
  VcodeModal,
} from '../../dcphomeV2/container/FinancialCard/components';
import { sendVcode } from '../../dcphomeV2/services';
import { getNavigationBarInfo } from '../../lib';
import { EVENT_KEY } from './constants';
import styles from './style.less';

const _bindDesc = '引导绑卡-落地页';
let firstText = true;
function PopUp(props) {
  const { dataInfo = {}, closePopUp, payChannel, popUpBind, pageName } = props;

  const track = useTrack(pageName);

  const _H = window.screen.height;
  const vcodeScene = 'DCP_COPY_CARDNO';

  const [popUpH, setPopUpH] = useState();

  const [showCopyModal, setShowCopyModal] = useState(false);
  const copyModalConfig = useRef({});
  const [showVcodeModal, setShowVcodeModal] = useState(false);
  const vcodeModalConfig = useRef({});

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
  if (dataInfo.mainCardBindInfo?.cardNo) {
    unencryptedCardNo = dataInfo.mainCardBindInfo.cardNo;
    lencryptedCardNo = `**** ${unencryptedCardNo.slice(-4)}`;
  }
  const [btnData, setBtnData] = useState();

  const [closeDialog, setCloseDialog] = useState(false);
  const [dialogInfo, setDialogInfo] = useState();
  let bindCardTipPupop = '';

  if (
    dataInfo.bindCardTipPupop &&
    Object.keys(dataInfo.bindCardTipPupop).length > 0
  ) {
    bindCardTipPupop = dataInfo.bindCardTipPupop;
  }

  const checkCard = () => {
    track({
      behaviorName: `${_bindDesc}_复制卡号_点击`,
      eventKey: EVENT_KEY.CARDNO_COPY_CLICK,
      eventType: EVENT_TYPE.CLICK,
    });

    handleCheckCardNoClick();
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

  const generateVcodeModalConfig = ({
    title = '',
    sendVcodeScene = '',
    position = '',
    desc = '',
    dataSource: data = {},
    onClose = () => {},
    handleGetCardNo = () => {},
    isStartCountDown = true,
  }) => ({
    title,
    sendVcodeScene,
    position,
    desc,
    dataSource: data,
    onClose,
    handleGetCardNo,
    isStartCountDown,
  });

  const generateCopyCardNoModalConfig = ({
    content = '',
    cancel = () => {},
    ok = () => {},
  }) => ({
    content,
    cancel,
    ok,
    position: 'center',
  });

  const handleCheckCardNoClick = () => {
    const sendVcodeSuccess = (resp) => {
      const { data } = resp || {};
      const { mobile = '', seqNo = '' } = data || {};

      const desc = `已发送验证码至 ${mobile.replace(
        /^(.{3})(?:\d+)(.{4})$/,
        '$1****$2',
      )}`;

      vcodeModalConfig.current = generateVcodeModalConfig({
        title: '短信验证',
        sendVcodeScene: vcodeScene,
        position: 'bottom',
        desc,
        dataSource: { mobile, seqNo },
        onClose: () => setShowVcodeModal(false),
        handleGetCardNo: (value) => {
          copyModalConfig.current = generateCopyCardNoModalConfig({
            content: value,
            ok: () => {
              setShowCopyModal(false);
              copy(value, '复制成功');
            },
            cancel: () => setShowCopyModal(false),
          });
          setShowVcodeModal(false);
          setShowCopyModal(true);
        },
      });

      setShowVcodeModal(true);
    };

    const sendVcodeFail = (err) => {
      Toast.info(err?.message || '系统繁忙，请重试', '', 1000);
    };

    Loading.show();
    sendVcode({
      sence: vcodeScene,
    })
      .then(sendVcodeSuccess, sendVcodeFail)
      .finally(Loading.hide);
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
        <div className={styles.fixedPopup}>
          <div className={styles.popupBox}>
            <h3>
              {payChannel === 'WECHAT' ? '绑定到微信' : '绑定到支付宝'}{' '}
              <img src={closeIcon} onClick={onClosePopup} />
            </h3>
            <div
              className={styles.popupImgBox}
              style={{ maxHeight: `${popUpH}vh` }}
            >
              <ul>
                <li>
                  <em>银行卡卡号：</em>{' '}
                  <div className={styles.popupCardBox}>
                    <i
                      dangerouslySetInnerHTML={{
                        __html: lencryptedCardNo,
                      }}
                    />
                  </div>
                  <span onClick={checkCard}>查看卡号</span>
                </li>
                <li>
                  <em>预留手机号：{dataInfo.mainCardBindInfo.mobile}</em>
                </li>
                <li className={styles.liText}>
                  手机号不用了，<i onClick={openUrl}>点击更新预留信息</i>
                </li>
              </ul>
              <div className={styles.huiLine} />
              <p className={styles.pTitle}>绑定教程</p>
              <img src={courseImg} width="100%" />
            </div>
            {btnData && (
              <div className={styles.openBox}>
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
      {showCopyModal && <CopyModal {...copyModalConfig.current} />}
      {showVcodeModal && <VcodeModal {...vcodeModalConfig.current} />}
    </>
  );
}

export default PopUp;
