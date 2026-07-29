import { Loading, Toast } from '@shuhecomp/polyfill-js';
import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import { eventInterceptor, parseUrl, setStyle } from '@shuhejs/utils';
import React, { useCallback, useEffect, useRef, useState } from 'react';
import PullToRefresh from 'react-simple-pull-to-refresh';

import { OverdueRepayModal } from '@/components';
import MembershipSlot, {
  bannerStructure,
  modalStructure,
} from '@/components/Member';
import {
  pageTypes,
  sceneType,
  sceneTypes,
} from '@/components/Member/constants';
import { NetworkErrorView } from '@/components/NetWorkError';
import { PullDownRefreshLoading } from '@/components/PullDownRefreshLoading';
import { useMemberGray } from '@/hooks/memberGrayHooks';
import adaptAPI from '@/lib/adaptAPI';
import ComponentTrack, {
  componentTrackSwitchInit,
} from '@/lib/component-track/componentTrack';
import AmcRepayModal from '@/pages/repayment/components/repay/amcRepayModal/index';
import confplus from '@/services/confplus';
import { useTrack } from '@/utils';
import { composeParams } from '@/utils/composeParams';
import { isDev } from '@/utils/env';

import { ModalSettle, ModalTip } from '../components';
import {
  checkRepayIsH5,
  getMyRepayBillV3,
  queryOverdueBillInfo,
  setMemory,
  submitRepayAudit,
} from '../services';
import { checkBinding } from '../util';
import { ClientTrack, PAGE_NAME } from '../util/client-track';
import {
  AmcItem,
  BottomPlug,
  NavBarV3,
  NoBill,
  NoticeBar,
  OrderItem,
  RepayCardV6,
  RepayGuideBanner,
  ResignBar,
  UnUsedCouponSettleModal,
  UsedCouponSettleModal,
} from './components';
import { SafePublicityCom } from './components/safePublicity';
import { useAmcModal } from './hooks/useAmcModal';
import styles from './index.less';
import {
  MEMBER_BANNER,
  MEMBER_POPUP,
  REPAYMENT_MEMBER_TRACK,
  trackTypes,
} from './track/memberTrack';
import {
  REPAYMENT_PAGE_EXTRA_TRACK_POINT,
  REPAYMENT_PAGE_TRACK_POINT,
} from './trackPoint';
import { sortAmcBillInfoList } from './utils';

const { onComponentTrack } = ComponentTrack;

eventInterceptor.init();
componentTrackSwitchInit();

const REPAYMENT_TYPE = {
  RECENT_DAY: 'RECENT_DAY', // 近期待还
  THIS_MONTH: 'THIS_MONTH', // 本月待还
  NEXT_MONTH: 'NEXT_MONTH', // 下月待还
  TOTAL: 'TOTAL', // 全部账单
};

const LOCAL_STORAGE_KEYS = {
  confirm: 'repayment-confirm-data',
  result: 'repayment-result-data',
  bindingId: 'repayment-binding-id',
  RESIGN_RESULT: 'repayment-resign-result',
};

const CYCLE_TYPE = ['ENJOY_PAY', 'REPAY_ANY'];

const ENJOY_PAY = 'ENJOY_PAY';

