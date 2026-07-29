import './style.less';

import { Loading, Toast } from '@shuhecomp/polyfill-js';
import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import { eventInterceptor, parseUrl } from '@shuhejs/utils';
import React, {
  Fragment,
  useCallback,
  useEffect,
  useMemo,
  useRef,
  useState,
} from 'react';

import { onlineConsultIcon } from '@/images/commonIcon';
import adaptAPI from '@/lib/adaptAPI';
import ComponentTrack, {
  componentTrackSwitchInit,
} from '@/lib/component-track/componentTrack';
import confplus from '@/services/confplus';
import { useTrack } from '@/utils';
import { composeParams } from '@/utils/composeParams';
import {
  EVENT_TYPE,
  FLOW_TRACK_EVENTS,
  flowTrack,
  TRACK_FIELD,
} from '@/utils/flowTrack';
import { getAppInstallStatus } from '@/utils/native-lib';
import { debounce, formatNumber, initBackFunc } from '@/utils/repaymentUtils';

import { NEW_CONFIRM_EVENT, REPAY_CONFIRM_POINT } from '../buriedPoint';
import {
  ModalTip,
  ModalWechatPay,
  RepayDetail,
  RepayVcode,
} from '../components';
import {
  DISABLE_CONTENT,
  ENJOY_PAY,
  LOCAL_STORAGE_KEYS,
  REPAY_SCENE,
  REPAY_WAY,
} from '../contant';
import {
  ARROW_ICON,
  BLUEARROW_ICON,
  checkedBlueIconV2,
  MAYIPAY_ICON,
  OVERREOAY_ICON,
  PUBLICREPAY_ICON,
  TIP_ICON,
  uncheckedAllBlueIconV2,
  uncheckedIconV2,
  WECHAT_ICON,
} from '../img';
import {
  checkRepayIsH5,
  getCard,
  getConfirmResult,
  getMemory,
  getRepayTrial,
  savePublic,
  sendVcode,
  submitRepay,
} from '../services';
import { bizTrack, checkBinding, onDevelopTrack } from '../util';
import { ClientTrack } from '../util/client-track';
import CardListPopup from './components/HalfPopup/CardListPopup';
import CouponPopup from './components/HalfPopup/CouponPopup';
import MobileVcodePopup from './components/HalfPopup/MobileVcodePopup';
import RepayVcodeV2 from './components/RepayVcodeV2';
import {
  defaultPayWayList,
  FAILED_MAP,
  INPUT_AMOUNT_HASH_FLAG,
  ORDER_UNLOCKED,
  SUCCESSED_MAP,
  TYPE_MAP,
  UNDONE_MAP,
  ViewNames,
} from './constants';
import { useAmcRepayment } from './hooks/useAmcRepayment';
import { useContractAgreement } from './hooks/useContractAgreement';
import { useGoResultPage } from './hooks/useGoResultPage';
import { useRepayVcodeFlow } from './hooks/useRepayVcodeFlow';
import { REPAYMENT_CONFIRM_PAGE_EXTRA_TRACK_POINT } from './trackPoint';
import {
  goPendingPayPage,
  handlePendingStatus,
  handleRepayState,
  handleStorageMemory,
} from './utils';
import { checkDefaultRepayTool } from './utils/checkDefaultRepayTool';
import { isNeedVcodeRepayWay } from './utils/isNeedVcodeRepayWay';
import ExceedRepay from './views/ExceedRepay';
import FreeRepay from './views/FreeRepay';

eventInterceptor.init();
componentTrackSwitchInit();
const { onComponentTrack } = ComponentTrack;

const prefixCls = 'repayment-confirm-new';

let failMessage = '';

const logger = window?.head?.getLogger(`${window?.head?.CONTEXT_PATH}logging`);
// 支付方式对应的本地图标
const PAYWAY_MAP = {
  [REPAY_WAY.debit]: OVERREOAY_ICON,
  [REPAY_WAY.alipay]: MAYIPAY_ICON,
  [REPAY_WAY.wechat]: WECHAT_ICON,
  [REPAY_WAY.public]: PUBLICREPAY_ICON,
};

