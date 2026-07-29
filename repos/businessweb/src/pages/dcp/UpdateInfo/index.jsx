import './styles.less';

import device from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import { splitVcode } from '@shuhejs/utils';
import React, { useEffect, useMemo, useState } from 'react';

import { NavigationBar } from '@/components';
import { EVENT_TYPE } from '@/constant';
import questionIcon from '@/pages/dcp/images/question_icon.png';
import { openUrlWithCallback, saveCacheToLocal } from '@/pages/dcp/lib';
import { ContextProvider } from '@/pages/dcp/lib/Context';
import { nextStep } from '@/pages/dcp/lib/nextStep';
import {
  back,
  formatTel,
  jump,
  showDialog,
  showToast,
  useTrack,
  validateMobile,
} from '@/utils/index';

import { EVENT_KEY } from './constants';
import { BankCard } from './container';
import Api from './services';

const DcpInfo = () => {
  const track = useTrack('还享花-更新预留信息-信息认证页_H5');
  const { p_u, sh_bizParams } =
    ShuheAPI.allParams() || ShuheAPI.getUrlParams() || {};
  const { cardId, payChannel, openAcctChannel, openAccountId } =
    sh_bizParams || ShuheAPI.getUrlParams() || {};

  const [dataInfo, setDataInfo] = useState();
  const [cData, setCData] = useState({
    tips: '',
    name: '',
    idNo: '',
    vcode: '',
    seqNo: '',
    title: '',
    bottomButton: '',
    backIntercept: '',
  });
  const [cardInfo, setCardInfo] = useState({
    bankName: '',
    bankLogo: '',
    cardId: '',
    shortCardNo: '',
    msg: '',
    addCardMsg: '',
    mobile: '',
  });
  const [cardList, setCardList] = useState([]);
  const [realTel, setRealTel] = useState();

  const [sendType, setSendType] = useState(false);
  const [codeText, setCodeText] = useState('获取验证码');

  const [showCard, setShowCard] = useState(false);
  const [selectCard, setSelectCard] = useState('');

  const [sData, setSData] = useState({
    stage: 1,
    stageStr: '',
    tip: '',
    stageInfo: {},
  });

  const [pData, setPData] = useState({ label: '', key: '' });

  const [errTips, setErrTips] = useState({ tel: false, code: false });

  // 判断是否是非App环境
  const isNotApp = useMemo(() => {
    const { isApp } = ShuheAPI.detectEnv();
    return !isApp;
  }, []);

  const getData = () => {
    const _p = {
      cardId: cardId || cData.cardId || '',
    };

    Api.getDcpInfo(_p)
      .then((res) => {
        const _r = res.data;
        setDataInfo(_r);
        if (_r) {
          updateData({
            tips: _r.notice || '请核对并确认一下信息',
            ..._r,
          });

          const _cardInfo = _r.lendCardInfoResp.lendCardInfo;
          const _cardList = _r.lendCardInfoResp.lendCardList;
          updateData(_cardInfo, 1);
          setCardList(_cardList);
          setSelectCard(_cardInfo);

          updateData(_r.userProfessionBo, 3);
        }
      })
      .catch((err) => {
        showToast(err.message);
      });
  };

  // 跳转支持储蓄卡
  const toBankList = () => {
    // ShuheAPI.track({ behaviorName: `⽀持储蓄卡说明_点击`, eventKey: EVENT_KEY.BANK_LIST_CLICK, eventType: EVENT_TYPE.CLICK });
    jump('huanbei://mPaaS/enjoyPayDebitCardList', {
      payChannel: cData.payChannel,
    });
  };

  const bindCard = () => {
    // TODO，添加储蓄卡功能有mPaaS离线版本，但没有HTTP H5版本，产品确认在非App环境中如没有银行卡，则点击直接跳转安全页，待以后有H5版本后再开放
    if (isNotApp && (!cardList || cardList.length === 0)) {
      if (device?.weWebview !== true) {
        return jump('huanbei://mPaaS/enjoyPayFallbackPage');
      }
    }

    // ShuheAPI.track({ behaviorName: `储蓄卡栏位_点击`, eventKey: EVENT_KEY.BANK_INFO_CLICK, eventType: EVENT_TYPE.CLICK });
    setShowCard(true);
    // ShuheAPI.track({ behaviorName: `储蓄卡选择半屏弹层_曝光`, eventKey: EVENT_KEY.BANK_POPOUT_EXPLOSURE, eventType: EVENT_TYPE.EXPLOSURE });
  };

  const onCardClose = () => {
    // ShuheAPI.track({ behaviorName: `储蓄卡选择半屏弹层_关闭_点击`, eventKey: EVENT_KEY.BANK_POPOUT_CLOSE_CLICK, eventType: EVENT_TYPE.CLICK });
    setShowCard(false);
  };

  const onChangeTel = async (e) => {
    const _v = e.target.value;
    const _cTel = await formatTel(_v, realTel, '#tel');
    setRealTel(_cTel.realTel);
    updateData({ mobile: _cTel.changeTel || '' }, 1);
  };

  // 选择储蓄卡
  const onCardSelect = (o) => {
    // ShuheAPI.track({ behaviorName: `储蓄卡选择半屏弹层_储蓄卡选择_点击`, eventKey: EVENT_KEY.BANK_POPOUT_SELECT_CLICK, eventType: EVENT_TYPE.CLICK });
    updateData(o, 1);
    setSelectCard(o);
    setShowCard(false);
  };

  // 添加储蓄卡
  const toAddBank = () => {
    // ShuheAPI.track({ behaviorName: `储蓄卡选择半屏弹层_添加储蓄卡_点击`, eventKey: EVENT_KEY.BANK_POPOUT_ADD_CLICK, eventType: EVENT_TYPE.CLICK });
    openUrlWithCallback({
      cacheKey: 'supplement_bind_card_result',
      url: 'huanbei://mPaaS/bindCardMPaaS?cardType=DEBIT&process_key=OPEN',
      callback: (res) => {
        if (res?.result === 'success' || res?.nextStep) {
          getData();
        }
      },
    });
  };

  // 动码倒计时
  let timerCount;
  const timeCount = () => {
    let timer = 59;
    setCodeText(`重新发送(${timer}s)`);
    timerCount = setInterval(() => {
      if (timer <= 1) {
        clearInterval(timerCount);
        setSendType(false);
        setCodeText(`重新发送`);
      } else {
        timer--;
        setCodeText(`重新发送(${timer}s)`);
      }
    }, 1000);
  };

  const handleMsg = (err = {}) => {
    const { developerMessage, message: vcodeErrMsg } = err;

    if (developerMessage) {
      try {
        const {
          message,
          negativeInfo = {},
          positiveInfo = {},
        } = JSON.parse(developerMessage);

        if (message && (negativeInfo || positiveInfo)) {
          showDialog({
            content: message,
            confirmText: positiveInfo && positiveInfo.text,
            cancelText: negativeInfo && negativeInfo.text,
            showCancel: !!negativeInfo,
          });
        }
      } catch (e) {
        console.log('handleMsgErr', e);
      }
    } else {
      showToast(vcodeErrMsg || '获取验证码失败，请稍后再试');
    }
  };

  // 获取动码
  const getCode = () => {
    if (!cardInfo.mobile || cardInfo.mobile.length !== 13) return false;
    track({
      behaviorName: `获取验证码_点击`,
      eventKey: EVENT_KEY.MOBILE_CODE_CLICK,
      eventType: EVENT_TYPE.CLICK,
    });
    if (!validateMobile(realTel)) {
      showToast('请输入正确的手机号');
      return false;
    }

    const _p = {
      uid: p_u,
      openChannel: dataInfo.bankSource,
      cardId: cardInfo.cardId,
      mobile: realTel,
      smsType: 'sms',
      scene: 'SIGN_VERIFY',
    };

    if (sendType) return false;
    setSendType(true);
    timeCount();

    const method =
      dataInfo.bankSource === 'YLBANK' ? Api.getCodeV2 : Api.getCode;
    method(_p)
      .then((res) => {
        const _r = res.data;
        if (_r) {
          updateData({ seqNo: _r.seqNo });
        }
      })
      .catch((err) => {
        handleMsg(err);
        clearInterval(timerCount);
        setSendType(false);
        setCodeText(`获取验证码`);
      });
  };

  /**
   * 更新数据
   * @param {object} data 需要更新的数据
   * @param {number} type 数据类型 默认=cData  1 = cardInfo（储蓄卡）  2= sData（分期） 3= sData（职业）
   */
  const updateData = (data = {}, type) => {
    switch (type) {
      case 1:
        setCardInfo({ ...cardInfo, ...data });
        break;
      case 2:
        setSData({ ...sData, ...data });
        break;
      case 3:
        setPData({ ...pData, ...data });
        break;
      default:
        setCData({ ...cData, ...data });
    }
  };

  // 保存提交
  const onSubmit = () => {
    track({
      behaviorName: `提交_点击`,
      eventKey: EVENT_KEY.PAGE_BUTTON_CLICK,
      eventType: EVENT_TYPE.CLICK,
    });
    const _p = {
      cardId: cardInfo.cardId,
      mobile: realTel,
      payChannel,
      openAcctChannel,
      openAccountId,
      bank: dataInfo.bankSource,
    };

    if (cData.showSendCode) {
      _p.seqNo = cData.seqNo;
      _p.vCode = cData.vcode;
    }
    if (!_p.cardId) {
      showToast('请添加储蓄卡');
      return false;
    }

    if (!validateMobile(_p.mobile)) {
      setErrTips({ ...errTips, ...{ tel: true } });
      showToast('请输入正确的11位手机号');
      return false;
    }
    if (cData.showSendCode) {
      if (!_p.vCode) {
        setErrTips({ ...errTips, ...{ code: true } });
        showToast('请输入正确的验证码');
        return false;
      }

      if (!_p.seqNo) {
        showToast('短信验证码已失效，请重新发送');
        return false;
      }
    }

    Api.saveDcpInfo(_p)
      .then((res) => {
        const _r = res.data;
        const params = {
          userName: cData.name,
          userCardNumber: cData.cardId,
          userPhone: cardInfo.mobile,
          ...res.data,
        };
        saveCacheToLocal('retrieveInfo', params).then((res) => {
          nextStep('MODIFY_USER_INFO_RESULT', { status: _r.status }, '', {
            dismissSelf: true,
          });
        });
      })
      .catch((err) => {
        showToast(err.message);
      });
  };

  useEffect(() => {
    if (device.weWebview) {
      // 在微信小程序webview环境下设置导航栏title
      // 微信小程序会读取document.title作为导航栏标题
      document.title = cData.title || '信息认证';
    }
    track({
      behaviorName: `⻚⾯曝光`,
      eventKey: EVENT_KEY.PAGE_EXPLOSURE,
      eventType: EVENT_TYPE.EXPLOSURE,
    });
    getData();
  }, []);

  const onBackClick = () => {
    track({
      behaviorName: `退出_点击`,
      eventKey: EVENT_KEY.PAGE_EXIT_CLICK,
      eventType: EVENT_TYPE.CLICK,
    });
    back();
  };

  useEffect(() => {
    const initData = async () => {
      const _v = cardInfo.mobile;
      if (_v.length + 2 !== 13) return false;
      const _cTel = await formatTel(_v, realTel);
      setRealTel(_cTel.realTel);
      updateData({ ...cardInfo, ...{ mobile: _cTel.changeTel } }, 1);
    };
    initData();
  }, [cardInfo.mobile]);

  return (
    <>
      {!device.weWebview && (
        <NavigationBar
          showBackIcon
          title={cData.title || '信息认证'}
          onBackClick={onBackClick}
        />
      )}
      <div className="dcp-info f-14">
        <ul>
          <li>
            <i className="name">姓名</i>
            <span className="col-999">{cData.name}</span>
          </li>
          <li>
            <i className="name">身份证号</i>
            <span className="col-999">{cData.idNo}</span>
          </li>
          <li>
            <i className="name">
              储蓄卡{' '}
              <img
                src={questionIcon}
                width="14px"
                className="v-m"
                onClick={toBankList}
              />{' '}
            </i>
            <span className="info-right right-arrow" onClick={bindCard}>
              <p>
                {cardInfo.cardId ? (
                  <>
                    <img src={cardInfo.bankLogo} width="14px" className="v-m" />{' '}
                    {cardInfo.bankName}（{cardInfo.shortCardNo}）
                  </>
                ) : (
                  <span className="col-999">{cardInfo.addCardMsg}</span>
                )}
              </p>
              <p className="f-11 col-999">{cardInfo.msg}</p>
            </span>
          </li>
          <li className={errTips.tel ? 'input-class' : ''}>
            <i className="name">预留手机号</i>
            <input
              type="tel"
              maxLength="13"
              value={cardInfo.mobile}
              onChange={onChangeTel}
              placeholder={
                cardInfo.cardId ? '请输入所选银行预留手机号' : '请先添加储蓄卡'
              }
              disabled={!cardInfo.cardId}
              id="tel"
            />
          </li>
          {cData.showSendCode && (
            <li className={errTips.code ? 'input-class' : ''}>
              <i className="name">验证码</i>
              <span className="info-right">
                <input
                  type="tel"
                  className="verify-code"
                  maxLength="16"
                  value={cData.vcode}
                  onChange={(e) => {
                    updateData({ vcode: splitVcode(e.target.value) });
                  }}
                  placeholder="请输入验证码"
                />
                <b
                  className={`send-code ${
                    cardInfo.mobile && cardInfo.mobile.length === 13
                      ? 'col-blue'
                      : 'col-999'
                  }`}
                  onClick={getCode}
                >
                  {codeText}
                </b>
              </span>
            </li>
          )}
        </ul>
        <div className="info-bottom ">
          <p className="bottom-btn t-c f-16" onClick={onSubmit}>
            提交
          </p>
        </div>
        <ContextProvider
          value={{
            baseData: cData,
            stageData: sData.stageInfo,
            professionData: pData.userOccupationList,
            eventKey: EVENT_KEY,
            eventType: EVENT_TYPE,
          }}
        >
          <BankCard
            title="储蓄卡"
            visible={showCard}
            bankCardListProps={{
              cardList,
              defaultValue: selectCard,
              onSelect: onCardSelect,
            }}
            onClose={onCardClose}
            jumpToAddBank={toAddBank}
          />
        </ContextProvider>
      </div>
    </>
  );
};

export default DcpInfo;