function App(props) {
  const { enableV4: enableV4UI = false } = props || {};
  // 使用repaymentType 作为tab的key
  const track = useTrack(REPAYMENT_PAGE_TRACK_POINT.PAGE_NAME);
  const memberTrack = useTrack(REPAYMENT_PAGE_TRACK_POINT.PAGE_NAME);
  const notInMiniprogramWebview = !device.weWebview && !device.taroIframe;

  const [recentDayViewData, setRecentDayViewData] = useState({});
  const [recentDayViewNoData, setRecentDayViewNoData] = useState({});
  const [currentMonthViewData, setCurrentMonthViewData] = useState({});
  const [currentMonthViewNoData, setCurrentMonthViewNoData] = useState({});
  const [nextMonthViewData, setNextMonthViewData] = useState({});
  const [nextMonthViewNoData, setNextMonthViewNoData] = useState({});
  const [totalViewData, setTotalViewData] = useState({});
  const [totalViewNoData, setTotalViewNoData] = useState({});

  // 记录当前激活的tab，默认 普通账单列表
  const [activeTab, setActiveTab] = useState('normalBill'); // 枚举 normalBill,amcBill  初始化 normalBill

  const navBarV3Ref = useRef();

  const [memberBannerKey, setMemberBannerKey] = useState(0);
  const [isInitCompleted, setIsInitCompleted] = useState(false);

  // tips弹窗
  const [tipModalVisible, setTipModalVisible] = useState(false);
  const tipModalConfig = useRef({});
  // 提前还款拦截弹窗
  const [settleVisible, setSettleVisible] = useState(false);
  const settleModalConfig = useRef({});
  // 提前还款审核弹窗
  const [checkSettleModalVisible, setCheckSettleModalVisible] = useState(false);
  const checkSettleModalConfig = useRef({});
  // 账单加载超时，显示账单不全弹窗
  const [billLoadFailModalVisible, setBillLoadFailModalVisible] =
    useState(false);
  const billLoadFailModalConfig = useRef({});

  // 已使用提前还款拦截弹窗V2 （已使用优惠券）
  const [usedCouponSettleModalVisible, setUsedCouponSettleModalVisible] =
    useState(false);
  const usedCouponSettleModalConfig = useRef({});
  // 已使用提前还款拦截弹窗V2 （未使用优惠券）
  const [unUsedCouponSettleModalVisible, setUnUsedCouponSettleModalVisible] =
    useState(false);
  const unUsedCouponSettleModalConfig = useRef({});

  // 逾期还款打包弹窗
  const [overdueRepayModalVisible, setOverdueRepayModalVisible] =
    useState(false);
  const overdueRepayModalConfig = useRef({});

  // 去签约bar
  const resignInfoBarConfig = useRef({});

  const [borrowingRecordStatus, setBorrowingRecordStatus] = useState({});
  // 控制还款指南banner显示
  const [showRepayGuideBanner, setShowRepayGuideBanner] = useState(false);

  const [selectedTab, setSelectedTab] = useState(
    enableV4UI ? REPAYMENT_TYPE.TOTAL : REPAYMENT_TYPE.RECENT_DAY,
  );

  // 安全宣传资源位 数据
  const [safePublicityResource, setSafePublicityResource] = useState({});

  // add by zdliu at 20210714 for CUSTSERV-8325 《还款账单获取不到的空页面UI优化需求》
  // 异常情形时刷新按钮是否点击过，点击后如果再次失败，则不再显示刷新按钮，而需强制重新登录。
  // const noInternetDataBtnRef = useRef(false);

  //  用于判断是否发送请求获取数据
  const requestIndicator = useRef({
    [REPAYMENT_TYPE.RECENT_DAY]: true,
    [REPAYMENT_TYPE.THIS_MONTH]: true,
    [REPAYMENT_TYPE.NEXT_MONTH]: true,
    [REPAYMENT_TYPE.TOTAL]: true,
  });

  const tabItems = [
    {
      tabName: '近31天',
      tabKey: REPAYMENT_TYPE.RECENT_DAY,
    },
    {
      tabName: '本月',
      tabKey: REPAYMENT_TYPE.THIS_MONTH,
    },
    {
      tabName: '下月',
      tabKey: REPAYMENT_TYPE.NEXT_MONTH,
    },
    {
      tabName: '全部账单',
      tabKey: REPAYMENT_TYPE.TOTAL,
    },
  ];

  const setViewDataMap = {
    [REPAYMENT_TYPE.RECENT_DAY]: {
      setData: setRecentDayViewData,
      setNoData: setRecentDayViewNoData,
    },
    [REPAYMENT_TYPE.THIS_MONTH]: {
      setData: setCurrentMonthViewData,
      setNoData: setCurrentMonthViewNoData,
    },
    [REPAYMENT_TYPE.NEXT_MONTH]: {
      setData: setNextMonthViewData,
      setNoData: setNextMonthViewNoData, // 注意这里，根据实际情况选择
    },
    [REPAYMENT_TYPE.TOTAL]: {
      setData: setTotalViewData,
      setNoData: setTotalViewNoData,
    },
  };

  const isRenderMember = useMemberGray('repayment_index_member_banner');

  const getConfplusConfig = () => {
    const borrowingRecordKey = 'repayment_borrowing_record_visible_config';
    confplus.get(borrowingRecordKey).then((res) => {
      const { data = {} } = res;
      setBorrowingRecordStatus(data);
    });

    const repayGuideKey = 'businessweb_repay_guide_banner_show';
    confplus.get(repayGuideKey).then((resp) => {
      const { data = {} } = resp || {};
      const { isShowBanner = false } = data || {};
      setShowRepayGuideBanner(isShowBanner);
    });
  };

  const getPageData = (queryRepaymentType, param) => {
    const reqKey = queryRepaymentType;
    const { p_u: uid } = composeParams();

    const queryParams = {
      uid,
      repaymentType: reqKey,
      ...param,
    };

    const getMyRepayBillV3Success = (res) => {
      const { data = {} } = res || {};

      const {
        notHavePendingInfo = {},
        billInfoList = [],
        resignButtonInfo = {},
        hasNextPage = false,
        postLoanResourceInfo = {},
      } = data;

      // 更新安全宣传数据
      setSafePublicityResource(postLoanResourceInfo);
      // noInternetDataBtnRef.current = false; // 数据正确场景，需将refreshBtnClick=false（否则，‘坏好坏’场景不能再出刷新按钮）
      resignInfoBarConfig.current = resignButtonInfo;
      billLoadFailModalConfig.current = {};

      const hasListData = Boolean(billInfoList.length);
      const pageIdx = param?.pageIndex;

      const dataToSet = {
        ...data,
        pageIndex: pageIdx,
        hasNext: hasNextPage,
      };

      const { setData, setNoData } = setViewDataMap[reqKey] || {};

      if (setData && setNoData) {
        if (hasListData) {
          if (pageIdx > 1) {
            setData((prev) => {
              const originBillList = prev.billInfoList || [];
              const newBillList = originBillList.concat(billInfoList);
              return {
                ...dataToSet,
                billInfoList: newBillList,
              };
            });
          } else {
            setData(dataToSet);
          }
          setNoData({});
        } else {
          setData(data);
          setNoData(notHavePendingInfo);
        }
      } else {
        console.log('unknown view data! reqKey : ', reqKey);
      }

      setTimeout(() => {
        showResignResult();
      }, 1000);
    };

    const getMyRepayBillV3Fail = (e) => {
      console.log('getMyRepayBillV3 err: ', e);

      const { code, data } = e || {};
      // 错误码300001,说明要去人脸识别
      if (code === 300001 || data?.code === 300001) {
        const repaymentFaceUrl = device.mpaas
          ? 'huanbei://mPaaS/repaymentFace'
          : `${window.location.origin}/businessweb/repayment-face`;
        ShuheAPI.openUrl(repaymentFaceUrl);
      } else {
        checkBinding(e, () => {
          const noInternetData = {
            title: '网络不给力，请稍后重试',
            buttonName: '刷新重试',
            onButtonClick: () => {
              // noInternetDataBtnRef.current = true;
              cleanCacheDataAndGetNewData();
            },
          };

          const { setNoData } = setViewDataMap[reqKey] || {};

          if (setNoData) {
            setNoData(noInternetData);

            // 有一个tab请求的数据错误了就清空所有tab的数据
            Object.values(setViewDataMap).forEach((itm) => {
              itm.setData({});
            });
          } else {
            console.log('unknown view data in getMyRepayBillV3Fail! ');
          }
        });
      }
    };

    Loading.show();
    getMyRepayBillV3(queryParams)
      .then(getMyRepayBillV3Success, getMyRepayBillV3Fail)
      .finally(() => {
        Loading.hide();
        setIsInitCompleted(true);
      });
  };

  const getOverdueBillInfoData = (body, failCallback) => {
    const queryOverdueBillInfoSuccess = (res) => {
      const { data } = res;
      // 增加amc弹窗拦截
      if (data?.amcPopupInfo && Object.keys(data?.amcPopupInfo).length > 0) {
        showAmcRepayModal({
          visible: true,
          config: {
            amcPopupInfo: data?.amcPopupInfo,
          },
        });
        return;
      }
      console.log(data);
      const { allowMergeRepay } = data || {};
      if (allowMergeRepay) {
        generateOverdueRepayModalConfig(data);
        setOverdueRepayModalVisible(true);
      } else {
        generateOverdueRepayModalConfig({});
        setOverdueRepayModalVisible(false);
        failCallback && failCallback();
      }
    };

    const queryOverdueBillInfoFail = () => {
      Toast.info('系统异常，请稍后再试', '', 1000);
    };

    Loading.show();
    queryOverdueBillInfo(body)
      .then(queryOverdueBillInfoSuccess, queryOverdueBillInfoFail)
      .finally(Loading.hide);
  };

  const generateErrorTipModalConfig = (content) => {
    const config = {
      content,
      buttons: [
        {
          name: '我知道了',
          onClick: () => {
            setTipModalVisible(false);
          },
        },
      ],
    };
    tipModalConfig.current = config;
  };

  const generateEarlySettleTipsModalConfig = (
    { earlySettleOrderNoList, popInfo },
    productType,
  ) => {
    const {
      backgroundImageUrl,
      message,
      orderDesc,
      title,
      positiveInfo,
      negativeInfo,
    } = popInfo || {};
    const buttons = [];

    const onBtnClick = (name, action) => {
      if (action === 'SUBMIT_AUDIT') {
        onComponentTrack('click_main_btn', { bizKey: 'repayment' });
        setSettleVisible(false);
        const submitRepayAuditSuccess = (resp) => {
          const { data = {} } = resp;
          generateEarlySettleTipsModalConfig(data, productType);
          setSettleVisible(true);
        };

        const submitRepayAuditFail = (error) => {
          checkBinding(error, () => {
            generateErrorTipModalConfig(error?.message);
            setSettleVisible(false);
            setTipModalVisible(true);
          });
        };

        Loading.show('加载中');
        submitRepayAudit({
          earlySettleOrderNoList,
          productType,
        })
          .then(submitRepayAuditSuccess, submitRepayAuditFail)
          .finally(() => {
            Loading.hide();
          });
      } else {
        onComponentTrack('click_secondary_btn', { bizKey: 'repayment' });
        setSettleVisible(false);
      }
    };

    [negativeInfo, positiveInfo].forEach((itm) => {
      if (itm) {
        const { text, action } = itm || {};
        buttons.push({
          name: text,
          onClick: () => onBtnClick(text, action),
        });
      }
    });

    const config = {
      bgUrl: backgroundImageUrl,
      title,
      content: message,
      desc: orderDesc,
      buttons,
    };
    settleModalConfig.current = config;
  };

  const generateEarlySettleTipsModalV2Config = (
    earlySettleModalData,
    jumpFunc,
  ) => {
    console.log('earlySettleModalData', earlySettleModalData);
    if (earlySettleModalData.repayCheckCouponUsedPopUp) {
      usedCouponSettleModalConfig.current = {
        DialogData: earlySettleModalData,
        onCloseDialog: () => setUsedCouponSettleModalVisible(false),
        onConfirm: () => {
          setUsedCouponSettleModalVisible(false);
          jumpFunc && jumpFunc();
        },
        onCancel: () => setUsedCouponSettleModalVisible(false),
      };
      setUsedCouponSettleModalVisible(true);
    } else {
      unUsedCouponSettleModalConfig.current = {
        DialogData: earlySettleModalData,
        onCloseDialog: () => setUnUsedCouponSettleModalVisible(false),
        onConfirm: () => {
          setUnUsedCouponSettleModalVisible(false);
          jumpFunc && jumpFunc();
        },
        onCancel: () => setUnUsedCouponSettleModalVisible(false),
      };
      setUnUsedCouponSettleModalVisible(true);
    }
  };

  // 资方账单加载超时，弹出提示弹窗
  const generateTimeoutModelConfig = (modalContent = {}) => {
    const { title = '', message = '' } = modalContent;
    const confirmClick = () => setBillLoadFailModalVisible(false);
    const btns = [{ name: '我知道了', onClick: confirmClick }];
    const timeoutModalConfig = {
      title,
      content: message,
      buttons: btns,
    };
    billLoadFailModalConfig.current = timeoutModalConfig;
  };

  const generateEarlySettleModalConfig = (config = {}) => {
    const { title, message, jmpUrl } = config;

    const btns = [
      {
        name: '继续还款',
        onClick() {
          onComponentTrack('click_main_btn', { bizKey: 'repayment' });
          ShuheAPI.openUrl(jmpUrl, null, { beginFlow: true });
          setCheckSettleModalVisible(false);
        },
      },
      {
        name: '再想想',
        onClick() {
          onComponentTrack('click_secondary_btn', {
            bizKey: 'repayment',
          });
          setCheckSettleModalVisible(false);
        },
      },
    ];

    const configObj = {
      title,
      content: message,
      buttons: btns,
    };

    checkSettleModalConfig.current = configObj;
  };

  const generateOverdueRepayModalConfig = (config = {}) => {
    const closeClick = () => setOverdueRepayModalVisible(false);
    const confirmClick = (selectedList) => {
      console.log('selectedList: ', selectedList);

      const confirmTrack = (list = []) => {
        let order_no = '';
        const stage_no = [];
        list.forEach((item) => {
          order_no = item.orderNo;
          stage_no.push(item.pendingNo);
        });

        const originTrackExtraData =
          REPAYMENT_PAGE_EXTRA_TRACK_POINT.OVERDUE_REPAY_MODAL_SUBMIT.extraData(
            {
              order_no,
              stage_no,
            },
          );

        track({
          eventKey:
            REPAYMENT_PAGE_EXTRA_TRACK_POINT.OVERDUE_REPAY_MODAL_SUBMIT.key,
          eventType:
            REPAYMENT_PAGE_EXTRA_TRACK_POINT.OVERDUE_REPAY_MODAL_SUBMIT.type,
          behaviorName:
            REPAYMENT_PAGE_EXTRA_TRACK_POINT.OVERDUE_REPAY_MODAL_SUBMIT.value(),
          eventParams: device.mpaas ? originTrackExtraData : undefined,
          ...originTrackExtraData,
        });
      };

      confirmTrack(selectedList);

      const selectedParams = generateRepayCheckSubmitParams(selectedList || []);
      // 提交打包逾期的订单
      checkRepay(selectedParams);
      setOverdueRepayModalVisible(false);
    };

    const iconClick = (infoObj) => {
      console.log('infoObj: ', infoObj);
      generateErrorTipModalConfig(infoObj?.message || '');
      setTipModalVisible(true);
    };

    overdueRepayModalConfig.current = {
      dataSource: config,
      onClose: closeClick,
      onConfirm: confirmClick,
      onIconClick: iconClick,
    };
  };

  const generateRepayCheckSubmitParams = (submitStageList = []) => {
    const needSubmitStageList = submitStageList || [];

    let totalAmount = 0;
    let productType = '';
    const billCycleList = [];
    const repaymentList = [];

    needSubmitStageList.forEach((item) => {
      totalAmount += item?.repayAmt || 0;
      productType = item?.productType || '';

      if (CYCLE_TYPE.includes(item?.productType)) {
        billCycleList.push(item?.billCycle);
      } else {
        repaymentList.push({
          pendingNo: item?.pendingNo,
          stageNo: item?.stageNo,
          orderNo: item?.orderNo,
        });
      }
    });

    const checkSubmitParams = {
      billCycleList,
      productType: productType === ENJOY_PAY ? productType : '',
      repaymentList,
      repaymentType: REPAYMENT_TYPE.RECENT_DAY,
      ...(totalAmount ? { totalAmount } : {}),
    };

    return checkSubmitParams;
  };

  const jumpToNegotiateDetailPage = (jumpParam) => {
    const { orderNo } = jumpParam || {};
    let url = `${window?.origin}/businessweb/repayment-negotiateDetail?orderNo=${orderNo}`;
    if (device.mpaas) {
      url = `huanbei://mPaaS/repaymentNegotiateDetail?orderNo=${orderNo}`;
    }

    ShuheAPI.openUrl(url, {
      orderNo,
    });
  };

  const jumpToRepayConfirmPage = (dataParam, modalData) => {
    const setMemoryParams = dataParam;

    Loading.show();
    const setMemorySuccess = ({ data: res }) => {
      const { key } = res;
      const { channel: ch = '' } = composeParams();

      let urlPath = `${window.origin}${
        isDev ? '' : '/businessweb'
      }/repayment-confirm`;

      if (device.mpaas) {
        urlPath = `huanbei://mPaaS/repaymentConfirm`;
      }

      const jumpUrlParams = {
        surveyPageId: 'repayment_confirm',
        confirmKey: key,
        channel: ch,
        pageId: device.mpaas ? undefined : 'repayment_confirm',
      };

      if (isDev) {
        const { queryObj } = parseUrl(window.location.href);
        jumpUrlParams.mockScenario = queryObj.mockScenario;
      }

      const { url } = parseUrl(urlPath, jumpUrlParams);

      if (modalData) {
        generateEarlySettleModalConfig({
          ...modalData,
          jmpUrl: url,
        });
        setCheckSettleModalVisible(true);
        return;
      }

      ShuheAPI.openUrl(url, null, { beginFlow: true });
    };

    const setMemoryFail = () => Toast.info('系统异常，请稍后再试', '', 1000);

    setMemory(setMemoryParams)
      .then(setMemorySuccess, setMemoryFail)
      .finally(() => Loading.hide());
  };

  const checkRepay = async (params) => {
    Loading.show('加载中');
    try {
      const { channel = '' } = composeParams();
      params = {
        ...params,
        displayReserve:
          channel === 'atocusserdg' || channel === 'atocusserdgwx',
        repayEntrance: channel,
      };

      const resData = await checkRepayIsH5(params);
      const { data } = resData || {};

      // 增加amc弹窗拦截
      if (data?.amcPopupInfo && Object.keys(data?.amcPopupInfo).length > 0) {
        showAmcRepayModal({
          visible: true,
          config: {
            amcPopupInfo: data?.amcPopupInfo,
          },
        });
        return;
      }

      const { showDialog = false } = data;

      if (showDialog) {
        generateEarlySettleTipsModalConfig(data, params.productType);
        setSettleVisible(true);
      } else {
        // 判断是否提前还款
        const { confirmInfo, confirmInfoV2 } = data;

        let _data = { ...data, ...params };
        /**
         * Added by adam at 20211213
         * 将风险埋点数据也追加到data中，进入结果页后再删除。以做到无缝偷加
         * */
        _data.trackMap = ClientTrack.trackMap[PAGE_NAME.RepaymentBill];

        _data = JSON.stringify(_data);
        // 透传账单提交参数给还款确认页
        const submitParams = JSON.stringify(params);
        window.localStorage.setItem(LOCAL_STORAGE_KEYS.confirm, _data);

        const saveParams = {
          key: _data,
          submitParams,
          originSubmitParams: params,
        };

        if (confirmInfoV2) {
          generateEarlySettleTipsModalV2Config(confirmInfoV2, () =>
            jumpToRepayConfirmPage(saveParams, confirmInfo),
          );
        } else {
          jumpToRepayConfirmPage(saveParams, confirmInfo);
        }
      }
    } catch (e) {
      checkBinding(e, () => {
        generateErrorTipModalConfig(e?.message);
        setTipModalVisible(true);
      });
    } finally {
      Loading.hide();
    }
  };

  const onRepayBtn = (repayStageData) => {
    // console.log('repayStageData', repayStageData);

    const {
      isOverdueStage = false,
      clickStage = {},
      overdueStageList = [],
    } = repayStageData || {};

    const { negotiateRepay = false, orderNo = '' } = clickStage || {};

    const supportReapyOverdueStageList = overdueStageList?.map((i) => i) || [];

    const allowMergeOverdueRepay = Boolean(
      supportReapyOverdueStageList.length > 1,
    );

    if (negotiateRepay) {
      // 先判断协商还款, 协商还款分期走协商还款页面
      // console.log('toNegotiateRepay orderNo: ', orderNo);
      jumpToNegotiateDetailPage({ orderNo });
    } else if (isOverdueStage && allowMergeOverdueRepay) {
      // 判断分期是否逾期且该笔订单内有多期逾期可以还, 单期逾期直接还款
      const _checkSubmitParams = generateRepayCheckSubmitParams(
        supportReapyOverdueStageList || [],
      );
      const allowRepayOverdueStages = supportReapyOverdueStageList.map(
        (itm) => itm.pendingNo,
      );
      const overdueBillParams = {
        orderNo,
        stagePlanNos: allowRepayOverdueStages,
      };

      console.log('_checkSubmitParams: ', _checkSubmitParams);

      const noAllowShowOverdueBillModalFunc = () => {
        const _stageParams = generateRepayCheckSubmitParams([clickStage || {}]);
        checkRepay(_stageParams);
      };

      getOverdueBillInfoData(
        overdueBillParams,
        noAllowShowOverdueBillModalFunc,
      );
    } else {
      // 提交该笔分期
      const singleStageParams = generateRepayCheckSubmitParams([
        clickStage || {},
      ]);

      // console.log('singleStageParams', singleStageParams);
      checkRepay(singleStageParams);
    }
  };

  const goResign = () => {
    const { url = '' } = resignInfoBarConfig.current.reSignButtonBo || {};
    if (url) {
      sessionStorage.removeItem(LOCAL_STORAGE_KEYS.RESIGN_RESULT);
      const { fullPath, queryObj } = parseUrl(url);
      if (fullPath.includes('mPaaS')) {
        ShuheAPI.openUrl(url);
      } else {
        ShuheAPI.openUrl(url, queryObj, null, (res) => {
          const result = {};
          if (res?.code === 2) {
            result.reason = res?.data?.subMsg || '未知原因';
          }
          result.success = res?.code === 0;
          result.code = res?.code;
          result.alipay = url.includes('type=alipay');
          // 待还页面每次进来都会自动刷新，因此openModule中不能立即提示，而是先存storage，等刷新后再提示结果
          sessionStorage.setItem(
            LOCAL_STORAGE_KEYS.RESIGN_RESULT,
            JSON.stringify(result),
          );
        });
      }
    }
  };

  const showResignResult = () => {
    const result = JSON.parse(
      sessionStorage.getItem(LOCAL_STORAGE_KEYS.RESIGN_RESULT),
    );
    if (result) {
      // 0 成功 2 失败 3 取消

      if (result.code === 0) {
        Toast.info('绑定成功');
      } else if (result.code === 2) {
        const config = {
          content: '绑定失败，'.concat(result.reason),
          buttons: [
            {
              type: 'default',
              name: '取消',
              onClick: () => {
                setTipModalVisible(false);
                onComponentTrack('click_secondary_btn', {
                  bizKey: 'repayment',
                });
              },
            },
            {
              type: 'primary',
              name: '再次尝试',
              onClick: () => {
                setTipModalVisible(false);
                goResign();
                onComponentTrack('click_main_btn', { bizKey: 'repayment' });
              },
            },
          ],
        };
        tipModalConfig.current = config;
        setTipModalVisible(true);
      }
      sessionStorage.removeItem(LOCAL_STORAGE_KEYS.RESIGN_RESULT);
    }
  };

  const matchVisibleViewData = useCallback(() => {
    const nowViewKey = selectedTab;
    let nowViewData = {};

    switch (nowViewKey) {
      case REPAYMENT_TYPE.RECENT_DAY:
        nowViewData = recentDayViewData;
        break;

      case REPAYMENT_TYPE.THIS_MONTH:
        nowViewData = currentMonthViewData;
        break;

      case REPAYMENT_TYPE.NEXT_MONTH:
        nowViewData = nextMonthViewData;
        break;

      case REPAYMENT_TYPE.TOTAL:
        nowViewData = totalViewData;
        break;

      default:
        console.log('unknown view data! nowViewData : ', nowViewData);
        break;
    }

    // 数据切换后重置滚动高度
    document.body.scrollTop = 0;

    return nowViewData;
  }, [
    currentMonthViewData,
    nextMonthViewData,
    recentDayViewData,
    selectedTab,
    totalViewData,
  ]);

  const matchVisibleViewNoData = useCallback(() => {
    const nowViewKey = selectedTab;
    let nowViewNoData = {};

    switch (nowViewKey) {
      case REPAYMENT_TYPE.RECENT_DAY:
        nowViewNoData = recentDayViewNoData;
        break;

      case REPAYMENT_TYPE.THIS_MONTH:
        nowViewNoData = currentMonthViewNoData;
        break;

      case REPAYMENT_TYPE.NEXT_MONTH:
        nowViewNoData = nextMonthViewNoData;
        break;

      case REPAYMENT_TYPE.TOTAL:
        nowViewNoData = totalViewNoData;
        break;

      default:
        console.log('unknow view data! nowViewNoData : ', nowViewNoData);
        break;
    }

    // 数据切换后重置滚动高度
    document.body.scrollTop = 0;

    return nowViewNoData;
  }, [
    currentMonthViewNoData,
    nextMonthViewNoData,
    recentDayViewNoData,
    selectedTab,
    totalViewNoData,
  ]);

  const { showAmcRepayModal, amcRepayModalVisible, amcRepayModalConfig } =
    useAmcModal({
      matchVisibleViewData,
      onRepayBtn,
      setActiveTab,
    });

  const checkAmcNeedPopup = useCallback(
    (orderItem) => {
      const dataSource = matchVisibleViewData() || {};
      const { amcPopupInfo } = dataSource;
      const { needPayList = [] } = amcPopupInfo || {};
      // 查找需要弹窗的数据中是否有同一账单下的待还amc
      const needPayAmc = needPayList?.find(
        (item) => item.orderNo === orderItem?.orderNo,
      );

      if (needPayAmc && needPayAmc?.pendingNo && needPayAmc?.stageNo) {
        return {
          amcPopupInfo,
          needPayAmcItem: needPayAmc,
        };
      }
      return undefined;
    },
    [matchVisibleViewData],
  );

  const handlePageData = (queryKey, params) => {
    const judgeNeedSendRequestFlag = requestIndicator.current[queryKey];

    if (judgeNeedSendRequestFlag) {
      requestIndicator.current[queryKey] = false;
      getPageData(queryKey, params);
    } else {
      console.log('no getData: ', queryKey);
    }
  };

  const renderNoticeBar = (noticeInfo = {}, reSignInfo = {}) => {
    const isNoticeBar = Boolean(Object.keys(noticeInfo).length);

    if (isNoticeBar) {
      return <NoticeBar noticeInfo={noticeInfo} />;
    } else {
      const { reSignText = '' } = reSignInfo;

      return <ResignBar goResign={goResign} reSignText={reSignText} />;
    }
  };

  const renderTabBar = () => {
    const renderTabItem = (itm = {}, idx) => {
      const { tabName: clickTabName, tabKey: repayKey } = itm;

      const handleTabClick = () => {
        track({
          eventKey:
            REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_BILL_FILTER_TAB_CLICK.key,
          eventType:
            REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_BILL_FILTER_TAB_CLICK.type,
          behaviorName:
            REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_BILL_FILTER_TAB_CLICK.value(
              clickTabName,
            ),
        });

        if (repayKey === selectedTab) {
          // 重复点击同一个tab 不处理任何事件
          return;
        }

        if (repayKey === REPAYMENT_TYPE.TOTAL) {
          let jumpToAllBillPageUrl = `${window?.origin}/businessweb/repayment-allBill`;
          if (device.mpaas) {
            jumpToAllBillPageUrl = 'huanbei://mPaaS/repaymentAllBill';
          }
          console.log('jumpToAllBillPageUrl: ', jumpToAllBillPageUrl);
          ShuheAPI.openUrl(jumpToAllBillPageUrl);
        } else {
          handlePageData(repayKey);
          setSelectedTab(repayKey);
        }
      };

      return (
        <div
          key={idx}
          className={`${styles.repaymentTabItem} ${
            selectedTab === repayKey ? styles.repaymentTabItemSelected : ''
          }`}
          onClick={handleTabClick}
        >
          {clickTabName}
        </div>
      );
    };

    return (
      <div className={styles.repaymentTabBarV2}>
        {tabItems.map(renderTabItem)}
      </div>
    );
  };

  const renderCard = (dataSource = {}, amcBillInfo = {}) => {
    const { queryFailExplain = '' } = dataSource;

    const handleTimeoutModalClick = () => {
      generateTimeoutModelConfig({
        message: queryFailExplain,
      });
      setBillLoadFailModalVisible(true);
    };

    return (
      <RepayCardV6
        dataSource={dataSource}
        timeoutModalClick={handleTimeoutModalClick}
        hasBorrowingRecord={borrowingRecordStatus?.[selectedTab]}
        enableV4UI={enableV4UI}
        setActiveTab={setActiveTab}
        activeTab={activeTab}
        amcBillInfo={amcBillInfo}
      />
    );
  };

  const renderBillListContent = (list = [], billType) => {
    const notEmpty = Boolean(list.length);

    // ** 依据 billType 决定渲染的账单列表类型， amcBill 表示其他服务费 使用对应组件AmcItem
    const RealItem = billType === 'amcBill' ? AmcItem : OrderItem;

    return notEmpty ? (
      list.map((item) => (
        <React.Fragment key={`${item.orderNo}-${Math.random()}`}>
          <RealItem
            dataSource={item}
            onRepayBtn={(...args) => {
              onRepayBtn(...args);
            }}
            checkAmcNeedPopup={checkAmcNeedPopup}
            showAmcRepayModal={showAmcRepayModal}
          />
          <div className={styles.divider} />
        </React.Fragment>
      ))
    ) : (
      <>
        <div className={styles.divider} />
        <div className={styles.divider} />
        <div className={styles.divider} />
        <NoBill desc="暂无待还" />
        <div className={styles.divider} />
        <div className={styles.divider} />
        <div className={styles.divider} />
        <div className={styles.divider} />
      </>
    );
  };

  const renderRepayGuideEntry = () => {
    const handleBottomBannerClick = () => {
      let url = '';
      const queryParmas = '?guideType=REPAYMENT';
      if (device.mpaas) {
        const tmpUrl = encodeURIComponent(`/miscweb/guide${queryParmas}`);
        url = `huanbei://lc/wm?relativeUrl=${tmpUrl}`;
      } else {
        url = `${window.origin}/miscweb/guide${queryParmas}`;
      }
      console.log('jumpToGuide: ', url);
      ShuheAPI.openUrl(url);
    };

    return showRepayGuideBanner ? (
      <RepayGuideBanner onClick={handleBottomBannerClick} />
    ) : null;
  };

  const renderMembershipSlot = () => {
    const handleBannerTrack = (params) => {
      const { element, trackType, repayShowContentVo } = params || {};
      const { buttonUrl = '' } = repayShowContentVo || {};

      const isBanner = element === bannerStructure.BANNER;

      const isBannerBtn = element === bannerStructure.BANNER_BUTTON;

      const isClick = trackType === trackTypes.CLICK;

      const isExposure = trackType === trackTypes.EXPOSURE;

      if (isBanner && isExposure) {
        memberTrack({
          eventKey: MEMBER_BANNER.BANNER_EXPOSURE.key,
          eventType: MEMBER_BANNER.BANNER_EXPOSURE.type,
          behaviorName: MEMBER_BANNER.BANNER_EXPOSURE.value,
        });
        // 同时上报本页面资源位曝光
        memberTrack({
          eventKey: REPAYMENT_MEMBER_TRACK.MEMBER_RES_EXPOSURE.key,
          eventType: REPAYMENT_MEMBER_TRACK.MEMBER_RES_EXPOSURE.type,
          behaviorName: REPAYMENT_MEMBER_TRACK.MEMBER_RES_EXPOSURE.value,
        });
        // 同时上报链接曝光
        memberTrack({
          eventKey: REPAYMENT_MEMBER_TRACK.MEMBER_LINK_EXPOSURE.key,
          eventType: REPAYMENT_MEMBER_TRACK.MEMBER_LINK_EXPOSURE.type,
          behaviorName:
            REPAYMENT_MEMBER_TRACK.MEMBER_LINK_EXPOSURE.value.replace(
              '${}',
              buttonUrl,
            ),
        });
      }

      if (isBannerBtn && isClick) {
        memberTrack({
          eventKey: MEMBER_BANNER.BANNER_BUTTON_CLICK.key,
          eventType: MEMBER_BANNER.BANNER_BUTTON_CLICK.type,
          behaviorName: MEMBER_BANNER.BANNER_BUTTON_CLICK.value,
        });
        // 同时上报本页面资源位点击
        memberTrack({
          eventKey: REPAYMENT_MEMBER_TRACK.MEMBER_RES_CLICK.key,
          eventType: REPAYMENT_MEMBER_TRACK.MEMBER_RES_CLICK.type,
          behaviorName: REPAYMENT_MEMBER_TRACK.MEMBER_RES_CLICK.value,
        });
        // 同时上报本页面按钮点击
        memberTrack({
          eventKey: REPAYMENT_MEMBER_TRACK.MEMBER_BTN_CLICK.key,
          eventType: REPAYMENT_MEMBER_TRACK.MEMBER_BTN_CLICK.type,
          behaviorName: REPAYMENT_MEMBER_TRACK.MEMBER_BTN_CLICK.value,
        });
        // 同时上报链接点击
        memberTrack({
          eventKey: REPAYMENT_MEMBER_TRACK.MEMBER_LINK_CLICK.key,
          eventType: REPAYMENT_MEMBER_TRACK.MEMBER_LINK_CLICK.type,
          behaviorName: REPAYMENT_MEMBER_TRACK.MEMBER_LINK_CLICK.value.replace(
            '${}',
            buttonUrl,
          ),
        });
      }

      if (isBannerBtn && isExposure) {
        memberTrack({
          eventKey: MEMBER_BANNER.BANNER_BUTTON_EXPOSURE.key,
          eventType: MEMBER_BANNER.BANNER_BUTTON_EXPOSURE.type,
          behaviorName: MEMBER_BANNER.BANNER_BUTTON_EXPOSURE.value,
        });
        memberTrack({
          eventKey: REPAYMENT_MEMBER_TRACK.MEMBER_BTN_EXPOSURE.key,
          eventType: REPAYMENT_MEMBER_TRACK.MEMBER_BTN_EXPOSURE.type,
          behaviorName: REPAYMENT_MEMBER_TRACK.MEMBER_BTN_EXPOSURE.value,
        });
      }
    };

    const handleMemberPopupTrack = (params) => {
      const { element, trackType } = params || {};
      const isModal = element === modalStructure.MODAL;

      const isCloseIcon = element === modalStructure.CLOSE_ICON;

      const isMainBtn = element === modalStructure.MAIN_BUTTON;

      const isClick = trackType === trackTypes.CLICK;

      const isExposure = trackType === trackTypes.EXPOSURE;

      if (isModal && isExposure) {
        memberTrack({
          eventKey: MEMBER_POPUP.POPUP_EXPOSURE.key,
          eventType: MEMBER_POPUP.POPUP_EXPOSURE.type,
          behaviorName: MEMBER_POPUP.POPUP_EXPOSURE.value,
        });
      }

      if (isMainBtn && isClick) {
        memberTrack({
          eventKey: MEMBER_POPUP.POPUP_BUTTON_CLICK.key,
          eventType: MEMBER_POPUP.POPUP_BUTTON_CLICK.type,
          behaviorName: MEMBER_POPUP.POPUP_BUTTON_CLICK.value,
        });
      }

      if (isClick && isCloseIcon) {
        memberTrack({
          eventKey: MEMBER_POPUP.POPUP_CLOSE_CLICK.key,
          eventType: MEMBER_POPUP.POPUP_CLOSE_CLICK.type,
          behaviorName: MEMBER_POPUP.POPUP_CLOSE_CLICK.value,
        });
      }
    };

    return isRenderMember ? (
      <>
        <MembershipSlot
          key={memberBannerKey}
          pageType={pageTypes.BILL_PAGE}
          scene={sceneTypes.VIP_REPAY_TYING_SCENE}
          bannerTrackCallback={handleBannerTrack}
          memberPopupTrackCallback={handleMemberPopupTrack}
          sceneType={sceneType.REPAYMENT_PAGE} // 会员开通资源位来源 待还页
          plugComp={<BottomPlug isV2 />}
        >
          <div className={`${styles.membershipSlotBarBox}`} />
        </MembershipSlot>
      </>
    ) : (
      <BottomPlug isV2 />
    );
  };

  // const renderBottomBar = () => {
  //   return <div className={styles.bottomBarBox}>没有更多了</div>;
  // };

  const renderNoDataViewPage = () => {
    const dataSource = matchVisibleViewData() || {};
    const noDataSource = matchVisibleViewNoData() || {};
    const { headTips = {}, resignButtonInfo = {} } = dataSource;

    const { notHavePendingMsg = '', notHavePendingButtonBo = {} } =
      noDataSource;

    const { text = '', url = '' } = notHavePendingButtonBo;

    const isNetworkError = !notHavePendingMsg; // 服务端返回非200 httpcode，此时为网络错误无账单数据

    return (
      <>
        {renderNoticeBar(headTips, resignButtonInfo)}

        {!enableV4UI && <div className={styles.divider} />}

        {!enableV4UI && renderTabBar()}

        <SafePublicityCom
          track={track}
          safePublicityResource={safePublicityResource}
          emptySpace={<div className={styles.divider} />}
        />

        {renderCard()}

        <div className={styles.divider} />

        {isNetworkError ? (
          <NetworkErrorView {...noDataSource} />
        ) : (
          <>
            <div className={styles.divider} />
            <div className={styles.divider} />
            <div className={styles.divider} />

            <NoBill
              desc={notHavePendingMsg}
              btnName={text}
              onBtnClick={() => ShuheAPI.openUrl(url)}
            />
            <div className={styles.divider} />
            <div className={styles.divider} />
            <div className={styles.divider} />
          </>
        )}

        <div className={styles.divider} />

        {/* {renderMembershipSlot()} */}
        {/* {renderRepayGuideEntry()} */}
        {/* <div className={styles.divider} /> */}
      </>
    );
  };

  const renderModalArea = () => {
    return (
      <>
        {/* 页面弹窗区域 */}
        <ModalTip visible={tipModalVisible} {...tipModalConfig.current} />
        <ModalSettle visible={settleVisible} {...settleModalConfig.current} />
        <ModalSettle
          visible={billLoadFailModalVisible}
          {...billLoadFailModalConfig.current}
        />
        <ModalSettle
          visible={checkSettleModalVisible}
          {...checkSettleModalConfig.current}
        />
        <UnUsedCouponSettleModal
          visible={unUsedCouponSettleModalVisible}
          {...unUsedCouponSettleModalConfig.current}
        />
        <UsedCouponSettleModal
          visible={usedCouponSettleModalVisible}
          {...usedCouponSettleModalConfig.current}
        />
        <OverdueRepayModal
          visible={overdueRepayModalVisible}
          {...overdueRepayModalConfig.current}
        />
        <AmcRepayModal
          visible={amcRepayModalVisible}
          {...amcRepayModalConfig}
        />
      </>
    );
  };

  const renderNormalViewPage = () => {
    const dataSource = matchVisibleViewData() || {};

    const {
      headTips = {},
      resignButtonInfo = {},
      topCardInfo = {},
      billInfoList = [],
      amcBillInfo = {}, // 包含了 “其他服务费'tab'的'列表'和'头部卡片'信息”
    } = dataSource;

    const billInfoListHasData = Boolean(billInfoList.length);

    // amc费用信息
    const { billInfoList: amcBillInfoList = [], topCardInfo: amcCardInfo } =
      amcBillInfo;
    const amcListExist =
      !!amcCardInfo?.pendingRepayCnt && !!amcBillInfoList.length;
    const isMainTab = activeTab === 'normalBill';

    // const isNotTotalView = selectedTab !== REPAYMENT_TYPE.TOTAL;

    return (
      <>
        {/* 顶部通告栏&签约栏&tab栏区域 */}
        {renderNoticeBar(headTips, resignButtonInfo)}

        {!enableV4UI && <div className={styles.divider} />}

        {!enableV4UI && renderTabBar()}

        <SafePublicityCom
          track={track}
          safePublicityResource={safePublicityResource}
          emptySpace={<div className={styles.divider} />}
        />

        {/* 账单信息卡片区域 */}

        {renderCard(topCardInfo, amcBillInfo)}

        <div className={styles.divider} />

        {/* 非全部账单tab点击，若无账单数据不渲染tab栏以下部分 */}
        {/* 账单列表区域 */}
        {billInfoListHasData && (
          <div className={isMainTab ? '' : styles.billListHidden}>
            {renderBillListContent(billInfoList)}

            {/* {renderMembershipSlot()} */}
            {/* {renderRepayGuideEntry()} */}

            {/* <div className={styles.divider} /> */}
            {/* {renderBottomBar()} */}

            {/* <BottomPlug /> */}
          </div>
        )}
        {/* amc账单，渲染amc账单列表 */}
        {amcListExist && (
          <div className={isMainTab ? styles.billListHidden : ''}>
            {renderBillListContent(
              sortAmcBillInfoList(amcBillInfoList),
              'amcBill',
            )}
          </div>
        )}
      </>
    );
  };

  const dynamicRender = () => {
    // 异常显示 后端配置文案
    const noDataSource = matchVisibleViewNoData();

    const isNoDataSourceConfig = Boolean(Object.keys(noDataSource).length);

    const navBarV3Height = navBarV3Ref.current?.clientHeight || 0;
    const pageContentDivStyl = {
      minHeight: `calc(100vh - ${navBarV3Height}px)`,
    };

    return (
      <div
        className={styles.repaymentPageV6}
        style={notInMiniprogramWebview ? pageContentDivStyl : {}}
      >
        {isNoDataSourceConfig ? renderNoDataViewPage() : renderNormalViewPage()}

        {isInitCompleted && (
          <>
            {renderMembershipSlot()}
            {renderRepayGuideEntry()}
          </>
        )}

        <BottomPlug />

        {isNoDataSourceConfig ? null : renderModalArea()}
      </div>
    );
  };

  const cleanAllPageData = () => {
    // setRecentDayViewData({});
    // setCurrentMonthViewData({});
    // setNextMonthViewData({});
    setNextMonthViewNoData({});
    setCurrentMonthViewNoData({});
    setRecentDayViewNoData({});
    setTotalViewNoData({});
  };

  const cleanCacheDataAndGetNewData = () => {
    requestIndicator.current = {
      [REPAYMENT_TYPE.RECENT_DAY]: true,
      [REPAYMENT_TYPE.THIS_MONTH]: true,
      [REPAYMENT_TYPE.NEXT_MONTH]: true,
      [REPAYMENT_TYPE.TOTAL]: true,
    };
    cleanAllPageData();
    const resetSelectTab = (prev) => {
      handlePageData(prev);
      return prev;
    };
    setSelectedTab(resetSelectTab);
  };

  const handlePullRefresh = () => {
    // 下拉刷新时保证会员banner组件重新渲染，重新请求会员banner数据
    setMemberBannerKey((pre) => pre + 1);
    return Promise.resolve(cleanCacheDataAndGetNewData());
  };

  const cleanLocalMemory = () => {
    window.localStorage.removeItem(LOCAL_STORAGE_KEYS.bindingId);
    window.localStorage.removeItem(LOCAL_STORAGE_KEYS.confirm);
    window.localStorage.removeItem(LOCAL_STORAGE_KEYS.result);
  };

  const pageVisibleCallback = () => {
    const apiFaceVerifyFlag = 'back_from_repayment_face';

    localStorage.removeItem(apiFaceVerifyFlag);

    if (device.weWebview || device.taroIframe) {
      // 小程序webview环境和App中保持一致，上个页面返回后刷新页面

      const pageDidBecomeVisibleCallbackInMiniProgramWebView = () => {
        const backFromFacePage = localStorage.getItem(apiFaceVerifyFlag);
        if (backFromFacePage) {
          localStorage.removeItem(apiFaceVerifyFlag);
          if (device.ios && device.weWebview) {
            const timer = setInterval(() => {
              ShuheAPI.popWindow();
            }, 100);
            setTimeout(() => {
              clearInterval(timer);
            }, 5000);
          } else {
            ShuheAPI.popWindow();
          }
        } else {
          cleanCacheDataAndGetNewData();
        }
      };

      ShuheAPI.pageDidBecomeVisible(
        pageDidBecomeVisibleCallbackInMiniProgramWebView,
        { once: false },
      );
    }

    if (device.isInApp) {
      const pageDidBecomeVisibleCallbackInApp = () => {
        cleanLocalMemory();

        const backFromFacePage = localStorage.getItem(apiFaceVerifyFlag);
        if (backFromFacePage) {
          localStorage.removeItem(apiFaceVerifyFlag);
          ShuheAPI.popWindow();
        } else {
          cleanCacheDataAndGetNewData();
        }
      };

      // 延迟注入事件，解决ios和安卓pageDidBecomeVisible两端不一致问题
      setTimeout(() => {
        adaptAPI.pageDidBecomeVisible(pageDidBecomeVisibleCallbackInApp);
      }, 2000);
    }
  };

  const setBindingId = () => {
    const { t_pp: tPP = '' } = composeParams();
    if (tPP && !window.localStorage.getItem(LOCAL_STORAGE_KEYS.bindingId)) {
      const bindingId = tPP.split('/').pop();
      window.localStorage.setItem(LOCAL_STORAGE_KEYS.bindingId, bindingId);
    }
  };

  useEffect(() => {
    track({
      eventName: '我的账单_近期待还页_页面曝光',
      eventKey: 'c24c53a5-7ccf-496f-be53-c2d509f20999',
      eventType: '$show',
    });

    !enableV4UI &&
      tabItems.forEach((tab) => {
        const { tabName: trackTabName } = tab || {};
        track({
          eventKey:
            REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_BILL_FILTER_TAB_EXPOSURE.key,
          eventType:
            REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_BILL_FILTER_TAB_EXPOSURE.type,
          behaviorName:
            REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_BILL_FILTER_TAB_EXPOSURE.value(
              trackTabName,
            ),
        });
      });

    cleanLocalMemory();

    pageVisibleCallback();

    setBindingId();

    ClientTrack.start(PAGE_NAME.RepaymentBill);

    getConfplusConfig();

    handlePageData(selectedTab);

    // android dmlife容器链接参数上加上 titleBarHidden=1 隐藏导航栏
    // ios 隐藏导航栏的方式 需要加如下代码
    // 在这里设置 为了修复ios设备页面进入时原生导航还会出现
    // 新增鸿蒙dmlife支持隐藏原生导航栏
    if (device.dmlife && (device.ios || device.hos)) {
      ShuheAPI.updateNavigationBar({
        navBarHidden: true,
        showWebFullScreen: true,
      });
    }

    // 设置文档标题
    document.title = '我的账单';

    // 禁止右滑返回到首页,仅ios支持该功能
    if (device.ios) {
      ShuheAPI.setGestureBack(false);
    }

    // 设置页面背景色
    setStyle(document.body, { backgroundColor: '#f8f9fd' });
  }, []);

  useEffect(() => {
    if (overdueRepayModalVisible) {
      const { dataSource: ds = {} } = overdueRepayModalConfig.current || {};
      const { repayPlanDetails = [] } = ds;
      console.log('overdueRepayModalVisible: ', ds);

      let order_no = '';
      const stage_no = [];

      repayPlanDetails?.forEach((stage) => {
        order_no = stage.orderNo;
        stage_no.push(stage.pendingNo);
      });

      const originTrackExtraData =
        REPAYMENT_PAGE_EXTRA_TRACK_POINT.OVERDUE_REPAY_MODAL_EXPOSURE.extraData(
          {
            order_no,
            stage_no,
          },
        );

      track({
        eventKey:
          REPAYMENT_PAGE_EXTRA_TRACK_POINT.OVERDUE_REPAY_MODAL_EXPOSURE.key,
        eventType:
          REPAYMENT_PAGE_EXTRA_TRACK_POINT.OVERDUE_REPAY_MODAL_EXPOSURE.type,
        behaviorName:
          REPAYMENT_PAGE_EXTRA_TRACK_POINT.OVERDUE_REPAY_MODAL_EXPOSURE.value(),
        eventParams: device.mpaas ? originTrackExtraData : undefined,
        ...originTrackExtraData,
      });
    }
  }, [overdueRepayModalVisible]);

  return (
    <React.Fragment>
      {notInMiniprogramWebview ? (
        <NavBarV3 ref={navBarV3Ref} navTitle="我的账单" />
      ) : null}
      <PullToRefresh
        onRefresh={handlePullRefresh}
        resistance={3}
        pullingContent=""
        refreshingContent={<PullDownRefreshLoading />}
      >
        {dynamicRender()}
      </PullToRefresh>
    </React.Fragment>
  );
}

export default App;
