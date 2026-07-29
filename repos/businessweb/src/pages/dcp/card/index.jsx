import './styles.less';

import device from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import { splitVcode } from '@shuhejs/utils';
import React, { useEffect, useMemo, useRef, useState } from 'react';

import { MessageBox, NavigationBar, TipsModal } from '@/components';
import { EVENT_TYPE } from '@/constant';
import { AgreementModal } from '@/pages/dcp/components';
import { openUrlWithCallback } from '@/pages/dcp/lib';
import { ContextProvider } from '@/pages/dcp/lib/Context';
import {
  back,
  formatTel,
  getUrlQueries,
  jump,
  showToast,
  useTrack as generateTrack,
  validateMobile,
} from '@/utils/index';

import infoIcon from '../images/question_icon.png';
import { EVENT_KEY } from './constants';
import { BankCard, Profession, StageModalV2 } from './container';
import Api from './services';

const PAGE_NAME = '还享花-开户-激活信息确认_H5';

const DcpInfo = () => {
  const track = generateTrack(PAGE_NAME);
  const { p_u, sh_bizParams } =
    ShuheAPI.allParams() || getUrlQueries(location.href) || {};
  const { openAcctChannel, openAccountId, payChannel, cardId } =
    sh_bizParams || getUrlQueries(location.href) || {};

  const tipsDom = useRef();
  const [isRoll, setIsRoll] = useState(false);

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
  const [pageLoad, setPageLoad] = useState(true);
  const [realTel, setRealTel] = useState();

  const [sendType, setSendType] = useState(false);
  const [codeText, setCodeText] = useState('获取验证码');

  const [showCard, setShowCard] = useState(false);
  const [selectCard, setSelectCard] = useState('');

  const [showStage, setShowStage] = useState(false);
  const [sData, setSData] = useState({
    stage: 1,
    stageStr: '',
    tip: '',
    stageInfo: {},
  });

  const [showProfession, setShowProfession] = useState(false);
  const [pData, setPData] = useState({ label: '', key: '' });

  const [showAgreement, setShowAgreement] = useState(false);
  const [agreementData, setAgreementData] = useState([]);
  const [agreementContent, setAgreementContent] = useState(false);

  const [isSelect, setSelect] = useState(false);
  const [checkModal, setCheckModal] = useState(false);
  const [checkConfig, setCheckModalConfig] = useState();

  const [backModal, setBackModal] = useState(false);
  const [backModalConfig, setBackModalConfig] = useState();

  const [errTips, setErrTips] = useState({ tel: false, code: false });

  const [bottomContractList, setBottomContractList] = useState([]);
  const [alipayProtocolChecked, setAlipayProtocolChecked] = useState(false);

  const [tipsModalVisible, setTipsModalVisible] = useState(false);
  const tipsModalConfig = useRef({});

  // 映射选择的协议的icon图标的样式
  const selectedProtocolMap = {
    ZFB: alipayProtocolChecked,
  };
  // 判断是否是非App环境
  const isNotApp = useMemo(() => {
    const { isApp } = ShuheAPI.detectEnv();
    return !isApp;
  }, []);

  const getData = () => {
    const _p = {
      cardId: cardId || cData.cardId || '',
      payChannel,
      openAcctChannel,
      openAccountId,
    };

    Api.getDcpInfo(_p).then((res) => {
      const _r = res.data;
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
        setBottomContractList(_r?.bottomContractList || []);

        const _defaultStage = _r.stageInfo.defaultStageInfo;
        const _accountStage = _r.stageInfo.accountStageInfo;
        if (_defaultStage && _accountStage) {
          updateData(
            {
              ..._defaultStage,
              ...{ stageInfo: _accountStage },
            },
            2,
          );
        }

        const _profession = _r.userProfessionBo;

        updateData(_profession, 3);

        const _aData = _r.protocolInfo.identityPop;
        setAgreementData(_aData);
        if (_r.protocolInfo) {
          setSelect(_r.protocolInfo.checked);
        }
      }
      setPageLoad(false);
      scrollTip();
    });
  };

  // tips滚动设置
  const scrollTip = () => {
    const _box = tipsDom.current;
    const _info = tipsDom.current.children[0];
    if (_info.clientWidth >= _box.clientWidth - 20) {
      setIsRoll(true);
    }
  };

  // 跳转支持储蓄卡
  const toBankList = () => {
    track({
      behaviorName: `⽀持储蓄卡说明_点击`,
      eventKey: EVENT_KEY.BANK_LIST_CLICK,
      eventType: EVENT_TYPE.CLICK,
    });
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

    track({
      behaviorName: `储蓄卡栏位_点击`,
      eventKey: EVENT_KEY.BANK_INFO_CLICK,
      eventType: EVENT_TYPE.CLICK,
    });
    setShowCard(true);
    track({
      behaviorName: `储蓄卡选择半屏弹层_曝光`,
      eventKey: EVENT_KEY.BANK_POPOUT_EXPLOSURE,
      eventType: EVENT_TYPE.EXPLOSURE,
    });
  };

  const onCardClose = () => {
    track({
      behaviorName: `储蓄卡选择半屏弹层_关闭_点击`,
      eventKey: EVENT_KEY.BANK_POPOUT_CLOSE_CLICK,
      eventType: EVENT_TYPE.CLICK,
    });
    setShowCard(false);
  };

  // 选择储蓄卡
  const onCardSelect = (o) => {
    track({
      behaviorName: `储蓄卡选择半屏弹层_储蓄卡选择_点击`,
      eventKey: EVENT_KEY.BANK_POPOUT_SELECT_CLICK,
      eventType: EVENT_TYPE.CLICK,
    });
    updateData(o, 1);
    setSelectCard(o);
    setShowCard(false);
  };

  // 添加储蓄卡
  const toAddBank = () => {
    track({
      behaviorName: `储蓄卡选择半屏弹层_添加储蓄卡_点击`,
      eventKey: EVENT_KEY.BANK_POPOUT_ADD_CLICK,
      eventType: EVENT_TYPE.CLICK,
    });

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

  // 获取动码
  const getCode = () => {
    if (!cardInfo.mobile || cardInfo.mobile.length != 13) return false;
    track({
      behaviorName: `获取验证码_点击`,
      eventKey: EVENT_KEY.MOBILE_CODE_CLICK,
      eventType: EVENT_TYPE.CLICK,
    });
    if (!validateMobile(realTel)) {
      showToast('请输入正确的11位手机号');
      return false;
    }

    const _p = {
      uid: p_u,
      openChannel: cData.bankSource,
      cardId: cardInfo.cardId,
      mobile: realTel,
      smsType: 'sms',
      scene: 'ACCOUNT_OPEN',
      subScene: 'DCP_OPEN_NEW_BIND',
    };

    if (sendType) return false;
    setSendType(true);
    timeCount();

    const method = cData.bankSource === 'YLBANK' ? Api.getCodeV2 : Api.getCode;
    method(_p)
      .then((res) => {
        track({
          behaviorName: `获取验证码_返回结果_成功`,
          eventKey: EVENT_KEY.MOBILE_CODE_RESULT,
          eventType: EVENT_TYPE.RESULT,
        });
        const _r = res.data;
        if (_r) {
          updateData({ seqNo: _r.seqNo });
        }
      })
      .catch((err) => {
        track({
          behaviorName: `获取验证码_返回结果_失败`,
          eventKey: EVENT_KEY.MOBILE_CODE_RESULT,
          eventType: EVENT_TYPE.RESULT,
        });
        showToast(err.message || '获取验证码失败，请稍后再试');
        clearInterval(timerCount);
        setSendType(false);
        setCodeText(`获取验证码`);
      });
  };

  const onStage = () => {
    track({
      behaviorName: `分期选择_点击`,
      eventKey: EVENT_KEY.STAGE_CLICK,
      eventType: EVENT_TYPE.CLICK,
    });
    setShowStage(true);
    track({
      behaviorName: `分期选择半屏弹层_曝光`,
      eventKey: EVENT_KEY.STAGE_POPOUT_EXPLOSURE,
      eventType: EVENT_TYPE.EXPLOSURE,
    });
  };

  const onStageClose = () => {
    track({
      behaviorName: `分期选择半屏弹层_关闭_点击`,
      eventKey: EVENT_KEY.STAGE_POPOUT_CLOSE_CLICK,
      eventType: EVENT_TYPE.CLICK,
    });
    setShowStage(false);
  };

  const onStageOk = (obj) => {
    const _stageInfo = { ...sData.stageInfo, ...{ status: obj.status } };
    setShowStage(false);
    updateData(
      { stage: obj.stage, stageStr: obj.stageStr, stageInfo: _stageInfo },
      2,
    );
  };

  const onStageIconClick = ({ message }) => {
    console.log('onIconClick messageV2: ', message);
    tipsModalConfig.current = {
      position: 'center',
      content: message,
      btns: [
        {
          text: '我知道了',
          onClick: () => setTipsModalVisible(false),
        },
      ],
    };
    setTipsModalVisible(true);
  };

  const onProfession = () => {
    track({
      behaviorName: `职业_点击`,
      eventKey: EVENT_KEY.OCC_CLICK,
      eventType: EVENT_TYPE.CLICK,
    });
    setShowProfession(true);
    track({
      behaviorName: `职业选择半屏弹层_曝光`,
      eventKey: EVENT_KEY.OCC_POPOUT_EXPLOSURE,
      eventType: EVENT_TYPE.EXPLOSURE,
    });
  };

  const onProClose = () => {
    track({
      behaviorName: `职业选择半屏弹层_关闭_点击`,
      eventKey: EVENT_KEY.OCC_POPOUT_CLOSE_CLICK,
      eventType: EVENT_TYPE.CLICK,
    });
    setShowProfession(false);
  };

  const onProSelect = (obj) => {
    track({
      behaviorName: `职业选择半屏弹层_选择职业_点击`,
      eventKey: EVENT_KEY.OCC_POPOUT_SELECT_CLICK,
      eventType: EVENT_TYPE.CLICK,
    });
    setShowProfession(false);
    updateData(obj, 3);
  };

  const onChangeTel = async (e) => {
    const _v = e.target.value;
    const _cTel = await formatTel(_v, realTel, '#tel');
    setRealTel(_cTel.realTel);
    updateData({ mobile: _cTel.changeTel || '' }, 1);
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

  const onBtnClick = () => {
    const _protocolInfo = cData.protocolInfo;
    if (_protocolInfo && !_protocolInfo.hiddenCheckBox && !isSelect) {
      setCheckConfig();
      setCheckModal(true);
      return false;
    }
    onSubmit(alipayProtocolChecked);
  };

  // 保存提交
  const onSubmit = (alipayCheck) => {
    track({
      behaviorName: `${cData.bottomButton}_点击`,
      eventKey: EVENT_KEY.PAGE_BUTTON_CLICK,
      eventType: EVENT_TYPE.CLICK,
    });
    const _p = {
      cardId: cardInfo.cardId,
      mobile: realTel,
      stage: sData.stage,
      payChannel,
      openAcctChannel,
      openAccountId,
      alipayProtocolChecked: alipayCheck,
    };
    if (cData.showSendCode) {
      _p.seqNo = cData.seqNo;
      _p.vcode = cData.vcode;
    }

    if (pData.userOccupationList && pData.userOccupationList.length > 0) {
      _p.occuption = pData.key || {};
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
      if (!_p.vcode) {
        setErrTips({ ...errTips, ...{ code: true } });
        showToast('请输入正确的验证码');
        return false;
      }
      if (!_p.seqNo) {
        showToast('短信验证码已失效，请重新发送');
        return false;
      }
    }

    if (
      pData.userOccupationList &&
      pData.userOccupationList.length > 0 &&
      Object.keys(_p.occuption).length === 0
    ) {
      showToast('请选择您的职业类型');
      return false;
    }

    Api.saveDcpInfo(_p)
      .then((res) => {
        const _r = res.data;

        let _url = `huanbei://mPaaS/enjoyPayOpenAccountResult`;
        let _parmas = {
          payChannel: _r.payChannel,
          openAcctChannel: _r.openAcctChannel,
          openAcctScene: _r.openAcctScene,
        };

        if (_r.openStatus === 'SUCCESS') {
          _url = 'huanbei://mPaaS/enjoyPayOpenAccountResultSuccess';
          track({
            behaviorName: `${cData.bottomButton}_返回结果_成功`,
            eventKey: EVENT_KEY.PAGE_BUTTON_RESULT,
          });
        } else if (_r.openStatus === 'FAILURE') {
          _url = 'huanbei://mPaaS/enjoyPayOpenAccountResultFail';
          if (device?.weWebview !== true) {
            _parmas = { ..._parmas, ..._r };
          }

          const _msg = _r.failOpenInfo.failedReason;
          track({
            behaviorName: `${cData.bottomButton}_返回结果_失败`,
            eventKey: EVENT_KEY.PAGE_BUTTON_RESULT,
            eventParams: { reason: _msg },
          });
        } else if (device?.weWebview !== true) {
          _parmas = { ..._parmas, ..._r };
        }
        console.log(_r);
        jump(_url, _parmas);
      })
      .catch((err) => {
        showToast(err.message);
      });
  };

  const agreementConfirm = () => {
    setShowAgreement(false);
  };

  const onCheckbox = () => {
    track({
      behaviorName: `信息确认勾选框_${isSelect ? '取消勾选' : '勾选'}_点击`,
      eventKey: EVENT_KEY.PAGE_CHECKED_CLICK,
      eventType: EVENT_TYPE.CLICK,
    });
    setSelect(!isSelect);
  };

  const onProtocolCheckbox = (type) => {
    switch (type) {
      case 'ZFB':
        setAlipayProtocolChecked(!alipayProtocolChecked);
        break;
      default:
        break;
    }
  };

  const onClickProtocol = (jumpUrl) => {
    jump(jumpUrl);
  };

  const setCheckConfig = () => {
    const _c = cData.contractUncheckedStyle;
    if (!_c) return;
    const _checkedConfig = {
      position: 'center',
      visible: checkModal,
      title: _c.title,
      content: _c.message,
      btnList: [
        {
          type: 'default',
          text: _c.negativeInfo.text,
          onClick: () => {
            setCheckModal(false);
          },
        },
        {
          type: 'primary',
          text: _c.positiveInfo.text,
          onClick: () => {
            switch (_c.type) {
              case 'CHECKED':
                setSelect(true);
                setAlipayProtocolChecked(true);
                break;
              case 'CHECKEDANDSUBMIT':
                setSelect(true);
                setAlipayProtocolChecked(true);
                onSubmit(true);
                break;
              default:
                break;
            }
            setCheckModal(false);
          },
        },
      ],
    };
    setCheckModalConfig(_checkedConfig);
  };

  const onBackClick = () => {
    ShuheAPI.interceptPageClose(true);
    track({
      behaviorName: `退出_点击`,
      eventKey: EVENT_KEY.PAGE_EXIT_CLICK,
      eventType: EVENT_TYPE.CLICK,
    });
    if (cData.backIntercept) {
      setBackModal(true);
      track({
        behaviorName: `退出拦截弹窗_曝光`,
        eventKey: EVENT_KEY.PAGE_EXIT_POPOUT_EXPLOSURE,
        eventType: EVENT_TYPE.EXPLOSURE,
      });
    } else {
      ShuheAPI.interceptPageClose(false);
      back();
    }
  };

  const onTelEdit = () => {
    track({
      behaviorName: `预留手机号_文本框编辑`,
      eventKey: EVENT_KEY.MOBILE_CLICK_FOR_EDIT,
      eventType: EVENT_TYPE.EDIT,
    });
  };
  const onCodeEdit = () => {
    track({
      behaviorName: `输入验证码_文本框编辑`,
      eventKey: EVENT_KEY.MOBILE_CODE_CLICK_FOR_EDIT,
      eventType: EVENT_TYPE.EDIT,
    });
  };

  useEffect(() => {
    if (device.weWebview) {
      // 在微信小程序webview环境下设置导航栏title
      // 微信小程序会读取document.title作为导航栏标题
      document.title = '激活信息确认';
    }
    getData();

    track({
      behaviorName: `⻚⾯曝光`,
      eventKey: EVENT_KEY.PAGE_EXPLOSURE,
      eventType: EVENT_TYPE.EXPLOSURE,
    });
  }, []);

  useEffect(() => {
    const _b = cData.backIntercept;
    if (!_b) return;
    const _backConfig = {
      position: 'center',
      visible: backModal,
      modalName: `退出拦截弹窗`,
      title: _b.title,
      content: _b.message,
      btnList: [
        {
          type: 'default',
          text: _b.negativeInfo.text,
          onClick: () => {
            setBackModal(false);

            track({
              behaviorName: `退出拦截弹窗_${_b.negativeInfo.text}_点击`,
              eventKey: EVENT_KEY.PAGE_EXIT_POPOUT_BUTTON_CLICK,
              eventType: EVENT_TYPE.CLICK,
            });
            if (_b.negativeInfo.url) {
              jump(_b.negativeInfo.url);
            } else {
              ShuheAPI.interceptPageClose(false);
              back();
            }
          },
        },
        {
          type: 'primary',
          text: _b.positiveInfo.text,
          onClick: () => {
            setBackModal(false);
            track({
              behaviorName: `退出拦截弹窗_${_b.positiveInfo.text}_点击`,
              eventKey: EVENT_KEY.PAGE_EXIT_POPOUT_BUTTON_CLICK,
              eventType: EVENT_TYPE.CLICK,
            });
            if (_b.positiveInfo.url) {
              jump(_b.positiveInfo.url);
            }
          },
        },
      ],
    };
    setBackModalConfig(_backConfig);
  }, [cData.backIntercept]);

  useEffect(() => {
    const formatAgreementContent = (targetData) => {
      let _str = '';
      targetData.forEach((c) => {
        _str += `<b>${c.title}</b><br/>${c.content}<br/><br/>`;
      });

      setAgreementContent(_str);
    };

    formatAgreementContent(agreementData);
  }, [agreementData]);

  useEffect(() => {
    const call = async () => {
      const _v = cardInfo.mobile;
      if (_v.length + 2 !== 13) return false;
      const _cTel = await formatTel(_v, realTel);
      setRealTel(_cTel.realTel);
      updateData({ ...cardInfo, ...{ mobile: _cTel.changeTel } }, 1);
    };

    call();
  }, [cardInfo.mobile]);

  useEffect(() => {
    for (let index = 0; index < bottomContractList.length; index++) {
      const element = bottomContractList[index];
      if (element.protocolName === 'ZFB') {
        setAlipayProtocolChecked(element.checked);
        break;
      }
    }
  }, [bottomContractList]);

  return (
    !pageLoad && (
      <>
        {!device.weWebview && (
          <NavigationBar
            showBackIcon
            title={cData.title || '激活信息确认'}
            onBackClick={onBackClick}
          />
        )}
        <div className="dcp-info f-14">
          {cData.tips && (
            <p className="info-tips f-12" ref={tipsDom}>
              <span className={isRoll ? 'tips-loop' : ''}>{cData.tips}</span>
            </p>
          )}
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
                  src={infoIcon}
                  width="14px"
                  className="v-m"
                  onClick={toBankList}
                />{' '}
              </i>
              <span className="info-right right-arrow" onClick={bindCard}>
                <p className="mb-8">
                  {cardInfo.cardId ? (
                    <>
                      <img
                        src={cardInfo.bankLogo}
                        width="14px"
                        className="v-m"
                      />{' '}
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
                onFocus={onTelEdit}
                placeholder={
                  cardInfo.cardId
                    ? '请输入所选银行预留手机号'
                    : '请先添加储蓄卡'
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
                    onFocus={onCodeEdit}
                    placeholder="请输入验证码"
                  />
                  <i
                    className={`send-code ${
                      cardInfo.mobile && cardInfo.mobile.length === 13
                        ? 'col-blue'
                        : 'col-999'
                    }`}
                    onClick={getCode}
                  >
                    {codeText}
                  </i>
                </span>
              </li>
            )}
          </ul>
          <p className="gray-box" />
          <ul>
            {sData.stageStr &&
              sData.stageInfo &&
              Object.keys(sData.stageInfo).length > 0 && (
                <li>
                  <i className="name">消费偏好 </i>
                  <span className="info-right right-arrow" onClick={onStage}>
                    <p className="mb-8">{sData.stageStr}</p>
                    <p className="f-11 col-999">支付后，订单自动按此期数分期</p>
                  </span>
                </li>
              )}
            {pData.userOccupationList && pData.userOccupationList.length > 0 && (
              <li>
                <i className="name">职业 </i>
                <span className="info-right right-arrow" onClick={onProfession}>
                  {pData.label || <i className="col-999">请选择您的职业类型</i>}
                </span>
              </li>
            )}
          </ul>
          <div className="info-bottom ">
            {bottomContractList.map((protocolItem, index) => {
              return (
                <p
                  className="f-12 col-5c"
                  style={{ marginBottom: 5 }}
                  key={index}
                >
                  {!protocolItem.hiddenCheckBox && (
                    <i
                      className={`checkbox-icon ${
                        selectedProtocolMap[protocolItem.protocolName]
                          ? 'checkbox-on'
                          : ''
                      }`}
                      onClick={() =>
                        onProtocolCheckbox(protocolItem.protocolName)
                      }
                    />
                  )}
                  {protocolItem.contractTip}
                  {protocolItem.contractName && (
                    <b
                      className="underline"
                      onClick={() => onClickProtocol(protocolItem.contractUrl)}
                    >
                      {protocolItem.contractName}
                    </b>
                  )}
                  {protocolItem.contractSuffix}
                </p>
              );
            })}
            <p className="f-12 col-5c">
              {cData.protocolInfo && !cData.protocolInfo.hiddenCheckBox && (
                <i
                  className={`checkbox-icon ${isSelect ? 'checkbox-on' : ''}`}
                  onClick={onCheckbox}
                />
              )}
              请确认本人为
              <b
                className="underline"
                onClick={() => {
                  track({
                    behaviorName: `信息确认说明_点击`,
                    eventKey: EVENT_KEY.PAGE_EXPLAIN_CLICK,
                    eventType: EVENT_TYPE.CLICK,
                  });
                  setShowAgreement(true);
                }}
              >
                中国税收居民
              </b>
              ，绑定的银行账户为
              <b
                className="underline"
                onClick={() => {
                  track({
                    behaviorName: `信息确认说明_点击`,
                    eventKey: EVENT_KEY.PAGE_EXPLAIN_CLICK,
                    eventType: EVENT_TYPE.CLICK,
                  });
                  setShowAgreement(true);
                }}
              >
                I类户
              </b>
            </p>
            <p className="bottom-btn t-c f-16" onClick={onBtnClick}>
              {cData.bottomButton || '确认激活'}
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

            {showStage && (
              <StageModalV2
                position="bottom"
                visible={showStage}
                onCancel={onStageClose}
                onOk={onStageOk}
                onIconClick={onStageIconClick}
                {...sData.stageInfo}
              />
            )}
            {pData.userOccupationList &&
              pData.userOccupationList.length > 0 && (
                <Profession
                  title="职业类型"
                  visible={showProfession}
                  onClose={onProClose}
                  onSelect={onProSelect}
                />
              )}
          </ContextProvider>
          <AgreementModal
            visible={showAgreement}
            needCountDown
            content={agreementContent}
            btnTxt={'我知道了'}
            onClose={agreementConfirm}
            onConfirm={agreementConfirm}
          />
          {backModal && (
            <MessageBox {...{ ...backModalConfig, visible: backModal }} />
          )}
          {checkModal && (
            <MessageBox {...{ ...checkConfig, visible: checkModal }} />
          )}
          {tipsModalVisible && <TipsModal {...tipsModalConfig.current} />}
        </div>
      </>
    )
  );
};

export default DcpInfo;