function App() {
  const track = useTrack(REPAYMENT_CONFIRM_PAGE_EXTRA_TRACK_POINT.PAGE_NAME);

  const allParams = composeParams();
  const {
    confirmKey = '',
    p_u: pu,
    // channel = '',
    billtype,
    repayToken: resultFailToken = '',
    displayReserve = false,
    source = '',
  } = allParams;

  const [dataSource, setDataSource] = useState({});
  const [cardDataSource, setCardDataSource] = useState([]);
  const [couponDataSource, setCouponDataSource] = useState([]);
  const [vcodeDataSource, setVcodeDataSource] = useState({});
  const [repayResultDataSource, setRepayResultDataSource] = useState({});

  const [repayWay, setRepayWay] = useState();
  const [cardInfo, setCardInfo] = useState({});
  const [defaultCardInfo, setDefaultCardInfo] = useState({});

  const [overpaySelect, setOverpaySelect] = useState(false);

  const [couponInfo, setCouponInfo] = useState(null);

  const [couponVisible, setCouponVisible] = useState(false); // 优惠券使用弹窗展示

  const [vcode, setVcode] = useState('');
  const [vcodeErrorMsg, setVcodeErrorMsg] = useState('');

  const [tipConfig, setTipConfig] = useState({});
  const [debitDisable, setDebitDisable] = useState(false);

  const [publicData, setPublicData] = useState({});
  const [btnDisable, setBtnDisable] = useState(false);

  const [foldRepayWayGroupExpand, setFoldRepayWayGroupExpand] = useState(false);
  const [foldOtherRepayWayGroupExpand, setFoldOtherRepayWayGroupExpand] =
    useState(false);

  const amountRef = useRef(null);

  const submitRef = useRef(false);
  const cardIdSendVcodeWithRef = useRef(''); // 发送动码时使用的银行卡，如果卡列表刷新，需再次选中此卡

  const saveCheckRepayParams = useRef({}); // 获取页面渲染数据的接口提交参数

  const repayOrderTypeCache = useRef(''); //

  const payWayListPast = useRef(null); // 记录上一次的支付方式列表

  const [payWayList, setPayWayList] = useState(defaultPayWayList);

  const vcodeParamsBizSerialId = useRef('');

  // 记录 用户手机是否已安装了微信应用。 默认用户已安装
  const wechatAppInstalled = useRef(true);

  // App、小程序、公众号等多个渠道的的待还列表页、借还记录详情页等多个页面都可以直接跳转到此页面，本期增加灵活还款和逾期还款功能，
  // 为了减少改动范围，灵活还款功能放在此页面中。进入页面后通过getMemory接口获取到数据后，根据数据中的repayOrderType字段值
  // 判断是展示输入还款金额视图（灵活还款、逾期还款）还是确认还款视图。
  const [viewName, setViewName] = useState(ViewNames.LOADING);

  const [banExpand, setBanExpand] = useState(false);
  const [banExpandTips, setBanExpandTips] = useState('');
  const [showTipModal, setShowTipModal] = useState(false);
  const [tipModalConfig, setTipModalConfig] = useState({});

  // 协议勾选
  const { agreeContract, needShowContract, onAgreeContractChange } =
    useContractAgreement({ payWayList, repayWay });

  // overpayment 溢缴款; repayAmount 还款金额
  const {
    repayAmount,
    productType,
    overpayment = {},
    registerMobile,
    thirdPayList = [],
    // thirdPayTypeList = [],
    billCycleList,
    reverseRepay: reverseRepayData,
  } = dataSource;
  const { overpaymentAmount, overpaymentIconUrl } = overpayment;

  const isSpecialAsset = dataSource.vcodePostVerify;

  // 拆分金额展示
  const { buttonText } = useAmcRepayment({ dataSource });

  const updateView = (nextViewName) => {
    setViewName(nextViewName);
  };

  /** 获取用户手机里 微信的安装状态 */
  useEffect(() => {
    getAppInstallStatus({ appName: 'weixin' }).then((resp) => {
      if (resp?.code === 0) {
        wechatAppInstalled.current = false;
      }
    });
  }, []);

  useEffect(() => {
    bizTrack('还款确认页_新_页面曝光', {
      eventType: '$show',
      eventKey: '4a653edb-bab4-4baf-a5ef-fe6c0880cb73',
      version: '改版后支付确认页_第三方支付改造',
    });

    const urlParams = composeParams();
    failMessage = urlParams?.failMessage;

    flowTrack({
      eventName: FLOW_TRACK_EVENTS.PAYMENT_PAGE_SHOW,
      eventType: EVENT_TYPE.SHOW,
      [TRACK_FIELD.USER_ID]: urlParams?.uid,
      [TRACK_FIELD.ORDER_ID]: urlParams?.[TRACK_FIELD.ORDER_ID],
    });
  }, []);

  useEffect(() => {
    let repayToolTypeList = [];
    if (payWayList && payWayList?.length) {
      repayToolTypeList = payWayList?.map((item) => {
        // 需要额外判断支付方式是不是可用状态，如第三方支付需要包含thirdPayData；溢缴款有独立栏位不展示；对公还款需要包含reverseRepayData。
        let payWayVisibleTag = true;
        const thirdPayData = thirdPayList?.find(
          (tp) => tp.repayWay === item.type,
        ); // 第三方支付方式详情find
        switch (item.type) {
          case 'overpayment':
            payWayVisibleTag = false;
            break;
          case 'reverseRepay':
            if (
              reverseRepayData &&
              reverseRepayData?.available // eslint-disable-line
            ) {
              // 可用
            } else {
              payWayVisibleTag = false;
            }
            break;
          case 'ALIPAY':
            if (thirdPayData && !device.weWebview && !device.taroIframe) {
              // 可用
            } else {
              payWayVisibleTag = false;
            }
            break;
          case 'WECHAT': // 第三方支付-微信支付 在微信小程序可用
            if (thirdPayData) {
              // 可用
            } else {
              payWayVisibleTag = false;
            }
            break;
          default:
            break;
        }
        return payWayVisibleTag ? item?.type : '';
      });
    }
    repayToolTypeList = repayToolTypeList?.filter((itm) => itm);
    onDevelopTrack('支付方式变动时-记录下来的支付方式列表', {
      data: JSON.stringify(repayToolTypeList),
    });
    payWayListPast.current = repayToolTypeList;
  }, [payWayList, reverseRepayData, thirdPayList]);

  useEffect(() => {
    if (viewName !== ViewNames.LOADING) {
      document.title =
        viewName === ViewNames.FREE_REPAY || viewName === ViewNames.EXCEED_REPAY
          ? '输入还款金额'
          : '收银台';
      device.isInApp && updateNav();
    }
  }, [viewName]);

  useEffect(() => {
    // 判断是“还款确认页面”点击“修改金额”按钮打开“输入还款金额页面”（同一个页面的2个视图切换，不存在真正的页面跳转），
    // 然后在“输入还款金额页面”点击返回这种场景。通过hash机制来实现这种场景下的后退能力（视图切换而非完全退出页面）
    window.addEventListener('hashchange', (event) => {
      const { oldURL = '', newURL = '' } = event || {};
      if (
        oldURL.indexOf(INPUT_AMOUNT_HASH_FLAG) > -1 &&
        newURL.indexOf(INPUT_AMOUNT_HASH_FLAG) === -1
      ) {
        updateView(ViewNames.CONFIRM);
        bizTrack(REPAY_CONFIRM_POINT.AMOUNT_BACK);
      }
    });
  }, []);

  /**
   * 获取手机号
   */
  const getMobile = () => cardInfo?.mobile || registerMobile;

  const onTipShow = (content) => {
    const config = {
      content,
      buttons: [
        {
          name: '我知道了',
          onClick: () => {
            setTipConfig({});
            onComponentTrack('click_main_btn', { bizKey: 'repayment' });
            bizTrack(REPAY_CONFIRM_POINT.POINT_20, { reason: content });
          },
        },
      ],
    };
    setTipConfig(config);
  };

  const initData = (data, noSwitchView) => {
    setDataSource(data);
    const {
      debit = {},
      cards: card1 = [],
      overpayment: overpaymentSession = {},
      reverseRepay: orgReverseRepay = {},
      concealBindEntry = false,
      concealEntryTips = '',
      notExistRepayCardTips = '',
      repayTool = [],
      repayToken = '',
      repayToolStyle = {},
      thirdPayList: realThirdPayList = [],
    } = data;
    const { cards: card2 = [] } = debit;
    const cards = card1.length ? card1 : card2;

    setCardDataSource(cards);
    setBanExpand(concealBindEntry);
    setBanExpandTips(concealEntryTips);

    setFoldRepayWayGroupExpand(!repayToolStyle?.recommendSetFold);
    setFoldOtherRepayWayGroupExpand(!repayToolStyle?.otherSetFold);

    if (repayToken) {
      vcodeParamsBizSerialId.current = repayToken;
    }

    if (repayTool.length) {
      setPayWayList(checkDefaultRepayTool(repayTool));
    }

    // 若资方的卡列表为空且有返回提示文案则弹窗提示用户
    if (cards.length === 0 && notExistRepayCardTips) {
      setShowTipModal(true);
      const modalConfig = {
        content: notExistRepayCardTips,
        buttons: [
          {
            name: '我知道了',
            onClick: () => {
              setTipModalConfig({});
              setShowTipModal(false);
            },
          },
        ],
      };
      setTipModalConfig(modalConfig);
    }

    // fix - 修改支付方式初始化方式；同时去除客服入口置否对公还款 defaultSelected 逻辑，仅依据 repayTool 的 defaultChosen 选中 支付方式
    let reverseRepay = { ...orgReverseRepay };
    if (
      Object.keys(reverseRepay).length > 0 &&
      !!repayTool?.find((tool) => tool.type === 'reverseRepay')
    ) {
      reverseRepay = {
        ...reverseRepay,
        defaultSelected: repayTool?.find((tool) => tool.type === 'reverseRepay')
          ?.defaultChosen,
      };
    }
    setPublicData(reverseRepay);
    if (Object.keys(reverseRepay).length > 0 && reverseRepay.defaultSelected) {
      setRepayWay(REPAY_WAY.public);
    } else {
      // 依据repaytool中的defaultChosen选中默认支付方式(当device.weWebview || device.taroIframe时无第三方，直接选debit)
      const thisTools = checkDefaultRepayTool(repayTool);
      const defaultChosenWay = thisTools?.find((item) => item?.defaultChosen);
      let realRepayWay = REPAY_WAY.debit;
      if (defaultChosenWay) {
        const thisWay = Object.keys(TYPE_MAP)?.find(
          (key) => TYPE_MAP[key] === defaultChosenWay?.type,
        );
        if (thisWay) {
          // 如果设置的是第三方的支付方式，那么需要(兜底逻辑):判断当前是否有该渠道的支付方式可用，不可用时设置为debit方式
          if ([REPAY_WAY.alipay, REPAY_WAY.wechat].includes(thisWay) > -1) {
            if (realThirdPayList?.find((item) => item?.repayWay === thisWay)) {
              // 二次兜底， 对于支付宝需要判断环境 && !device.weWebview && !device.taroIframe ；
              if (
                thisWay === REPAY_WAY.alipay &&
                !device.weWebview &&
                !device.taroIframe
              ) {
                realRepayWay = thisWay;
              }
              if (thisWay === REPAY_WAY.wechat) {
                realRepayWay = thisWay;
              }
            }
          } else {
            realRepayWay = thisWay;
          }
        }
      }
      setRepayWay(realRepayWay);
    }

    const isDebitDis = cards.filter((itm) => itm.available === false);
    setDebitDisable(isDebitDis.length === cards.length);
    setOverpaySelect(overpaymentSession.defaultSelected);

    if (noSwitchView) {
      return;
    }
    // 根据字段repayOrderType值是来判断打开页面后是展示输入还款金额视图（灵活还款、逾期还款）还是确认还款视图
    // 输入还款金额视图输入完金额提交后会继续调用initData方法，此时应该直接呈现还款确认视图，无需再做下面判断
    // 有failMessage说明是从提交还款结果页出错后返回的，保持展示确认提交视图
    if (data.repayOrderType === 'FREE_REPAY_DATE_AFTER_TODAY' && !failMessage) {
      setViewName('FREE_REPAY');
    } else {
      setViewName('CONFIRM');
    }
  };

  const onPublicTip = (data) => {
    const { content = '', nextPage = false } = data;
    const { reverseRepay = {} } = dataSource;

    const linkRes = () => {
      let url = `${window?.location?.origin}${
        window?.head?.CONTEXT_PATH
      }repayment-public?content=${
        content.length > 0 ? 1 : 0
      }&amount=${repayAmount}`;

      if (device.mpaas) {
        url = `huanbei://mPaaS/repaymentPublic?content=${
          content.length > 0 ? 1 : 0
        }&amount=${repayAmount}`;
      }

      device.isInApp
        ? ShuheAPI.openUrl(url)
        : ShuheAPI.openUrl(url, null, {
            replace: !device.weWebview && !device.taroIframe,
          });
    };

    const config = {
      content,
      buttons: [
        {
          name: '我知道了',
          onClick: () => {
            setTipConfig({});
            onComponentTrack('click_main_btn', { bizKey: 'repayment' });
            bizTrack(REPAY_CONFIRM_POINT.POINT_20, { reason: content });
            if (!nextPage) {
              const newData = {
                ...dataSource,
                reverseRepay: {
                  ...reverseRepay,
                  available: false,
                  defaultSelected: false,
                },
              };
              initData(newData, true);
              return false;
            }
            linkRes();
          },
        },
      ],
    };
    !nextPage ? setTipConfig(config) : linkRes();
  };

  const refreshCardList = async () => {
    // 使用还款确认页入口提交的参数获取银行卡
    const hasCheckRepayParams =
      Object.keys(saveCheckRepayParams.current).length > 0;
    try {
      if (hasCheckRepayParams) {
        const newParams = {
          ...saveCheckRepayParams.current,
          supportPayTypeList: payWayListPast.current || [],
        };
        const { data: pageData } = await checkRepayIsH5(newParams);
        const { cards: card1 = [], debit = {}, repayTool = [] } = pageData;
        const { cards: card2 = [] } = debit;
        const cards = card1.length ? card1 : card2;
        setCardDataSource(cards);
        // 更新银行卡debit方式可用状态
        const isDebitDis = cards.filter((itm) => itm.available === false);
        setDebitDisable(isDebitDis.length === cards.length);
        // 支付方式更新
        setPayWayList(checkDefaultRepayTool(repayTool));
      } else {
        // 兼容还未改造过的还款确认页入口
        const { data = {} } = await getCard();
        setCardDataSource(data.debitCardList);
      }
    } catch (e) {
      checkBinding(e);
    }
  };

  const updateNav = () => {
    const isFreeRepayView = viewName === ViewNames.FREE_REPAY;

    if (isFreeRepayView) {
      bizTrack('输入还款金额页_在线客服_元素曝光', {
        eventType: '$show',
        eventKey: '8856e4bb-7c6a-415d-8d7f-0e4d100eb6c9',
      });
    }

    const backHandler = () => {
      onComponentTrack('click_navigation_back');
      adaptAPI.callbackToInvokeModule();
    };
    const extraPra = {};
    if (device.android) {
      extraPra.imageName = 'icon_p2p_kefu';
    }
    if (device.ios || device.hos) {
      extraPra.label = `<img width=18 height=18 src="data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAADYAAAA2CAYAAACMRWrdAAAACXBIWXMAACE4AAAhOAFFljFgAAAAAXNSR0IArs4c6QAAAARnQU1BAACxjwv8YQUAAARHSURBVHgB7VpLbtswEB3bQdBdvc2q6q67yvmsq5yg8QnqnCDOCeKcoPYJ4pwgyqpLK7sA+cA5QdVVlnXX+bhvCgqgKUomJQqRUT9AkDWiZL4ZkvOhiNZYoxZoUAXwfb/NJxxeTrMYx2wKUAVwRozJNJvNo0ajEeAysHg0xhG9vLycgmNMjlCamESoj8s2lUMIgscuCLaoBEAqaLVaP0DqAJfvqDw+QUn9ra0tenx8vKISKGyxnZ2dI5yGeW3m8/kMp5nmVhvKWGbd8d3d3SEVRCFi29vbJ+jYION2BEKXm5ub4fX1dZz1Dh7CsHaAn2ztbxnNCpOzJgZLcUcuVDnIxBhGh7e3txFZAiQ9kByQhiAUOMQ7j8kSVsREByaUXsbPMen7mPQzKgGMhD6IfFflkO3bKsyKGKx1hlNPEZ9juPTIEUCuByJnijiG4jo2imuaNmRrkUKKhx9bihzi/v5+jNNIEXsY5j2ygDExXoZVGYZlt+zw0wHKGrDSZBms+JUsYExM8+Lo5uamknBIKEu1WtDpdD6QIYyIiWHoyTJo9JwqxOvr61iVQbldMoQRMQw5X/PHEVUIYbVIloHYZ8PHlxNjR6p54cxlwJoFKO8XpbrjG8WjG1k3RBx4gp8Bhp162/mCoQMUGisiH336DbczRZ9GYgXVQmsxDpmEIw6onvDZ14HgJMuCKWJL4sC6gUfVhe7GAjFe/VaIVIJgd3c3UIULxOCEA82DI0r7lLcCz61UQAxZKnhWh6KnXEeIA/sir6oDZlgwhlgtVR/qqQ2NI49Vw5rYqmFNbNXw3xLzqYaAv32/rI0aBMfKdRvx2E+N/E0Af+pxfEhKDAv5g9p2wWJwfCGlI3ePahIMI9zzSNMX9DtVuF0gxsmdLmSpM0BWu5mRmmOc4whyeWFURDUAk0K9caC7p000OR5DpB8iJeDK1BcSiwjHjHjZlHdEyAAiV+LUggtBnujM9Pn5+QpaDqkAuHqFd1ziCPOKqJVs/DFEBs6FTy+jCXcwtySO3HCINkeSiIPyfTJAJX5MysC9nGYetD/BKpe1IaEr3vwhQzgnxpsWlsnqeG9vL+Uvk2Esy6CIiAxRhcVSmwoinxvjCNUKLwPLdeoZOOEDTbuIDOGUGM8r0uzEoEMfeZ8LRxe/eY6oFeSA62qyAFY/ka9ZITYb8U6JqaWFZNNCru+zz4Gsm/csz1FKK+iUbPpCDsEhj3wNrT/oNi2EQ1W1/6+MxouJOkdZQXk1RB2qju6XBqsyxAo51tyyshbDKTF2voooEBsaCxAydU5lkRrZWovheo6lJjf7M3lhEI57onnc08g4yhlQATiPPHRphUAy10w/cmFS+0U3FjfIMdCZQ1huIlIMGTZf7Yy4nkkl4Hzx4BWPfZXOERsg4i8EypJiVBkEZ367ISPJGEQKEpEjVEYsQfIFjvBx8nCMIZ8+PT3FVWzQr7FGTfAX+OXMqLjYqFUAAAAASUVORK5CYII="/>`;
    }

    if (device.innerVersion > 1053399) {
      delete extraPra.imageName;
      delete extraPra.label;
      extraPra.imageUrl = onlineConsultIcon;
    }

    adaptAPI.updateNavigationBar({
      backHandler,
      navTitle: document.title || '收银台',
      rightBarItem: {
        // label: `<img width=18 height=18 src="https://static02.sit.yxmarketing01.com/materialcenter/c4334aa7-42d0-4973-bffb-6a67a21e05e3.png" alt="客服"/>`,
        ...extraPra,
        callback: () => {
          onComponentTrack('click_navigation_go', { buttonText: '在线客服' });
          bizTrack(REPAY_CONFIRM_POINT.POINT_1);
          if (isFreeRepayView) {
            bizTrack('输入还款金额页_在线客服_元素点击', {
              eventType: '$click',
              eventKey: '49eafc3f-cd18-4c53-9dcf-ff270e8f5971',
            });
          }
          ShuheAPI.openUrl(
            'huanbei://onlineConsult?enterPageId=repayment_confirm&enterId=1',
          );
        },
      },
    });
  };

  /**
   * 处理第三方支付相关回调的状态和方法
   * thirdPayStateParamsRef：
   *    查询状态所需参数，在页面状态更新时同步
   *    其中，repayStausMap通过confplus获取，需与taroweb同步
   * handlePendingStatus：
   *    查询第三方支付状态的方法
   * handleRepayState：
   *    依据第三方支付状态执行不同的回调
   * isEnterThirdPayPendingPageRef:
   *    是否进入了第三方支付待支付页面，用来限制“查询状态回调”的触发
   * pollingReleteRef:
   *    轮询相关状态
   *    (isOverTime:是否超时)
   *    (fetchTimer:计时器)
   * countPendingPageTimeRef:
   *    记录进入待支付页面的时间，以便在未支付状态下再次进入待支付页面时 传入时间，扣除倒计时
   */
  const isEnterThirdPayPendingPageRef = useRef(false);
  const pollingReleteRef = useRef({
    isOverTime: false,
    fetchTimer: null,
  });
  const countPendingPageTimeRef = useRef({
    countTime: 0,
    countInterval: null,
  });
  const changeEnterPayPengingStatus = () => {
    isEnterThirdPayPendingPageRef.current = true;
    /* 进入了第三方支付待支付页面，开始计时, 先清除之前的计时器 */
    clearInterval(countPendingPageTimeRef.current.countInterval);
    const timer = setInterval(() => {
      countPendingPageTimeRef.current.countTime += 1;
    }, 1000);
    countPendingPageTimeRef.current.countInterval = timer;
  };
  const changeCountPendingPageTime = () => {
    clearInterval(countPendingPageTimeRef.current.countInterval);
    countPendingPageTimeRef.current = {
      countTime: 0,
      countInterval: null,
    };
  };
  const changePollingReleteStatus = (statusObj) => {
    pollingReleteRef.current = {
      ...pollingReleteRef.current,
      ...statusObj,
    };
  };
  const thirdPayStateParamsRef = useRef({
    data: null,
    repayToken: null,
    payWay: null,
    repayStausMap: {
      successMap: SUCCESSED_MAP,
      failedMap: FAILED_MAP,
      undoneMap: UNDONE_MAP,
      orderUnlocked: ORDER_UNLOCKED,
    },
    actions: {
      changeEnterPayPengingStatus,
      changePollingReleteStatus,
      changeCountPendingPageTime,
    },
    pollingReleteStatus: pollingReleteRef.current,
    countPendingPageTime: countPendingPageTimeRef.current,
  });
  /*
    当dataSource.repayToken 或 repayWay 更新时，同步更新 thirdPayStateParamsRef, 供第三方支付回调使用
  */
  useEffect(() => {
    thirdPayStateParamsRef.current.repayToken = dataSource?.repayToken;
    thirdPayStateParamsRef.current.payWay = repayWay;
  }, [dataSource, repayWay]);
  /*
    初始化时查询状态映射列表，更新 thirdPayStateParamsRef, 供第三方支付回调使用
  */
  useEffect(() => {
    confplus
      .get('pending_repay_page_status_mapping')
      .then((config) => {
        thirdPayStateParamsRef.current.repayStausMap = {
          ...thirdPayStateParamsRef.current.repayStausMap,
          ...config,
        };
      })
      .catch((err) => {});
  }, []);
  /*
    执行第三方状态查询回调
  */
  const handleThirdPayStatus = () => {
    if (isEnterThirdPayPendingPageRef.current) {
      /*
        触发回调后，需要重置该状态
      */
      isEnterThirdPayPendingPageRef.current = false;
      handlePendingStatus(
        {
          ...thirdPayStateParamsRef.current,
        },
        handleRepayState,
      );
    }
  };

  useEffect(() => {
    onDevelopTrack('新还款支付页面(含待支付中间页)', {
      data: JSON.stringify(allParams),
    });
    if (device.mpaas) {
      onDevelopTrack(
        `新还款确认(含中间页逻辑)页(mpaas)-用户系统：${
          device.ios ? 'ios' : 'android'
        }-device: ${JSON.stringify(device)}`,
      );
    } else {
      onDevelopTrack(
        `新还款确认(含中间页逻辑)页(非mpaas)-用户系统：${
          device.ios ? 'ios' : 'android'
        }-device: ${JSON.stringify(device)}`,
      );
    }
    if (device.wechat || device.taroIframe) {
      document.title = '收银台';
    }

    if (device.isInApp) {
      const onBack = () => {
        onComponentTrack('click_navigation_back');
        adaptAPI.callbackToInvokeModule();
      };

      updateNav();

      initBackFunc(onBack);
      const addCallbackTimer = setTimeout(() => {
        adaptAPI.pageDidBecomeVisible(() => {
          refreshCardList();
          handleThirdPayStatus();
        });
        if (addCallbackTimer) {
          clearTimeout(addCallbackTimer);
        }
      }, 1500);
    } else if (device.weWebview || device.taroIframe) {
      localStorage.removeItem('INTO_REPAYMENT_RESULT');
      const addCallbackFun = () => {
        ShuheAPI.pageDidBecomeVisible(
          () => {
            const dataTransfer = JSON.parse(
              localStorage.getItem('repayment_cross_page_data_transfer'),
            );
            localStorage.removeItem('repayment_cross_page_data_transfer');
            if (
              dataTransfer &&
              dataTransfer.data &&
              dataTransfer.timeout > Date.now()
            ) {
              bizTrack(
                NEW_CONFIRM_EVENT.POINT_8.eventName,
                NEW_CONFIRM_EVENT.POINT_8,
              );
              // 失败返回，刷新页面
              location.replace(dataTransfer.data);
            } else {
              // 刷新卡列表
              refreshCardList();
              handleThirdPayStatus();
            }
            // 有dataTransfer数据，且failMessage非空，解析数据赋值failMessage
            // 下文要根据failMessage决定是否弹挽留弹窗
            if (dataTransfer?.data && !failMessage) {
              const { queryObj = {} } = parseUrl(dataTransfer?.data);
              failMessage = queryObj.failMessage || '';
            }
            // 如果是从结果页（点左上角返回或侧滑）回到当前页面，则本页面调用返回回到上一个页面
            const item = localStorage.getItem('INTO_REPAYMENT_RESULT');
            if (item) {
              localStorage.removeItem('INTO_REPAYMENT_RESULT');
              !failMessage && ShuheAPI.popWindow(); // 如果结果页通过带着报错信息进入此页面，则不返回
            }
          },
          { once: false },
        );
      };
      const addCallbackTimer = setTimeout(() => {
        addCallbackFun();
        if (addCallbackTimer) {
          clearTimeout(addCallbackTimer);
        }
      }, 1500);
    }
  }, []);

  useEffect(() => {
    if (Object.keys(publicData).length > 0) {
      bizTrack(REPAY_CONFIRM_POINT.POINT_605_0);
    }
  }, [publicData]);

  useEffect(() => {
    const isCardAllFalse = cardDataSource.filter(
      (itm) => itm.available === false,
    );
    const isPublicFalse = publicData.available === false;
    const isThird = thirdPayList.length;
    if (isThird === 0 && Object.keys(dataSource).length > 0) {
      // (有储蓄卡都不可点击 || 无储蓄卡) && 无线下还款或线下还款不可点击
      if (
        ((isCardAllFalse.length > 0 && debitDisable) ||
          cardDataSource.length === 0) &&
        (Object.keys(publicData).length === 0 || isPublicFalse)
      ) {
        setBtnDisable(true);
      } else {
        setBtnDisable(false);
      }
    } else {
      setBtnDisable(false);
    }
  }, [dataSource, cardDataSource, publicData, thirdPayList, debitDisable]);

  const goResultPage = useGoResultPage();

  const handleAliPay = (data) => {
    /* ** 第三方支付逻辑全部迁到待支付中间页 ** */

    // 支付宝支付-第三方支付，进入“待支付”中间页
    device.isInApp
      ? handleStorageMemory(
          { data, repayToken: dataSource?.repayToken || '' },
          (key) => {
            goPendingPayPage(key, REPAY_WAY.alipay, data?.repayApplyNo);
            /*
              标志进入了第三方支付待支付页
            */
            changeEnterPayPengingStatus();
          },
        )
      : onTipShow('当前环境不支持支付宝还款');
  };

  useEffect(() => {
    let memoryDataSource = {};
    function h5GetMemory() {
      const sendConfirmTrack = (orderInfoList = []) => {
        const extraTrackData = {
          order_no: '',
          stage_no: [],
        };

        orderInfoList.forEach((orderInfo) => {
          extraTrackData.order_no = orderInfo.orderNo;
          extraTrackData.stage_no.push(orderInfo.pendingNo);
        });

        const originTrackExtraData =
          REPAYMENT_CONFIRM_PAGE_EXTRA_TRACK_POINT.REPAY_AMOUNT_EXPOSURE.extraData(
            extraTrackData,
          );

        track({
          eventKey:
            REPAYMENT_CONFIRM_PAGE_EXTRA_TRACK_POINT.REPAY_AMOUNT_EXPOSURE.key,
          eventType:
            REPAYMENT_CONFIRM_PAGE_EXTRA_TRACK_POINT.REPAY_AMOUNT_EXPOSURE.type,
          behaviorName:
            REPAYMENT_CONFIRM_PAGE_EXTRA_TRACK_POINT.REPAY_AMOUNT_EXPOSURE.value(),
          eventParams: device.mpaas ? originTrackExtraData : undefined,
          ...originTrackExtraData,
        });
      };

      // 获取缓存数据
      Loading.show('加载中');
      getMemory(confirmKey)
        .then(({ data: result }) => {
          const { key = '{}', submitParams = '{}' } = result;
          logger?.log(`缓存中获取的key对应值为：${pu}-${key}`);
          memoryDataSource =
            JSON.parse(key) ||
            JSON.parse(
              window.localStorage.getItem(LOCAL_STORAGE_KEYS.confirm),
            ) ||
            {};
          Loading.hide();

          saveCheckRepayParams.current = JSON.parse(submitParams) || {};
          /**
           * Added by adam at 20211213
           * 在loanweb/rsrc/src/repayment/index/index.jsx页面，偷加了trackMap
           * 进入结果页后再删除。以做到无缝偷加
           * */
          const { trackMap, trialSubType } = memoryDataSource;
          repayOrderTypeCache.current = trialSubType;
          delete memoryDataSource.trackMap;
          ClientTrack.finish(trackMap, memoryDataSource.repayToken);

          const orderInfoData = memoryDataSource?.repaymentList || [];
          sendConfirmTrack(orderInfoData);

          if (Object.keys(memoryDataSource).length > 0)
            initData(memoryDataSource);
        })
        .catch(() => {
          Loading.hide();
        });
    }
    if (failMessage) {
      // 失败状态接口取提交页面参数
      Loading.show('加载中');
      getConfirmResult(resultFailToken, displayReserve)
        .then((resp = {}) => {
          const { data = {} } = resp || {};
          const { confirmResp = {}, submitReq = {} } = data;
          memoryDataSource = { ...confirmResp, ...submitReq };
          initData(memoryDataSource);
          // 展示还款失败弹窗
          setTimeout(() => {
            onTipShow(decodeURIComponent(failMessage));
          });
          Loading.hide();
        })
        .catch((e) => {
          Loading.hide();
          checkBinding(e, () => {
            logger?.log(`还款确认页 还款失败原因为:${pu}-${e.message}`);
            Loading.hide();
            Toast.info(e?.message || '系统忙不过来了，请稍后重试');
          });
        });
    } else if (source === 'orderdetail') {
      // 从客户端跳转
      if (device.isInApp && window.dmlife) {
        Loading.show('加载中');
        window?.dmlife?.webStorageLoad('webStorage_repaymentInfo', (value) => {
          Loading.hide();
          if (typeof value === 'string') {
            try {
              memoryDataSource = JSON.parse(value);
            } catch (e) {
              memoryDataSource = {};
            }
          } else if (typeof value === 'object') {
            memoryDataSource = value;
          }
          logger?.log(
            `从客户端内缓存中获取的 确认还款页数据为：${pu}-${value}`,
          );
          if (Object.keys(memoryDataSource).length > 0) {
            initData(memoryDataSource);
          }
        });
      } else {
        h5GetMemory();
      }
    } else {
      h5GetMemory();
    }
  }, []);

  useEffect(() => {
    if (Object.keys(dataSource).length === 0) return;

    /**
     * 如果是还享花，需要组装参数，通过 getRepayTrial 获取优惠券
     * REQ-27040 修改：
     *  1、合并该试算到repaychecksubmit接口
     *  2、repaychecksubmit接口新增两个字段， newProcessGetCoupons  couponBoList
     *    1） newProcessGetCoupons 表示是否从 couponBoList取 优惠券信息，若为false，则仍然通过调用getRepayTrial获取
     *    2） couponBoList 还款优惠券信息列表，格式为 getRepayTrial 返回值
     */
    if (productType === ENJOY_PAY) {
      const { newProcessGetCoupons, couponBoList } = dataSource || {};
      if (newProcessGetCoupons) {
        const coupons = Array.isArray(couponBoList) ? couponBoList : [];
        setCouponDataSource(coupons);
        setCouponInfo(coupons.find((itm) => itm.selected));
      } else {
        const params = {
          billCycleList,
          productType,
          repayAmount,
          overpaymentAmount,
          enjoyPayType: billtype,
        };

        // 若是DCP类型账单by订单还款，带上订单号
        const { isDCPBillByOrderRepay = false, billNo = '' } = composeParams();
        if (isDCPBillByOrderRepay) params.dcpRepayOrderList = [billNo]; // TEST

        getRepayTrial(params)
          .then(({ data = {} }) => {
            const coupons = Array.isArray(data.couponBoList)
              ? data.couponBoList
              : [];
            setCouponDataSource(coupons);
            setCouponInfo(coupons.find((itm) => itm.selected));
          })
          .catch((e) => {
            checkBinding(e);
          });
      }
    }
  }, [dataSource]);

  useEffect(() => {
    if (Object.keys(dataSource).length === 0) return;

    const { repayAmountComponent, earlySettleTip } = dataSource;
    bizTrack(
      repayAmountComponent
        ? REPAY_CONFIRM_POINT.POINT_2_1
        : REPAY_CONFIRM_POINT.POINT_2_2,
    );

    if (earlySettleTip) {
      bizTrack(REPAY_CONFIRM_POINT.POINT_3_1, {
        matri_nam: earlySettleTip.tipMarkDown,
      });
    } else {
      bizTrack(REPAY_CONFIRM_POINT.POINT_3_2);
    }

    // 判断微信是否露出，添加了支付宝是否要加支付宝是否露出的埋点
    const wxPayIndex = thirdPayList.findIndex(
      (itm) => itm.repayWay === REPAY_WAY.wechat,
    );
    bizTrack(
      wxPayIndex === -1
        ? REPAY_CONFIRM_POINT.POINT_10_2
        : REPAY_CONFIRM_POINT.POINT_10_1,
    );
    // 支付宝露出埋点
    const aliPayIndex = thirdPayList.findIndex(
      (itm) => itm.repayWay === REPAY_WAY.alipay,
    );
    bizTrack(
      aliPayIndex === -1
        ? REPAY_CONFIRM_POINT.POINT_18_2
        : REPAY_CONFIRM_POINT.POINT_18_1,
    );
  }, [dataSource]);

  useEffect(() => {
    if (cardDataSource && cardDataSource.length) {
      const dafaultCard =
        cardDataSource.find((itm) => itm.isDefault && itm.available) ||
        cardDataSource[0] ||
        {}; // cardDataSource[0]可能是不可用的卡，不过默认卡没看到实际用处，这里先不管
      setDefaultCardInfo(dafaultCard);
      /**
       * Modified by Adam at 20220519
       * 如果卡列表刷新，但之前选中了银行卡并发送了动码
       * 那么应该继续选中之前的卡
       */
      let lastCard = null;
      if (cardIdSendVcodeWithRef.current) {
        lastCard = cardDataSource.find(
          (itm) => itm.cardId === cardIdSendVcodeWithRef.current,
        );
        bizTrack(
          `还款调试:卡列表刷新并选中:${JSON.stringify(lastCard)}, ${
            cardIdSendVcodeWithRef.current
          }`,
        );
      } else {
        /**
         * 如果没有已经发送动码的卡，则依据是否绑定了新卡来选中新卡
         * 检查是否记录了跳转绑卡页前的卡状态，并且有新增的可用卡，若满足条件，则选中该卡，否则不操作；结束后，需清空记录的卡状态信息
         */
        const { cards, date } = oldCardsRef.current || {};
        if (cards && date && new Date().getTime() - date < 10 * 60 * 1000) {
          const oldCards = JSON.parse(cards);
          if (cardDataSource?.length > oldCards?.length) {
            const newCard = cardDataSource?.find((item) => {
              return (
                oldCards?.findIndex((itm) => itm?.cardId === item?.cardId) < 0
              );
            });
            if (newCard && newCard?.available) {
              lastCard = newCard;
            }
          }
        }
      }
      // 清除上一次绑卡前存下来的卡信息数据
      oldCardsRef.current = { cards: null, date: null };

      // 如果之前选中的支付方式不是储蓄卡支付，则不要重新选中该支付方式
      setCardInfo(lastCard || dafaultCard);
      if (repayWay === REPAY_WAY.debit) {
        setRepayWay(REPAY_WAY.debit);
      }

      cardDataSource.forEach(({ available }) => {
        !available && bizTrack(REPAY_CONFIRM_POINT.POINT_8);
      });
    }
  }, [cardDataSource]);

  const overRepayAmount = useMemo(() => {
    // overpaySelect 溢缴款抵扣
    // overpaymentAmount >= repayAmount 溢缴款金额 > 还款金额
    // overRepayAmount 溢缴款是否足够抵消还款
    return overpaySelect && overpaymentAmount >= repayAmount;
  }, [overpaySelect, overpaymentAmount, repayAmount]);

  const onVcodeChange = (value) => {
    setVcode(value);
    if (value && vcodeErrorMsg) setVcodeErrorMsg('');
  };

  const onSendVcode = useCallback(async () => {
    Loading.show('加载中');
    setVcodeErrorMsg('');
    const { cardId } = cardInfo;
    const {
      assetBank,
      assetProductId,
      bizType,
      repaymentType,
      repaymentList = [],
    } = dataSource;
    const params = {
      assetBank,
      assetProductId,
      bizType,
      cardId,
      defaultCard: cardId ? defaultCardInfo.cardId === cardId : false,
      productType,
      scene: overRepayAmount ? REPAY_SCENE.sendVcode : REPAY_SCENE.repay,
      subScene: 'REPAY_SUBMIT_SIGN',
      amount: amountRef?.current,
    };
    cardIdSendVcodeWithRef.current = cardId; // 发送动码后，使用的银行卡需记录下来，如果页面刷新，则再次选中此卡
    if (productType !== ENJOY_PAY) {
      const newRepaymentList = repaymentList.reduce((accumulator, itm) => {
        if (itm.pendingNo) {
          accumulator.push(itm.pendingNo);
        }
        return accumulator;
      }, []);
      params.vCodeExtraData = {
        repaymentType,
        repaymentList: newRepaymentList,
      };
    }

    if (vcodeParamsBizSerialId.current) {
      params.bizSerialId = vcodeParamsBizSerialId.current;
    }

    let vcodeRes = null;
    try {
      const resp = await sendVcode(params);
      vcodeRes = resp;
      const { code, data } = resp || {};
      // code===0且data存在表示发送成功
      if (code === 0 && data) {
        setVcodeDataSource(data);
      }
      Loading.hide();
      bizTrack(
        `用于排查问题sendVcode params:${JSON.stringify(
          params,
        )} data:${JSON.stringify(data)}`,
      );
    } catch (e) {
      vcodeRes = e;
      checkBinding(e, () => {
        Loading.hide();
        setVcodeErrorMsg(e?.message || '系统忙不过来了，请稍后重试');
      });
    }
    return vcodeRes;
  }, [
    cardInfo,
    dataSource,
    defaultCardInfo.cardId,
    overRepayAmount,
    productType,
    amountRef,
  ]);

  const showDisableToast = (flag) => {
    let content = '';
    switch (flag) {
      case 'DEBIT':
        content = '本次交易超出银行卡限制';
        break;
      case 'PUBLIC':
        content = '当前时间不支持线下还款';
        break;
      default:
        break;
    }
    Toast.info(content);
    return false;
  };

  const onSwitchCard = (data) => {
    onComponentTrack('click_card_option', { value: data.cardId });
    if (!data.available || overRepayAmount) return;
    if (data?.cardId !== cardInfo?.cardId) {
      setCardListVisible(false);
    }
    bizTrack(REPAY_CONFIRM_POINT.POINT_7);
    setRepayWay(REPAY_WAY.debit);
    setCardInfo(data);
  };

  const onAddCard = () => {
    onComponentTrack('click_add_card');
    bizTrack(REPAY_CONFIRM_POINT.POINT_9);
    const {
      assetBank = 'SELF',
      assetProductId = 'SELF',
      repayToken = '',
    } = dataSource;

    // 为了在绑卡页回来之后选中新增的卡，在跳转绑卡页之前，存储当前所有的卡信息，并记录状态“需要检查是否有新卡“，当页面重新visible并刷新卡列表时，依据改状态选中卡并充值之前存储的信息
    oldCardsRef.current = {
      cards: JSON.stringify(cardDataSource),
      date: new Date().getTime(),
    };
    ShuheAPI.openUrl(
      `huanbei://mPaaS/bindCardMPaaS?process_key=REPAY&cardType=DEBIT&bank=${assetBank}&assetId=${assetProductId}&subScene=REPAY_NEW_BIND_CARD&repayToken=${repayToken}&amount=${amountRef?.current}`,
    );
  };

  const handleWechatPay = (data = repayResultDataSource) => {
    // 微信支付-第三方支付，进入“待支付”中间页
    handleStorageMemory(
      { data, repayToken: dataSource?.repayToken || '' },
      (key) => {
        goPendingPayPage(key, REPAY_WAY.wechat, data?.repayApplyNo);
        /*
          标志进入了第三方支付待支付页
        */
        changeEnterPayPengingStatus();
      },
    );
  };

  const onRepaySubmit = (params, actualRepayAmount) => {
    onDevelopTrack(`onRepaySubmit: ${actualRepayAmount}`, params);
    const { isDCPBillByOrderRepay = false } = composeParams();
    if (isDCPBillByOrderRepay) {
      // 如果是还享花by订单还款，不带productType参数
      delete params.productType;
    }
    return submitRepay(params).then(
      (resp = {}) => {
        onDevelopTrack('submitRepay-resp', resp);
        const { data = {} } = resp || {};
        const {
          status,
          weChatShowTip,
          earlySettle,
          // payParam = {},
        } = data;
        /*
          将repaySubmit的结果存入 thirdPayStateParamsRef , 供第三方支付回调使用
        */
        thirdPayStateParamsRef.current.data = data;

        if (weChatShowTip) {
          bizTrack(REPAY_CONFIRM_POINT.POINT_12);
          setRepayResultDataSource(data);
        } else if (repayWay === REPAY_WAY.wechat && !overRepayAmount) {
          handleWechatPay(data);
        } else if (repayWay === REPAY_WAY.alipay && !overRepayAmount) {
          /* ** 第三方支付逻辑全部迁到待支付中间页 ** */
          handleAliPay(data);
        } else {
          bizTrack(REPAY_CONFIRM_POINT[status], {
            amount: repayAmount,
            deducted_amount: actualRepayAmount,
            订单状态: earlySettle ? '是' : '否',
          });
          // 传入了动码时埋相关的事件
          params?.vcode &&
            bizTrack(
              NEW_CONFIRM_EVENT.POINT_4.eventName,
              NEW_CONFIRM_EVENT.POINT_4,
            );
          goResultPage(data);
        }
      },
      (e) => {
        onDevelopTrack('submitRepay err', e);
        checkBinding(e, () => {
          params?.vcode &&
            bizTrack(NEW_CONFIRM_EVENT.POINT_5.eventName, {
              ...NEW_CONFIRM_EVENT.POINT_5,
              content: e?.message,
            });
          onTipShow(e?.message || '系统异常，请稍后再试');
        });
      },
    );
  };

  const onPublicSubmit = (params) => {
    onDevelopTrack('onPublicSubmit', params);
    return savePublic(params).then(
      (resp = {}) => {
        onDevelopTrack('savePublic-resp', resp);
        const { data = {} } = resp || {};
        onPublicTip(data);
      },
      (e) => {
        onDevelopTrack('savePublic failed');
        checkBinding(e, () => {
          // 不暴露接口具体错误给用户
          onTipShow('系统异常，请稍后再试');
        });
      },
    );
  };

  // 数据采集需求：http://wiki.caijj.net/pages/viewpage.action?pageId=171293386
  const onDataCollect = (repayToken) => {
    onDevelopTrack('开始DATA_COLLECT数据采集');
    let correlationId = '';
    try {
      let callback = () => {};
      if (device.weWebview || device.taroIframe) {
        callback = (params) => {
          correlationId = params.correlationId;
        };
        onDevelopTrack('onDataCollect callback changed');
      }

      // mpaas数据采集 05/16/2023
      if (device.mpaas) {
        onDevelopTrack('mpaas数据采集');
        ShuheAPI.appNotify({
          name: 'DATA_COLLECT',
          params: {
            event: 'repayment',
            behaviorId: repayToken,
          },
        });
      } else {
        // 兼容dmlife环境和weWebview环境
        window?.head?.bridge(
          'openModule',
          'DATA_COLLECT',
          {
            event: 'repayment',
            behaviorId: repayToken,
          },
          callback,
          {},
        );
      }
    } catch (e) {
      onDevelopTrack('不支持DATA_COLLECT');
    }
    onDevelopTrack(`DATA_COLLECT数据采集结束: ${correlationId}`);
    return correlationId;
  };

  /**
   * 提交前置校验：按钮禁用、微信安装、协议勾选、储蓄卡可用性
   * @returns {boolean} true 表示校验通过
   */
  const validateBeforeSubmit = () => {
    if (btnDisable) {
      if (repayWay === REPAY_WAY.debit && debitDisable) {
        onTipShow(DISABLE_CONTENT);
      }
      return false;
    }
    // 当用户选择微信支付时 需要检查用户是否已安装微信应用
    if (repayWay === REPAY_WAY.wechat && !wechatAppInstalled.current) {
      Toast.info('微信启动失败，请重装微信，或选择其他支付方式');
      return false;
    }
    // 当前还款方式需要勾选协议且协议未勾选时，拦截
    if (!!needShowContract && !agreeContract) {
      Toast.info('请阅读并同意协议');
      return false;
    }
    // 当前还款方式选中了储蓄卡并且储蓄卡不可点击
    if (repayWay === REPAY_WAY.debit && debitDisable) {
      Toast.info('请勾选还款方式');
      return false;
    }
    return true;
  };

  /**
   * 验证码流程：发送动码 → 判断是否需要弹窗 → 校验长度
   * @returns {{ abort: boolean, needCheckVcode?: boolean }}
   */
  const handleVcodeFlow = async () => {
    /**
     * 需要动码场景先请求动码接口，依据返回值判断是否需要动码流程，不需要则跳过 use: mobileVcodeRef
     * needVerifyCode为true时，需要打开动码弹窗
     */
    let needCheckVcode = true;

    if (isNeedVcodeRepayWay(repayWay) && !vcode && !mobileVcodeVisible) {
      const sendVcodeRes = await mobileVcodeRef.current?.onVcode();

      // 如果res为空或者res?.code!==0或无data,表示发送失败，终止流程并弹出提示，否则正常执行后续流程
      if (!sendVcodeRes || sendVcodeRes?.code !== 0 || !sendVcodeRes?.data) {
        Toast.info(sendVcodeRes?.message || '系统忙不过来了');
        return { abort: true };
      }
      if (!sendVcodeRes?.data?.needVerifyCode) {
        needCheckVcode = false;
      }
    }

    if (needCheckVcode) {
      if (isNeedVcodeRepayWay(repayWay) && !vcode && !mobileVcodeVisible) {
        setVcodeErrorMsg(true);
        // 打开手机号验证码弹窗 并聚焦到输入框
        setMobileVcodeVisible(true);
        return { abort: true };
      }
      if (repayWay === REPAY_WAY.debit && vcode.length < 4) {
        setVcodeErrorMsg('验证码不能少于4个字符');
        bizTrack(
          NEW_CONFIRM_EVENT.POINT_5.eventName,
          NEW_CONFIRM_EVENT.POINT_5,
        );
        return { abort: true };
      }
    }

    return { abort: false, needCheckVcode };
  };

  /**
   * 提交埋点
   */
  const trackSubmitAction = () => {
    if (repayWay === REPAY_WAY.public) {
      bizTrack(REPAY_CONFIRM_POINT.POINT_605_2);
    } else {
      repayWay === REPAY_WAY.alipay && bizTrack(REPAY_CONFIRM_POINT.POINT_25_1);
      repayWay === REPAY_WAY.wechat && bizTrack(REPAY_CONFIRM_POINT.POINT_25_2);
    }
  };

  /**
   * 构建还款提交参数和公众号提交参数
   */
  const buildSubmitParams = (needCheckVcode, isVcodePostVerify = false) => {
    const {
      actualRepayAmount,
      bank,
      assetId,
      repaymentType,
      repayToken = '',
      repaymentList,
      assetBank,
      assetProductId,
    } = dataSource;
    const { cardId } = cardInfo;
    const { mobile, seqNo } = vcodeDataSource;

    const correlationId = onDataCollect(repayToken);

    const assetInfo = isVcodePostVerify
      ? {
          assetBank,
          assetProductId,
        }
      : {};

    let params = {
      assetId,
      ...assetInfo,
      bank,
      billCycleList,
      debitCardId: cardId,
      mobile,
      overpaymentAmount,
      overpaymentSelected: overpaySelect,
      repayMethod: overRepayAmount ? REPAY_WAY.debit : repayWay,
      scene: overRepayAmount ? REPAY_SCENE.sendVcode : REPAY_SCENE.repay,
      repaymentType,
      seqNo,
      vcode, // 跳过动码流程时是否还传该参数，是否允许为空
      repayToken,
      productType,
      event: 'repayment',
      behaviorId: repayToken,
      repayAmount: actualRepayAmount,
      needVerifyVcode: needCheckVcode, // 是否需要验证动码
    };
    if (needShowContract?.contractSceneCode) {
      params.agreementCode = needShowContract.contractSceneCode;
    }
    if (needShowContract?.contractSubSceneCode) {
      params.agreementSubCode = needShowContract.contractSubSceneCode;
    }
    if (dataSource.manualAmountFlag) {
      params.manualAmountFlag = true;
    }
    if (device.weWebview || device.taroIframe) {
      params.correlationId = correlationId;
    }
    if (couponInfo) {
      const { couponId, type: couponType, value: couponValue } = couponInfo;
      params = { ...params, couponId, couponType, couponValue };
    }
    // openId在公众号还款时会使用，公众号还款的rc为loanweb，其余场景下都是空字符串
    // req-27008 新增 openId在微信小程序中也使用，通过参数获取
    if (!device.isInApp) {
      const openId =
        allParams?.openId || window?.localStorage?.getItem('openId');
      params.openId = openId || '';
    }

    const publicParams = {
      amount: actualRepayAmount,
      repayAmount: actualRepayAmount,
      reserveTermInfo: { repaymentList, billCycleList },
    };

    return { params, publicParams, actualRepayAmount };
  };

  /**
   * 执行还款提交请求
   */
  const executeSubmit = (params, publicParams, actualRepayAmount) => {
    bizTrack(
      `用于排查问题-当前选中还款方式：${repayWay} params:${JSON.stringify(
        params,
      )}`,
    );
    return repayWay === REPAY_WAY.public
      ? onPublicSubmit(publicParams)
      : onRepaySubmit(params, actualRepayAmount);
  };

  const onSubmit = async () => {
    onComponentTrack('click_repay_way_option', { value: repayWay });
    bizTrack(`用于排查问题-当前控制按钮可点击状态：${pu}-${submitRef.current}`);

    if (submitRef.current) return false;
    submitRef.current = true;

    try {
      Loading.show('正在进入支付环境，请稍后');

      if (!validateBeforeSubmit()) return false;

      const vcodeResult = await handleVcodeFlow();
      if (vcodeResult.abort) return false;

      trackSubmitAction();

      const { params, publicParams, actualRepayAmount } = buildSubmitParams(
        vcodeResult.needCheckVcode,
      );

      await executeSubmit(params, publicParams, actualRepayAmount);
    } finally {
      Loading.hide();
      submitRef.current = false;
    }
  };

  // 增验动码流程
  const repayVcodeFlow = useRepayVcodeFlow({
    repayCheckSubmitData: dataSource,
    onGoResultPage: goResultPage,
  });

  const onRepaySubmit2 = async (params) => {
    try {
      const { data, needVerify, isRepeated } =
        await repayVcodeFlow.submitWithVcode(params);

      // 防重复提交拦截：submitWithVcode 判定为重复时 data 为 null，直接跳过后续流程
      if (isRepeated || !data) {
        return;
      }

      const { weChatShowTip } = data;

      /*
        将repaySubmit的结果存入 thirdPayStateParamsRef , 供第三方支付回调使用
      */
      thirdPayStateParamsRef.current.data = data;

      if (weChatShowTip) {
        setRepayResultDataSource(data);
      } else if (repayWay === REPAY_WAY.wechat && !overRepayAmount) {
        handleWechatPay(data);
      } else if (repayWay === REPAY_WAY.alipay && !overRepayAmount) {
        handleAliPay(data);
      } else if (needVerify) {
        /**
         * 需要增验动码,弹出验证码输入框
         */
        repayVcodeFlow.vcodeController.showPopup();
      } else {
        goResultPage(data);
      }
    } catch (e) {
      checkBinding(e, () => {
        onTipShow(e?.message || '系统异常，请稍后再试');
      });
    }
  };

  const onSubmit2 = async () => {
    onComponentTrack('click_repay_way_option', { value: repayWay });
    bizTrack(`用于排查问题-当前控制按钮可点击状态：${pu}-${submitRef.current}`);

    if (submitRef.current) return false;
    submitRef.current = true;

    try {
      Loading.show();

      if (!validateBeforeSubmit()) return false;

      trackSubmitAction();

      const { params, publicParams } = buildSubmitParams(false, true);

      repayWay === REPAY_WAY.public
        ? await onPublicSubmit(publicParams)
        : await onRepaySubmit2(params);
    } finally {
      Loading.hide();
      submitRef.current = false;
    }
  };

  const onOverpayChange = () => {
    bizTrack(
      !overpaySelect
        ? REPAY_CONFIRM_POINT.POINT_21_1
        : REPAY_CONFIRM_POINT.POINT_21_2,
    );
    setOverpaySelect(!overpaySelect);
  };

  // 判断储蓄卡列表头的状态, 若thisCardInfo参数存在表示为银行卡选择，需要找到对应银行卡返回正确的图标
  const getCurrentCheckboxStatus = (key, thisCardInfo) => {
    // 如果银行卡信息thisCardInfo存在且卡状态为不可用，直接返回灰色图标
    if (thisCardInfo && thisCardInfo?.cardId && !thisCardInfo?.available) {
      return uncheckedIconV2;
    }
    if (debitDisable && key === REPAY_WAY.debit) {
      return uncheckedIconV2;
    }
    if (!publicData.available && key === REPAY_WAY.public) {
      return uncheckedIconV2;
    }
    // 若是银行卡支付方式，且卡信息thisCardInfo存在，则找出对应cardInfo的卡，返回选中标志
    if (key === REPAY_WAY.debit && thisCardInfo && thisCardInfo?.cardId) {
      return repayWay === key && thisCardInfo?.cardId === cardInfo?.cardId
        ? checkedBlueIconV2
        : uncheckedAllBlueIconV2;
    }
    return repayWay === key && !overRepayAmount
      ? checkedBlueIconV2
      : uncheckedAllBlueIconV2;
  };

  // eslint-disable-next-line react/prop-types
  const getCardInfo = ({
    bankName,
    bankLogo,
    shortCardNo,
    available,
    msg,
    maxLimitMsg,
    maxLimitExplain,
  }) => (
    <>
      <img src={bankLogo} alt="" className="sub-card-item-logo" />
      <div className="sub-card-item-text">
        <span className="sub-card-item-name">
          {bankName}（{shortCardNo}）
        </span>
        {available ? (
          <div className="sub-card-item-desc">
            {maxLimitMsg}
            {maxLimitExplain && (
              <img
                className="desc-extra-icon"
                src={TIP_ICON}
                onClick={(e) => {
                  e.stopPropagation();
                  setTipModalVisible({
                    content: maxLimitExplain,
                  });
                }}
              />
            )}
          </div>
        ) : (
          <span className="sub-card-item-desc">{msg}</span>
        )}
      </div>
    </>
  );

  const getSubCardIcon = ({ cardId, available }) => {
    if (!available) {
      return uncheckedIconV2;
    } else if (
      !overRepayAmount &&
      repayWay === REPAY_WAY.debit &&
      cardInfo.cardId === cardId &&
      !debitDisable
    ) {
      return checkedBlueIconV2;
    } else {
      return uncheckedAllBlueIconV2;
    }
  };

  const getSubCardList = (data) => {
    return (
      <div
        className={`${prefixCls}-card-sub-item ${
          data.available ? '' : ` ${prefixCls}-card-sub-item-repay-disabled`
        }`}
        onClick={() => onSwitchCard(data)}
        key={data.cardId}
      >
        <div className={`${prefixCls}-card-sub-item-left`}>
          {getCardInfo(data)}
        </div>
        <img
          // style={{ marginRight: 15 }}
          src={getSubCardIcon(data)}
          alt=""
          className={`${prefixCls}-card-sub-item-icon`}
        />
      </div>
    );
  };

  /**
   * 1、渲染支付方式，其中银行卡支付方式多一个参数thisCardInfo,
   * 2、thisCardInfo存在时，special无效，需要根据银行卡可用状态设置对应的提示信息
   */
  const renderPayMethodItem = (
    iconUrl,
    repayName,
    tag,
    special,
    thisCardInfo,
  ) => {
    return (
      <div
        className={`${prefixCls}-card-list__left repayment-center head-margin`}
      >
        <img
          src={iconUrl}
          alt=""
          className={`${prefixCls}-card-list__left-headicon `}
        />
        <div
          className={`${prefixCls}-card-list__left-head head-margin-box repayment-center`}
        >
          <div className="head-name">
            <span className="repay_name">{repayName}</span>
            <span className={tag ? 'repay-tag' : ''}>
              <span>{tag}</span>
            </span>
          </div>
          <div className="head-extra">
            {thisCardInfo ? (
              <div className="head-extra-text">
                {banExpand && banExpandTips ? (
                  banExpandTips
                ) : (
                  <>
                    {thisCardInfo?.available ? (
                      <>
                        {thisCardInfo?.maxLimitMsg}
                        {thisCardInfo?.maxLimitExplain && (
                          <img
                            className="head-extra-icon"
                            src={TIP_ICON}
                            onClick={(e) => {
                              e.stopPropagation();
                              setTipModalVisible({
                                content: thisCardInfo?.maxLimitExplain,
                              });
                            }}
                          />
                        )}
                      </>
                    ) : (
                      thisCardInfo?.msg
                    )}
                  </>
                )}
              </div>
            ) : (
              special
            )}
          </div>
        </div>
      </div>
    );
  };

  /**
   * 1、银行卡支付不使用传入的参数 repayName, tag, special，由银行卡thisCardInfo中获取对应位置的数据
   * 2、银行卡支付渲染item，不可用说明msg或限额信息maxLimitMsg放在special对应的位置
   * 3、按照设置的数量渲染对应条数的银行卡，但选中的银行卡始终展示在最前面
   */
  const getCardList = (repayName, key, tag, special, thisCardInfo) => {
    if (key === REPAY_WAY.debit && !Object.keys(thisCardInfo).length) {
      return null;
    }
    return (
      <div
        className={`${prefixCls}-card-main-list repayment-flex-center-between ${
          thisCardInfo && !thisCardInfo?.available
            ? ` ${prefixCls}-card-repay-disabled`
            : ''
        }`}
        key={`${key}${thisCardInfo ? thisCardInfo?.cardId : ''}`}
        onClick={() => {
          if (overRepayAmount) return false;
          const isDebit = key === REPAY_WAY.debit;
          setVcodeErrorMsg('');
          // if (repayWay === key && isDebit) {
          if (isDebit) {
            if (debitDisable) {
              showDisableToast(key);
              return false;
            }
            // 如果是debit方式，需要识别是哪张卡，若当前卡可用，要设置当前cardInfo为选中的卡
            onSwitchCard(thisCardInfo);
          } else {
            const getTrackPoint = () => {
              if (key === REPAY_WAY.wechat) return REPAY_CONFIRM_POINT.POINT_11;
              return REPAY_CONFIRM_POINT.POINT_23;
            };
            bizTrack(getTrackPoint());
            bizTrack(
              key === REPAY_WAY.wechat
                ? REPAY_CONFIRM_POINT.POINT_24_2
                : REPAY_CONFIRM_POINT.POINT_24_1,
            );
          }

          setRepayWay(key);
        }}
      >
        {/* 第三方支付渲染item ，多一个tag标签 */}
        {key !== REPAY_WAY.debit
          ? renderPayMethodItem(
              PAYWAY_MAP?.[key] || OVERREOAY_ICON,
              repayName,
              tag,
              special,
            )
          : ''}
        {key === REPAY_WAY.debit && Object.keys(thisCardInfo).length
          ? renderPayMethodItem(
              thisCardInfo?.bankLogo || OVERREOAY_ICON,
              `${thisCardInfo?.bankName} (${thisCardInfo?.shortCardNo})`,
              null,
              thisCardInfo?.msg,
              thisCardInfo,
            )
          : ''}
        <img
          src={getCurrentCheckboxStatus(key, thisCardInfo)}
          alt=""
          className="img-select"
        />
        <div className={`${prefixCls}-card-main-list-short-divider`} />
      </div>
    );
  };

  const { value: couponValue = 0 } = couponInfo || {};
  const getPublicItem = (repayName, key) => (
    <div
      className={`${prefixCls}-public`}
      onClick={() => {
        if (publicData.available) {
          bizTrack(REPAY_CONFIRM_POINT.POINT_605_1);
          setRepayWay(key);
        } else {
          showDisableToast(key);
        }
      }}
    >
      <div className={`${prefixCls}-public-box`}>
        <img
          className={`${prefixCls}-public-box-icon`}
          src={PAYWAY_MAP[key] || PUBLICREPAY_ICON}
        />
        <div
          className={`${prefixCls}-public-box-name
          ${publicData.available ? '' : 'showDisable'}`}
        >
          <div className={`${prefixCls}-public-box-name-main`}>
            {publicData.displayName}
            <span
              className={`${prefixCls}-public-box-name-main-time ${
                publicData.available ? '' : 'showDisable'
              }`}
            >
              {publicData.repayAllowTime}
            </span>
          </div>
          <div
            className={`${prefixCls}-public-box-name-extra ${
              publicData.available ? '' : 'showDisable'
            }`}
          >
            {publicData.description}
          </div>
        </div>
      </div>
      <img src={getCurrentCheckboxStatus(key)} alt="" className="img-select" />
      <div className="public-short-divider" />
    </div>
  );

  const onChangeAmount = () => {
    const { repayOrderType } = dataSource || {};
    if (repayOrderType === 'FREE_REPAY_DATE_AFTER_TODAY') {
      setViewName(ViewNames.FREE_REPAY);
    } else if (repayOrderType === 'PART_REPAY_DATE_EXCEED') {
      setViewName(ViewNames.EXCEED_REPAY);
    }
    // 进入输入还款金额视图后输入框中展示初始值
    dataSource.inputDefaultValue = dataSource.repayAmount;
    // 点击“修改金额”按钮时在此相同页面展示修改金额视图，此时点后退期望能回到当前还款确认页面
    // 但由于是同一个页面，正常情况下点后退是会关闭当前页面的，所以通过增加hash来给浏览器页面栈
    // 中增加一条记录，可以有时机控制一次后退行为（通过hashchange事件来监听此后退来切换视图展示）
    /* 小程序不push新的hash，否则会导致右滑返回到初始金额 */
    if (device.weWebview || device.taroIframe) {
      return;
    }
    const { hash } = location;
    // 测试pushState 兼容mpaas
    const newHash = hash
      ? hash + INPUT_AMOUNT_HASH_FLAG
      : INPUT_AMOUNT_HASH_FLAG;
    if (device.mpaas) {
      const pushUrl = `${window.location.origin}${window.location.pathname}${window.location.search}${newHash}`;
      window?.history?.pushState({}, '', pushUrl);
    } else {
      window.location.hash = newHash;
    }
  };

  const onChangedAmount = (data, newparams) => {
    updateView(ViewNames.CONFIRM);
    initData(data, true);
    // 如果修改了金额，将请求参数替换为新的参数，后续刷新银行卡时，用来判断是否达到限额
    if (newparams) {
      saveCheckRepayParams.current = newparams || {};
    }
  };

  // tips公用弹窗数据源
  const [tipModalVisible, setTipModalVisible] = useState(false);
  /* 由于弹窗动画，弹窗消失和文案消失不同步，因此将tipModalVisible中的content拆分出来，弹窗变化不会立即清空content */
  const [tipModalContent, setTipModalContent] = useState('');
  useEffect(() => {
    if (tipModalVisible?.content) {
      setTipModalContent(tipModalVisible?.content);
    }
  }, [tipModalVisible]);
  // 手机验证码弹窗
  const [mobileVcodeVisible, setMobileVcodeVisible] = useState(false);
  // 银行卡切换弹窗
  const [cardListVisible, setCardListVisible] = useState(false);
  // 跳转绑卡页前的所有卡信息
  const oldCardsRef = useRef({ cards: null, date: null });
  // 是否需要动码流程
  // const [needCheckVcode, setNeedCheckVcode] = useState(true);
  // 动码组件ref
  const mobileVcodeRef = useRef();
  const getLoadingView = () => null;

  const getFreeRepayView = () => (
    <FreeRepay
      // 灵活还款视图，每次进入视图时，都需要把金额清零
      dataSource={{
        ...dataSource,
        inputDefaultValue: 0,
      }}
      onSubmit={onChangedAmount}
      pastRepayTools={payWayListPast}
      orderTypeCache={repayOrderTypeCache.current}
    />
  );

  const getExceedRepayView = () => (
    <ExceedRepay
      dataSource={dataSource}
      onSubmit={onChangedAmount}
      pastRepayTools={payWayListPast}
    />
  );

  const onCouponModalChange = (show) => {
    show && bizTrack(REPAY_CONFIRM_POINT.POINT_22);
    setCouponVisible(show);
  };

  const bindEntryVisible = useMemo(() => {
    if (banExpand) {
      if (debitDisable) {
        return true;
      }
      return false;
    }
    return true;
  }, [banExpand, debitDisable]);
  /**
   * 当前支付方式需要按照几个维度进行划分：
   * 1、推荐支付方式/其他支付方式  by： groupFlag ‘Recommend_Set’，‘Other_Set’
   * 2、是否默认选中 by: defaultChosen
   */
  const sortPayWay = () => {
    // 给一个默认排序顺序
    const serverOrder = payWayList;

    // 拆分 推荐方式和 其他方式
    const recommendRepayWayGroup = [];
    const otherRepayWayGroup = [];

    // 分组：折叠和不折叠
    serverOrder.forEach((payWay) => {
      if (payWay?.groupFlag === 'Recommend_Set') {
        recommendRepayWayGroup.push(payWay);
      }
      if (payWay?.groupFlag === 'Other_Set') {
        otherRepayWayGroup.push(payWay);
      }
    });

    // 排序
    const asce = (a, b) => a.order - b.order;
    recommendRepayWayGroup.sort(asce);
    otherRepayWayGroup.sort(asce);

    const renderDebitRepay = () => {
      const { debit } = dataSource || {};
      let unfoldCardNum = 1; // 默认展示的卡张数
      const { unfoldCardNum: realUnfoldCardNum = 1 } = debit || {}; // 配置的展示的卡张数
      // 如果banExpand为true，主视图仅展示一张卡，否则取配置的卡张数
      if (!banExpand) {
        unfoldCardNum = realUnfoldCardNum;
      }
      const currentCardIndex = cardDataSource?.findIndex(
        (itm) => itm?.cardId === cardInfo?.cardId,
      );
      const currentCardInVisibleList =
        currentCardIndex > -1 && currentCardIndex < unfoldCardNum;
      return (
        <div className={`${prefixCls}-debit`}>
          {/**
           *  渲染指定条数的银行卡， 选中的或默认的银行卡渲染在最前面
           *  如果当前选中的卡在渲染范围内 currentCardInVisibleList === true，就无需单独渲染
           *  如果当前选中的卡在当前页面不展示 currentCardInVisibleList === false，只能在卡列表选择，则需要调整顺序，将其置于首位
           */}
          {!currentCardInVisibleList &&
            getCardList('', REPAY_WAY.debit, '', '', cardInfo)}
          {cardDataSource
            ?.filter(
              (itm) =>
                currentCardInVisibleList || itm?.cardId !== cardInfo?.cardId,
            )
            ?.slice(
              0,
              Math.max(
                0,
                cardInfo && !currentCardInVisibleList
                  ? unfoldCardNum - 1
                  : unfoldCardNum,
              ),
            )
            ?.map((thisCard) => {
              return getCardList('', REPAY_WAY.debit, '', '', thisCard);
            })}
        </div>
      );
    };

    const renderThirdRepay = (thirdPayData) => {
      let thirdPayNode = null;
      // 添加支付宝方式，修改微信支付方式
      if (thirdPayData) {
        const { repayWay: thisRepayWay } = thirdPayData || {};
        if (
          (thisRepayWay === REPAY_WAY.alipay &&
            !device.weWebview &&
            !device.taroIframe) ||
          thisRepayWay === REPAY_WAY.wechat
        ) {
          thirdPayNode = getCardList(
            thirdPayData.repayWayName,
            thirdPayData.repayWay,
            thirdPayData.tag || '',
            thirdPayData.description,
          );
        }
      }
      return thirdPayNode;
    };

    const renderReverseRepay = () => {
      let reverseRepayNode = null;
      if (
        Object.keys(publicData).length > 0 &&
        publicData.hasOwnProperty('available') // eslint-disable-line
      ) {
        reverseRepayNode = getPublicItem('线下还款', REPAY_WAY.public);
      }
      return reverseRepayNode;
    };

    const repayWayRenderMatch = (itm) => {
      let payWayNode = null;
      switch (itm.type) {
        case 'debit':
          payWayNode = renderDebitRepay();
          break;
        case 'reverseRepay':
          payWayNode = renderReverseRepay();
          break;
        case 'ALIPAY':
          payWayNode = renderThirdRepay(
            thirdPayList.find((tp) => tp.repayWay === itm.type),
          );
          break;
        case 'WECHAT':
          payWayNode = renderThirdRepay(
            thirdPayList.find((tp) => tp.repayWay === itm.type),
          );
          break;
        default:
          break;
      }
      return payWayNode;
    };

    const renderPayMethodText = (expendStatus, waySet) => {
      if (expendStatus) {
        return '';
      }
      if (waySet?.findIndex((itm) => itm?.type === TYPE_MAP?.[repayWay]) < 0) {
        return '';
      }
      let currentText = '';
      const findThirdWayName = (thisWay) => {
        return dataSource?.thirdPayList?.find(
          (item) => item?.repayWay === thisWay,
        )?.repayWayName;
      };
      switch (repayWay) {
        case REPAY_WAY.debit:
          if (debitDisable) {
            currentText = '';
          } else if (cardInfo && cardInfo?.bankName) {
            currentText = `${cardInfo?.bankName} (${cardInfo?.shortCardNo})`;
          }
          break;
        case REPAY_WAY.alipay:
          // 查找对应的支付方式名称
          currentText = findThirdWayName(REPAY_WAY.alipay) || '支付宝支付';
          break;
        case REPAY_WAY.wechat:
          currentText = findThirdWayName(REPAY_WAY.wechat) || '微信支付';
          break;
        case REPAY_WAY.public:
          currentText = dataSource?.reverseRepay?.displayName || '线下还款';
          break;
        default:
          break;
      }
      return currentText;
    };

    const renderFoldBox = (
      headTitle,
      items,
      onClick,
      enpendState,
      currentWay,
      addCardEnter,
    ) => {
      return (
        <div className={`${prefixCls}-fold`}>
          <div className={`${prefixCls}-fold-list`}>
            <div className={`${prefixCls}-fold-list-left`}>{headTitle}</div>
            <div className={`${prefixCls}-fold-list-right`} onClick={onClick}>
              <span className={`${prefixCls}-fold-list-right-text`}>
                {currentWay}
              </span>
              <img
                src={ARROW_ICON}
                alt=""
                className={`fold-img-switch ${
                  enpendState ? 'img-switch-open' : 'img-switch-close'
                }`}
              />
            </div>
          </div>
          {enpendState && (
            <div className={`${prefixCls}-fold-repayWay-list`}>
              {items}
              {addCardEnter && bindEntryVisible ? (
                <div
                  className={`${prefixCls}-fold-repayWay-list-addcard`}
                  onClick={() => {
                    setCardListVisible(true);
                  }}
                >
                  选择其他银行卡
                  <img
                    className={`${prefixCls}-fold-repayWay-list-addcard-icon`}
                    src={BLUEARROW_ICON}
                    alt=""
                  />
                </div>
              ) : null}
            </div>
          )}
        </div>
      );
    };

    const defaultGroupNode = recommendRepayWayGroup
      .map(repayWayRenderMatch)
      ?.filter((node) => node);
    let defaultGroupFold = null;
    if (defaultGroupNode.length) {
      defaultGroupFold = renderFoldBox(
        '推荐支付方式',
        defaultGroupNode,
        () => {
          setFoldRepayWayGroupExpand(!foldRepayWayGroupExpand);
        },
        foldRepayWayGroupExpand,
        renderPayMethodText(foldRepayWayGroupExpand, recommendRepayWayGroup),
        recommendRepayWayGroup?.find((item) => item?.type === 'debit'), // addCardEnter是否包含选择其他银行卡入口， 通过判断debit在哪个类型的方式中
      );
    }

    const otherGroupNode = otherRepayWayGroup
      .map(repayWayRenderMatch)
      .filter((node) => node);
    let otherGroupFold = null;
    if (otherGroupNode.length) {
      otherGroupFold = renderFoldBox(
        '其他支付方式',
        otherGroupNode,
        () => {
          setFoldOtherRepayWayGroupExpand(!foldOtherRepayWayGroupExpand);
        },
        foldOtherRepayWayGroupExpand,
        renderPayMethodText(foldOtherRepayWayGroupExpand, otherRepayWayGroup),
        otherRepayWayGroup?.find((item) => item?.type === 'debit'),
      );
    }
    return [defaultGroupFold, otherGroupFold];
  };

  const getNewConfirmView = () => (
    <Fragment>
      <RepayDetail
        couponInfo={couponInfo}
        dataSource={dataSource}
        overpaySelect={overpaySelect}
        // countOver={completeAlipayCount}
        countOver={() => {}} // 支付宝支付倒计时结束的回调，由 countDown 改变触发，现在 countDown 已经不再改变，因此 completeAlipayCount 也不再需要触发
        onChangeAmount={onChangeAmount}
        amountRef={amountRef}
        setTipModalVisible={setTipModalVisible}
        onCouponModalChange={onCouponModalChange}
        hasUseableCoupon={
          couponDataSource?.filter((item) => item?.effective)?.length
        }
      />

      <div className={`${prefixCls}_discount`}>
        {/* 溢缴款 */}
        {Object.keys(overpayment).length ? (
          <div className={`${prefixCls}_discount-overpayment`}>
            <div className={`${prefixCls}_discount-overpayment-left`}>
              <img
                className={`${prefixCls}_discount-overpayment-left-icon`}
                src={overpaymentIconUrl || OVERREOAY_ICON}
                alt=""
              />
              <div>溢缴款余额</div>
              <div className={`${prefixCls}_discount-overpayment-left-amount`}>
                ¥
                {formatNumber(
                  Math.min(repayAmount - couponValue, overpaymentAmount) / 100,
                  2,
                  ',',
                )}
              </div>
            </div>
            <img
              className={`${prefixCls}_discount-overpayment-right-icon`}
              src={overpaySelect ? checkedBlueIconV2 : uncheckedAllBlueIconV2}
              alt=""
              onClick={onOverpayChange}
            />
          </div>
        ) : null}
      </div>

      {/* 支付方式 */}
      {sortPayWay()}

      {/* 提示话术 */}
      {dataSource && dataSource?.repayBottomTips ? (
        <div className={`${prefixCls}-bottom-tips`}>
          {dataSource?.repayBottomTips}
        </div>
      ) : (
        ''
      )}

      <MobileVcodePopup
        popup
        visible={mobileVcodeVisible}
        mobileVcodeRef={mobileVcodeRef}
        onCancel={() => {
          setVcode('');
          mobileVcodeRef.current?.setInputValue?.('');
          bizTrack(
            NEW_CONFIRM_EVENT.POINT_7.eventName,
            NEW_CONFIRM_EVENT.POINT_7,
          );
          setMobileVcodeVisible(false);
        }}
        content={
          <RepayVcode
            ref={mobileVcodeRef}
            mobile={getMobile()}
            cardId={cardInfo.cardId}
            sendVcode={onSendVcode}
            onVcodeChange={onVcodeChange}
            onSubmit={debounce(onSubmit)}
            errorMsg={vcodeErrorMsg}
          />
        }
      />

      {/* 增验动码弹窗 */}
      <MobileVcodePopup
        popup
        visible={repayVcodeFlow.vcodeController.visible}
        mobileVcodeRef={repayVcodeFlow.vcodeController.vcodeRef}
        onCancel={repayVcodeFlow.handleCancel}
        content={
          <RepayVcodeV2
            ref={repayVcodeFlow.vcodeController.vcodeRef}
            mobile={repayVcodeFlow.maskMobile || getMobile()}
            onVcodeChange={repayVcodeFlow.vcodeController.setVcodeValue}
            onSubmit={debounce(repayVcodeFlow.verifyVcode)}
            errorMsg={repayVcodeFlow.vcodeController.vcodeErrorMsg}
          />
        }
      />

      {/* 银行卡切换弹窗 */}
      <CardListPopup
        popup
        visible={cardListVisible}
        onCancel={() => {
          setCardListVisible(false);
        }}
        cardDataSource={cardDataSource}
        getSubCardList={getSubCardList}
        addCardClick={debounce(onAddCard)}
      />

      {/* 底部提交按钮 */}
      <div className={`${prefixCls}-bottom-area`}>
        {needShowContract && (
          <div className={`${prefixCls}-bottom-area-agreement`}>
            <img
              className={`${prefixCls}-bottom-area-agreement-icon`}
              src={agreeContract ? checkedBlueIconV2 : uncheckedAllBlueIconV2}
              alt=""
              onClick={onAgreeContractChange}
            />
            <span className={`${prefixCls}-bottom-area-agreement-text`}>
              我已阅读并同意
            </span>
            <span
              className={`${prefixCls}-bottom-area-agreement-contract`}
              onClick={() => {
                needShowContract?.contractUrl &&
                  ShuheAPI.openUrl(needShowContract?.contractUrl);
              }}
            >
              {`《${
                needShowContract?.contractDesc || '还呗在线还款服务开通申请协议'
              }》`}
            </span>
          </div>
        )}
        <div
          className={`${prefixCls}-bottom-area-button repayment-center ${
            btnDisable ? 'disable' : ''
          }`}
          onClick={debounce(() => {
            // 点击提交数据收集埋点
            const { repaymentList: RPL } = dataSource;
            const sendConfirmSubmitClickTrack = (orderInfoList = []) => {
              const extraTrackData = {
                order_no: '',
                stage_no: [],
              };

              orderInfoList.forEach((orderInfo) => {
                extraTrackData.order_no = orderInfo.orderNo;
                extraTrackData.stage_no.push(orderInfo.pendingNo);
              });

              const originTrackExtraData =
                REPAYMENT_CONFIRM_PAGE_EXTRA_TRACK_POINT.REPAY_BUTTON_CLICK.extraData(
                  extraTrackData,
                );

              track({
                eventKey:
                  REPAYMENT_CONFIRM_PAGE_EXTRA_TRACK_POINT.REPAY_BUTTON_CLICK
                    .key,
                eventType:
                  REPAYMENT_CONFIRM_PAGE_EXTRA_TRACK_POINT.REPAY_BUTTON_CLICK
                    .type,
                behaviorName:
                  REPAYMENT_CONFIRM_PAGE_EXTRA_TRACK_POINT.REPAY_BUTTON_CLICK.value(),

                eventParams: device.mpaas ? originTrackExtraData : undefined,
                ...originTrackExtraData,
              });

              flowTrack({
                eventName: FLOW_TRACK_EVENTS.PAYMENT_SUBMIT_CLICK,
                eventType: EVENT_TYPE.SHOW,
                [TRACK_FIELD.PAYMENT_METHOD]: repayWay,
              });
            };
            sendConfirmSubmitClickTrack(RPL);
            // 特定资方走不同的还款链路
            if (isSpecialAsset) {
              onSubmit2();
            } else {
              onSubmit();
            }
          })}
        >
          {buttonText}
        </div>
      </div>

      <ModalTip {...tipConfig} visible={Object.keys(tipConfig).length > 0} />
      <ModalTip {...tipModalConfig} visible={showTipModal} />

      {/* 增验动码挽留弹窗 */}
      <ModalTip
        {...repayVcodeFlow.retainModalConfig}
        visible={repayVcodeFlow.showRetainModal}
      />

      {/* 返现提醒、银行卡tip弹窗 */}
      <ModalTip
        visible={!!tipModalVisible}
        content={tipModalContent || '-'}
        buttons={[
          {
            name: '我知道了',
            onClick: () => {
              setTipModalVisible(false);
            },
          },
        ]}
      />

      <CouponPopup
        popup
        visible={couponVisible}
        onCancel={() => {
          setCouponVisible(false);
          onComponentTrack('click_secondary_btn', { bizKey: 'repayment' });
        }}
        dataSource={couponDataSource}
        couponData={couponInfo}
        onChoose={(data) => {
          setCouponInfo(data);
          setCouponVisible(false);
        }}
      />

      {/* 微信支付方式提醒弹窗 */}
      <ModalWechatPay
        visible={Object.keys(repayResultDataSource).length > 0}
        dataSource={repayResultDataSource}
        onSubmit={() => {
          bizTrack(REPAY_CONFIRM_POINT.POINT_13);
          handleWechatPay();
        }}
      />
    </Fragment>
  );

  const getPageView = () => {
    switch (viewName) {
      case ViewNames.LOADING:
        return getLoadingView();
      case ViewNames.FREE_REPAY:
        return getFreeRepayView();
      case ViewNames.EXCEED_REPAY:
        return getExceedRepayView();
      case ViewNames.CONFIRM:
        return getNewConfirmView();
      default:
        return getNewConfirmView();
    }
  };

  return (
    <div
      className={`${prefixCls} ${
        needShowContract ? `${prefixCls}-bottomHeighter` : ''
      }`}
    >
      {(device.weWebview || device.taroIframe) && <div className="divider" />}
      {getPageView()}
    </div>
  );
}

export default App;
