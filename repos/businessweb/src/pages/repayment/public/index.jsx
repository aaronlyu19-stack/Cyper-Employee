// eslint-disable-next-line import/extensions
// /* global inHb, uid */
import ComponentTrack, { componentTrackSwitchInit } from '@/lib/component-track/componentTrack';
import { debounce, formatNumber } from '@/utils/repaymentUtils';
import { Loading, Toast } from '@shuhecomp/polyfill-js';
import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import { eventInterceptor } from '@shuhejs/utils';
import React, { useEffect, useState } from 'react';

import { composeParams } from '@/utils/composeParams';

import adaptAPI from '../../../lib/adaptAPI';
import { REPAY_CONFIRM_POINT } from '../buriedPoint';
import { ModalTip } from '../components';
import { publicSafeImg } from '../img/index';
import { getCustomer, getPublicDescription } from '../services';
import { bizTrack, onDevelopTrack } from '../util';
import PublicResult from './components/publicResult';
import './style.less';

eventInterceptor.init();
componentTrackSwitchInit();
const { onComponentTrack } = ComponentTrack;

const preCls = 'public-container';

window.goToCustomerService = () => {
  ShuheAPI.openUrl('huanbei://onlineConsult?enterPageId=repayment_public&enterId=1');
};

const App = () => {

  const allParams = composeParams();
  const {
    p_u: pu,
    p_o: po,
    amount,
    p_i: pi,
    content = '0',
    entrance, // 入口来源 非必填 为sms时不请求接口显示静态文案
  } = allParams;

const userId = pu;

  const [dataSource, setDataSource] = useState([]);
  const [notice, setNotice] = useState('');
  const [tipConfig, setTipConfig] = useState({});
  const [resultCom, setResultCom] = useState(false); // 展示线下还款结果组件
  const [isPaste, setIsPaste] = useState(false);
  const [headerImg, setHeaderImg] = useState();

  // 业务场景：线下还款二次确认
  const twiceVerify = {
    content: '请务必确认已转账成功，收到您的转账后系统才能帮您还款',
    buttons: [
      {
        name: '取消',
        type: 'default',
        onClick: () => {
          setTipConfig({});
          onComponentTrack('click_secondary_btn', { bizKey: 'repayment' });
        },
      },
      {
        name: '确认已转账',
        type: 'primary',
        onClick: () => {
          setResultCom(true);
          onComponentTrack('click_main_btn', { bizKey: 'repayment' });
        },
      },
    ],
  };

  // 业务场景：线下还款汇款遇到问题
  const encounterProblem = {
    title: '解决方案',
    content: `方案一：您可尝试汇款到其他账户尝试切换银行账号，重新复制收款姓名、银行账户、开户账户<br>
    <span style="padding-top:10px;display:inline-block">方案二：<a style="color:#1d96e5;text-decoration:none" href="javascript:goToCustomerService()">联系客服还款</a> <br>
    点击线下还款页面右上角在线客服，输入“人工客服”联系客服进行还款<span>`,
    buttons: [
      {
        name: '我知道了',
        type: 'primary',
        onClick: () => {
          setTipConfig({});
        },
      },
    ],
  };

  // 业务场景：挽留弹窗
  const remainPop = {
    content:
      '<div class="remain-content"><div class="remain-content_title">确认离开线下还款吗？</div><div class="remain-content_text"><div>请务必在22点前完成银行转账</div><div>如您已还款，请点击“已完成汇款”</div></div></div>',
    buttons: [
      {
        name: '离开',
        type: 'default',
        onClick: () => {
          onComponentTrack('click_secondary_btn', { bizKey: 'repayment' });
          bizTrack('线下还款页_返回确认弹窗_离开');
          ShuheAPI.popWindow();
        },
      },
      {
        name: '已完成汇款',
        onClick: () => {
          onComponentTrack('click_main_btn', { bizKey: 'repayment' });
          bizTrack('线下还款页_返回确认弹窗_已完成汇款');
          setTipConfig({});
        },
      },
    ],
  };

  // 业务场景：二次进入线下还款
  const onceAgain = {
    content:
    '当前提交的订单中部分已操作过线下还款，请确认是否已使用本人银行卡完成转账，请勿重复提交，若有疑问请咨询客服',
    buttons: [
      {
        name: '稍后再还',
        type: 'default',
        onClick: () => {
          onComponentTrack('click_secondary_btn', { bizKey: 'repayment' });
          bizTrack('线下还款页_重复还款提示弹窗_稍后再还');
          ShuheAPI.popWindow();
        },
      },
      {
        name: '继续还款',
        onClick: () => {
          onComponentTrack('click_main_btn', { bizKey: 'repayment' });
          bizTrack('线下还款页_重复还款提示弹窗_继续还款');
          setTipConfig({});
        },
      },
    ],
  };

    // 业务场景：第一次进入线下还款
    const firstInto = {
      content:
        '转账时请务必使用本人银行账号进行转账，请勿使用他人账号或由他人代为操作转账，否则可能会入账失败',
      buttons: [
        {
          name: '我知道了',
          onClick: () => {
            setTipConfig({});
          },
        },
      ],
    };  

  useEffect(() => {
    // content === '1'表示用户已经预约过线下还款
    if (content === '1') {
      bizTrack(REPAY_CONFIRM_POINT.POINT_606_4);
      setTipConfig(onceAgain);
    }
  }, [content]);

  useEffect(() => {
    if (pi > 1050800) {
      setIsPaste(true);
    }
  }, [pi]);

  useEffect(() => {
    if (resultCom) {
      bizTrack('还款处理中_线下还款处理中_曝光');
    }
  }, [resultCom]);

  const combineData = ({ payee = '', bankNo = '', bankName = '', name = '', mobile = '', accounts }) => {
    if (accounts && accounts instanceof Array && accounts.length > 0) {
      payee = accounts[0].payee;
      bankNo = accounts.map(v => (v?.bankNo && (v.bankNo?.replace instanceof Function)) ? v.bankNo.replace(/(.{4})/g, '$1 ') : '');
      bankName = accounts[0].bankName;
    } else {
      bankNo = (bankNo && bankNo?.replace instanceof Function) ? bankNo.replace(/(.{4})/g, '$1 ') : '';
    }

    return [
    {
      label: '收款姓名',
      value: payee,
    },
    {
      label: '银行账户',
      // value: '1219 1725 5510 402',
      value: bankNo,
    },
    {
      label: '开户账户',
      value: bankName,
    },
    {
      label: '转账金额',
      value: entrance === 'sms' ? '以短信中预约金额为准' : formatNumber(amount / 100, 2, ','),
    },
    {
      label: '转账备注',
      value: `${name || '您的姓名'}+${mobile || '注册手机号'}`,
    },
  ]};

  const initPageData = () => {
    Loading.show('加载中');
    getPublicDescription().then(({ data }) => {
      setNotice(data.description || '');
      setHeaderImg(data.headerUrl);
      if (entrance === 'sms') { // 当为短信时，直接显示静态文案，不获取用户信息
        setDataSource(combineData(data));
        Loading.hide();
        return;
      }
      if (content !== '1') {
        firstInto.content = data.firstAppointPopInfo || firstInto.content;
        setTipConfig(firstInto);
      }

      getCustomer()
        .then(({ data: customData }) => {
          // 姓名和手机号
          const { name, latestMobile: mobile } = customData || {};
          setDataSource(combineData({ ...data, name, mobile, }));
          Loading.hide();
        })
        .catch(({ message }) => {
          setDataSource(combineData(data));
          Toast.info(message);
          Loading.hide();
        });
      Loading.hide();
    });
  };

  useEffect(() => {
    const back = () => {
      onComponentTrack('click_navigation_back');
      bizTrack(REPAY_CONFIRM_POINT.POINT_606_1);
      if (resultCom) {
        ShuheAPI.popWindow();
      } else {
        bizTrack(REPAY_CONFIRM_POINT.POINT_606_2);
        setTipConfig(remainPop);
      }
    };

    if (device.wechat || device.taroIframe) {
      document.title = '线下还款';
    }

    if (device.isInApp) {
      adaptAPI.updateNavigationBar({
        backHandler: back,
        navTitle: '线下还款',
        rightBarItem: {
          label: '在线客服',
          callback: () => {
            onComponentTrack('click_navigation_go', { buttonText: '在线客服' });
            ShuheAPI.openUrl('huanbei://onlineConsult?enterPageId=repayment_public&enterId=1');
          },
        },
      });
    }
  }, [resultCom]);

  useEffect(() => {
    if (device.mpaas) {
      onDevelopTrack(
        `新线下还款页(mpaas)-useEffect执行-用户系统：${
          device.ios ? 'ios' : 'android'
        }-device: ${JSON.stringify(device)}`,
      );
    } else {
      onDevelopTrack(
        `新线下还款页(非mpaas)-useEffect执行-用户系统：${
          device.ios ? 'ios' : 'android'
        }-device: ${JSON.stringify(device)}`,
      );
    }
    bizTrack(`线下还款页_获取页面uid:${userId}`);
    
    bizTrack(REPAY_CONFIRM_POINT.POINT_606_0);

    initPageData();

    // ShuheAPI.pageDidBecomeVisible(() => {
    //   console.log('pageDidBecomeVisible');
    //   initPageData();
    // }, {
    //   once: false,
    // });

  }, []);

  useEffect(() => {
    document.title = resultCom ? '还款结果' : '线下还款';
  }, [resultCom]);

  const selectText = (value) => {
    const element = document.createElement('textarea');
    document.body.appendChild(element);
    element.value = value;
    element.select();
    if (document.execCommand('copy')) {
      document.execCommand('copy');
      Toast.info('复制成功');
      document.body.removeChild(element);
      return true;
    } else {
      Toast.info('当前版本不支持复制功能');
    }
    document.body.removeChild(element);
    return false;
  };

  const onCopyItem = (val) => {
    try {
      val = val instanceof Array ? val.join('') : val;
      const txt = val.replace(/[\s|,]/g, '');
      /**
       * 客户端提供的复制功能 支持的最低版本1050800
       * pasteBoardAndJump
       * pasteText 要复制的文本
       * jumpUrl 想要跳的链接
       * toastText 在跳链接前还能toast一下
       */
      if (isPaste) {
        ShuheAPI.openModule({
          name: 'pasteBoardAndJump',
          params: { pasteText: txt, toastText: '复制成功'}
        });
      } else {
        selectText(txt);
      }
    } catch (error) {
      console.log(error);
    }
  };

  const getAccount = () => (
    <div className={`${preCls}-account-box`}>
      <div className={`${preCls}-account-box_title`}>请使用本人银行卡转账还款</div>
      {dataSource.map((itm, index) => (
        <div key={index}>
          {itm.label === '收款姓名' ?// eslint-disable-line
            (<div className={`${preCls}-account-box_list ${preCls}-account-box_list-twolines`}>
              <span className="list-label list-label-twolines">{itm.label}</span>
              <div className="list-value">
                <div>{itm.value}</div>
                {/* iphone图片和后面的文案不垂直居中，去掉alignItems后居中 */}
                <div className="safe-area" style={po === 'i' ? {} : { alignItems: 'center' }}><img alt="" src={publicSafeImg} /><span className="safe">官方账户，请放心转账</span></div>
              </div>
              <div className="list-btn" onClick={() => onCopyItem(itm.value)}>
                复制
              </div>
            </div>)
            : itm.label === '银行账户' && itm.value instanceof Array && itm.value.length > 1 ?
            (<div className={`${preCls}-account-box_list  ${preCls}-account-box_list-twolines`}>
              <div className="list-label list-label-twolines">{itm.label}</div>
              <div className="cardno-area">
                <span className="card-chooseone">请选择以下任一账号转账</span>
                {
                  itm && itm.value && itm.value.length && itm.value.map((v, idx) => <React.Fragment>
                    <div>
                      <span className="list-value"><span className="card-tip">账号{idx + 1}：</span>{v}</span>
                      <span className="list-btn" onClick={() => {
                        onCopyItem(v);
                      }}>
                        复制
                      </span>
                      {idx !== itm.value.length - 1 && (
                        <div className={`${preCls}-account-box_shortline shortline`} />
                      )}
                    </div>
                  </React.Fragment>)
                }
              </div>
            </div>) : (<div className={`${preCls}-account-box_list`}>
            <span className="list-label">{itm.label}</span>
            <span className={`list-value ${itm.label.includes('转账备注') ? 'rr-mask' : ''}`}>{itm.value}</span>
            <div className="list-btn" onClick={() => onCopyItem(itm.value)}>
              复制
            </div>
          </div>)}
          {index !== dataSource.length - 1 && (
            <div className={`${preCls}-account-box_shortline`} />
          )}
        </div>
      ))}
    </div>
  );

  return (
    <div className={preCls}>
      {!resultCom && dataSource.length > 0 && (
        <div>
          {headerImg && <img alt="" src={headerImg} className={`${preCls}-head-img`} />}
          <div className={`${preCls}-account`}>{getAccount()}</div>
          <div className={`${preCls}-space`} />
          <div
            className={`${preCls}-notice`}
            dangerouslySetInnerHTML={{ __html: notice }} />
          {(!entrance || entrance !== 'sms') && (<div className={`${preCls}-btn-box`}>
          <button
                className={`${preCls}-btn problem`}
                onClick={debounce(() => {
                  bizTrack(REPAY_CONFIRM_POINT.POINT_606_9);
                  setTipConfig(encounterProblem);
                })}
              >
                汇款遇到问题
              </button>
            <button
              className={`${preCls}-btn`}
              onClick={debounce(() => {
                bizTrack(REPAY_CONFIRM_POINT.POINT_606_6);
                setTipConfig(twiceVerify);
              })}
            >
              我已完成汇款
            </button>
          </div>)}
          <ModalTip
          className={JSON.stringify(tipConfig) === JSON.stringify(encounterProblem) ? 'problemTip' : ''}
            {...tipConfig}
            visible={Object.keys(tipConfig).length > 0} />
        </div>
      )}
      {resultCom && <PublicResult Loading={Loading} />}
    </div>
  );
};

export default App;
