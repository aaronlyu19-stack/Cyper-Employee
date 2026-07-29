/* eslint-disable no-useless-escape */
import { Loading, Toast } from '@shuhecomp/polyfill-js';
import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import { parseUrl } from '@shuhejs/utils';
import { useEffect, useMemo, useRef, useState } from 'react';
import { connect } from 'umi';

import { Dialog2, OverdueRepayModal } from '@/components';
import NavBarCustom from '@/components/CustomNavBar';
import { EarlySettlementSurvey } from '@/components/EarlySettlementSurvey';
import { ModalTip } from '@/components/NormalModal';
import adaptAPI from '@/lib/adaptAPI';
import AmcRepayModal from '@/pages/repayment/components/repay/amcRepayModal';
import type { IOverdueBillInfoResponse } from '@/pages/tradeRecord/services/type/overdueBillInfoTypes';
import type {
  IAmcSubmitData,
  IRepayCheckSubmitParams,
  IRepayCheckSubmitResponse,
} from '@/pages/tradeRecord/services/type/repayCheckSubmitTypes';
import confplus from '@/services/confplus';
import { composeParams } from '@/utils/composeParams';
import { isDev } from '@/utils/env';
import { getFlowId, removeFlowId, TRACK_FIELD } from '@/utils/flowTrack';
import { getRepaymentConfirmBaseUrl } from '@/utils/get-link';
import { useTrack } from '@/utils/index';
import { openUrlByEnv } from '@/utils/openurlBaseEnv';

import {
  formatEventData,
  getTrackData,
  getTrackPageName,
} from '../utils/autoTrackPoint/trackData_1';
import { addNoticeToCalendar } from '../utils/calendar';
import EarlySettleDailogV1 from './components/earlySettleDailogV1';
import EarlySettleDailogV2 from './components/earlySettleDailogV2';
import MainDetailCard from './components/mainDetailCard';
import NoticeBarComs from './components/noticeBarCom';
import RepayDialog from './components/repayDialog';
import RepaymentDetailList from './components/repaymentDetailList';
import RuleDialog from './components/repayRuleDialog';
import TopTipsBar from './components/topTipsBar';
import {
  NOTICE_ACTICE_MAP,
  REPAY_PLAN_STATUS_MAP,
  REPAY_STATUS_MAP,
} from './constant';
import { useAmcRepayModal } from './hooks/useAmcRepayModal';
import { useEarlySettlementSurvey } from './hooks/useEarlySettlementSurvey';
import styles from './index.less';
import { getRepayType } from './repayType';
import { getRepayTargetStage } from './utils';

interface ILoanDetailProps {
  dispatch: any;
  loanDetailStore: any;
  loading: any;
}

interface IFetchLoanDetailParams {
  orderNo: string;
  repayType?: string;
}

interface IHandleRepayOptions {
  /** AMC 弹窗确认后的还款提交参数 */
  amcSubmitData?: IAmcSubmitData;
  /** 是否允许在试算成功后插入提前结清问卷 */
  enableEarlySettlementSurvey?: boolean;
}

const trackDataBase = getTrackData('tradeRecordLoanDetail');
const trackDataExtra = getTrackData('tradeRecordLoanDetailExtra');
const trackData = { ...trackDataBase, ...trackDataExtra };
console.log('debug-trackData', trackData);

const getLoadingStatus = (loading: any) => {
  if (!loading?.models?.loanDetailStore) {
    return false;
  }

  const effectsToExclude = [
    'loanDetailStore/fetchRepayLogPage',
    'loanDetailStore/getRepayRuleDialogContent',
  ];

  const isAnyEffectLoading = effectsToExclude.some(
    (effect) => loading?.effects?.[effect],
  );

  return loading?.models?.loanDetailStore && !isAnyEffectLoading;
};

const scrollBoxId = 'loanDetailPageScrollBox';
const LoanDetailPage = (props: ILoanDetailProps) => {
  const allParams = composeParams();
  const { orderNo, uid, p_u } = allParams;

  const _track = useTrack(getTrackPageName('tradeRecordLoanDetail'));
  const track = (trackId: string, ...args: any[]) => {
    _track(formatEventData(trackData[trackId], ...args));
  };
  /* 埋点补充，需要同时上报订单号、分期号等数据，因此封装另一个埋点方法 */
  const trackExtra = (trackId: string, extraParams: any = {}) => {
    _track({
      ...trackData[trackId],
      ...extraParams,
      order_no: orderNo,
    });
  };
  const { dispatch, loanDetailStore, loading: modelLoading } = props;
  const {
    dataSource,
    modalConfig,
    modalVisible,
    ruleDialogConfig,
    ruleDialogVisible,
    repayDialogConfig,
    repayDialogContinueData,
    repayDialogVisible,
    earlySettleDailogV1Config,
    earlySettleDailogV1Visible,
    earlySettleDailogV2Config,
    earlySettleDailogV2Visible,
    overdueRepayModalVisible,
    overdueRepayModalConfig,
    calendarData,
  } = loanDetailStore || {};

  const uncooperativeAssetModalIsShow = useRef<boolean>(false);
  const addCalendarClicked = useRef<boolean>(false);

  // AMC 还款弹窗 Hook
  const {
    amcModalVisible,
    amcModalConfig,
    handleAmcModalShow,
    handleAmcModalClose,
    getAmcSubmitData,
  } = useAmcRepayModal();
  const surveyTrack = (params: Record<string, unknown>) => {
    _track(params);
  };
  const {
    surveyVisible,
    surveyRenderData,
    submitting: surveySubmitting,
    openEarlySettlementSurvey,
    handleCancel: handleSurveyCancel,
    handleSkip: handleSurveySkip,
    handleNext: handleSurveyNext,
    handleSubmit: handleSurveySubmit,
  } = useEarlySettlementSurvey({
    orderNo: dataSource?.orderNo || orderNo,
    track: surveyTrack,
  });

  useEffect(() => {
    Loading.hide();
    const currentPageLoading = getLoadingStatus(modelLoading);
    console.log('debug-loading', currentPageLoading);
    if (currentPageLoading) {
      Loading.show();
    } else {
      Loading.hide();
    }
  }, [modelLoading]);

  useEffect(() => {
    _track({
      eventName: '借还详情页V2_页面曝光',
      eventKey: 'e777c36e-cfef-4dbd-811a-3591c51b3f8b',
      eventType: '$show',
    });
  });

  const modalMountNode = useRef<any>(); // 弹窗挂载节点
  const popupEventFunc = useRef<any>({
    confirm: null,
    cancel: null,
  }); // 拦截弹窗确认后事件

  useEffect(() => {
    document.title = '借款详情'; // 小程序中导航栏名称可生效
    // android dmlife容器链接参数上加上 titleBarHidden=1 隐藏导航栏
    ShuheAPI.updateNavigationBar({
      navBarHidden: true,
      showWebFullScreen: true,
    });
  }, []);

  // 初始化数据
  useEffect(() => {
    fetchLoanDetailData();
    dispatch({
      type: 'loanDetailStore/getCalendarData',
      payload: {
        params: { orderNo },
      },
    });
    dispatch({
      type: 'loanDetailStore/getLoanDetailConfig',
    });
    pageDidVisibleReloadPage();
  }, []);

  useEffect(() => {
    const { uid: _uid, bank, assetId, productCd } = dataSource || {};
    if (bank && assetId && productCd && orderNo) {
      dispatch({
        type: 'loanDetailStore/getRepayRuleDialogContent',
        payload: {
          params: {
            uid: _uid || uid || p_u,
            bank,
            assetId,
            productCd,
            orderNo,
          },
        },
      });
    }

    const { uncooperativeAsset, uncooperativeAssetTips } = dataSource || {};
    // 非合作资方弹窗
    if (
      uncooperativeAsset &&
      uncooperativeAssetTips &&
      !uncooperativeAssetModalIsShow.current
    ) {
      Dialog2.show({
        content: (
          // eslint-disable-next-line react/no-danger
          <div dangerouslySetInnerHTML={{ __html: uncooperativeAssetTips }} />
        ),
        showCancelButton: false,
        title: '重要提示',
        confirmText: '我知道了',
      });
      uncooperativeAssetModalIsShow.current = true;
    }
  }, [dataSource, dispatch]);

  const fetchLoanDetailData = () => {
    const repayType = getRepayType();
    const params: IFetchLoanDetailParams = { orderNo };

    if (repayType) {
      params.repayType = repayType;
    }

    dispatch({
      type: 'loanDetailStore/initLoanDetailData',
      payload: { params },
    });
  };

  const pageDidVisibleReloadPage = () => {
    if (device.isInApp) {
      const timer = setTimeout(() => {
        adaptAPI.pageDidBecomeVisible(fetchLoanDetailData);
        clearTimeout(timer);
      }, 2000);
    } else {
      ShuheAPI.pageDidBecomeVisible(() => fetchLoanDetailData(), {
        once: false,
      });
    }
  };

  // 页面跳转
  const openPage = (urlConfig: any) => {
    openUrlByEnv(urlConfig); // params,mpaasUrl,webUrl,option,
  };
  const setPayloadState = (payload: any) => {
    dispatch({
      type: 'loanDetailStore/applyReduce',
      payload,
    });
  };
  // 设置tip弹窗显隐
  const setModalVisible = (targetStatus: boolean) => {
    setPayloadState({ modalVisible: targetStatus });
    if (!targetStatus) {
      // setModalConfig({}); // 由于弹窗有出入场动画，此处清空时，会导致弹窗内容先空白，然后再消失；因此不再清空内容
    }
  };
  // 设置tip弹窗信息
  const setModalConfig = (config: any) => {
    setPayloadState({ modalConfig: config });
  };
  // 还款规则点击
  const handleRuleClick = () => {
    track('page134_22_674');
    setPayloadState({ ruleDialogVisible: true });
  };

  // 联系客服
  const handleCustomerService = () => {
    console.log('debug-1联系客服');
    ShuheAPI.openUrl(
      'huanbei://onlineConsult?enterPageId=Repay_Loan_Specifics&enterId=1',
    );
  };
  // 查看协商还款计划
  const handleConsultView = () => {
    console.log('debug-2查看协商还款计划');
    openPage({
      params: {
        orderNo,
      },
      mpaasUrl: 'huanbei://mPaaS/repaymentNegotiateDetail',
      webUrl: 'repayment-negotiateDetail',
    });
  };
  // 将带千分位分隔符的金额字符串转换为分为单位的整数
  const convertAmountToCents = (amountStr: string): number | string => {
    try {
      if (!amountStr) return '';
      // 移除千分位分隔符,保留小数点,转换为数字后乘以100得到分
      const numericValue = parseFloat(amountStr.replace(/,/g, ''));
      // 检查转换后是否为有效数字
      if (isNaN(numericValue)) return '';
      return Math.round(numericValue * 100);
    } catch (error) {
      console.error('convertAmountToCents error:', error);
      return '';
    }
  };

  // 前往合作机构详情页
  const handleSoldDetail = () => {
    const { soldDesc, ...rest } = dataSource?.soldOrderInfo || {};
    const totalPendingRepayAmt =
      dataSource?.mainCardPendingRepayInfoItem?.totalPendingRepayAmt;
    openPage({
      params: {
        stageOrderNo: orderNo,
        soldOrderInfo: JSON.stringify(rest || {}),
        totalPendingAmount: convertAmountToCents(totalPendingRepayAmt), // 待还总金额(单位:分)
        mockScenario: isDev ? allParams?.mockScenario : undefined,
      },
      webUrl: 'repayment-soldOrderDetail',
    });
  };
  // 添加还款提醒到日历
  const handleAddDateNoticeClick = () => {
    if (addCalendarClicked.current) {
      return;
    }
    addCalendarClicked.current = true;
    const onSuccess = () => {
      setPayloadState({ needAddRepayNotice: false });
      Toast.info('添加成功');
      dispatch({
        type: 'loanDetailStore/markUserSettingCalendarSuccess',
        payload: {
          params: {
            uid: uid || p_u,
            settingType: 'REPAY_REMIND',
            orderNo,
          },
        },
      });
    };
    const onFaild = () => {
      addCalendarClicked.current = false;
    };
    addNoticeToCalendar(
      {
        action: 'add',
        calendarData,
      },
      onSuccess,
      onFaild,
    );
  };

  /**
   * 处理还款请求
   * 1、还款试算成功后 依据返回结果展示拦截弹窗
   * 2、提前结清拦截后需要二次确认跳转到还款确认页
   */
  // 存储试算结果并跳转到确认页
  const handleRepayDataStore = (
    url: string,
    storageString: string,
    submitParamsString: string,
  ) => {
    const setMemoryCallback = (resData: any) => {
      const { key } = resData || {};
      const flowId = getFlowId();
      const params: Record<string, any> = {
        confirmKey: key,
        [TRACK_FIELD.FLOW_ID]: flowId,
        [TRACK_FIELD.ORDER_ID]: orderNo,
      };

      if (isDev) {
        const { queryObj } = parseUrl(window.location.href);
        params.mockScenario = queryObj.mockScenario;
      }
      const { url: joinUrl } = parseUrl(url, params);
      ShuheAPI.openUrl(joinUrl);
    };
    dispatch({
      type: 'loanDetailStore/setMemory',
      payload: {
        params: {
          key: storageString,
          submitParams: submitParamsString,
        },
        callback: setMemoryCallback,
      },
    });
  };
  // 判断是否能多期合并还款
  const checkOverdueOrder = (stageList: any, repayPlanInfoItem: any) => {
    if (stageList?.length <= 0) {
      // 如果没有目标期数，直接终止
      return;
    }
    dispatch({
      type: 'loanDetailStore/getOverdueOrderInfo',
      payload: {
        params: {
          orderNo,
          stagePlanNos: stageList,
        },
        callback: (data: IOverdueBillInfoResponse) => {
          if (data?.amcPopupInfo) {
            handleAmcModalShow(data?.amcPopupInfo);
            return;
          }
          // allowMergeRepay 是否允许合并弹窗，不允许则直接拿第一期发起还款，否则打开弹窗选择期数
          const { allowMergeRepay } = data || {};
          if (allowMergeRepay) {
            // 打开弹窗
            setPayloadState({
              overdueRepayModalVisible: true,
              overdueRepayModalConfig: data,
            });
            trackExtra('page81_5_815', {
              stage_no: data?.repayPlanDetails?.map((item) => {
                return item?.pendingNo;
              }),
            });
          } else {
            // 不允许合并，直接取第一期发起还款 （由于服务端返回的分期号顺序问题，这里需要依据分期号列表取还款计划中最前面的一期）
            handleRepay(false, [
              getRepayTargetStage(stageList, repayPlanInfoItem),
            ]);
          }
        },
      },
    });
  };
  /**
   * 还款试算
   * 正常发起提前结清还款，无limitStage，enabledStageList两个参数，会自动取分期计划中的未结清分期，进行还款
   * limitStage 为true时，表示来自引导栏的还款，此时需要判断能否合并还款
   * enabledStageList 为验证过的可合并还款分期，配合 limitStage = false，直接对目标分期（一期或多期）发起还款
   */
  const handleRepay = async (
    limitStage: boolean,
    enabledStageList: string[] | null,
    options?: IHandleRepayOptions,
  ) => {
    const { amcSubmitData, enableEarlySettlementSurvey = false } =
      options || {};
    console.log('debug-3处理还款请求', limitStage, enabledStageList);

    if (limitStage) {
      // 来自引导栏的还款时不能传repayFlowID。需要清除
      removeFlowId();
    }

    const { repayPlanInfoItem = [], middleRepayButtonInfoItem = {} } =
      dataSource || {};
    const { pendingRepayPlanNoList = [] } = middleRepayButtonInfoItem;

    // 先判断 limitStage 是否为true，为true时判断包含的期数，一期则继续还款提交，否则进入判断是否能打包还款的环节
    if (limitStage && pendingRepayPlanNoList?.length > 1) {
      checkOverdueOrder(pendingRepayPlanNoList, repayPlanInfoItem);
      return;
    }

    const selectedList = repayPlanInfoItem
      ?.filter((itm: any) => {
        // 来源于引导栏或合并分期选择弹窗时 : 限定 可合并还款分期列表，从计划中找到对应分期，组织参数
        if (enabledStageList) {
          return enabledStageList?.includes(itm?.stagePlanNo);
        }
        // 来源于引导栏 : 限定 limitStage 期数且仅还一期时，从计划中找到对应分期，组织参数
        if (limitStage) {
          return pendingRepayPlanNoList?.includes(itm?.stagePlanNo);
        }
        // 来源于底部按钮: 提前还款 , 除去已结清状态的分期需要添加到选中列表
        return ![REPAY_PLAN_STATUS_MAP.CLEAR].includes(itm.planRepayStatus);
      })
      ?.map((enableRepayStage: any) => {
        return {
          stageNo: enableRepayStage.stageNo,
          orderNo: dataSource?.orderNo || orderNo,
          pendingNo: enableRepayStage.stagePlanNo,
        };
      });

    const repaymentList = amcSubmitData
      ? amcSubmitData.repaymentList
      : selectedList;
    // 参数包含：是否为客服入口的标识
    const { channel = '' } = allParams || {};
    const isDisplayReserve =
      channel === 'atocusserdg' || channel === 'atocusserdgwx';
    const flowId = getFlowId() as string;
    const params: IRepayCheckSubmitParams = {
      displayReserve: isDisplayReserve,
      repayEntrance: channel,
      repaymentList,
      repaymentType: 'REPAY_DETAIL',
      [TRACK_FIELD.FLOW_ID]: flowId,
    };
    console.log('debug-repayxx', params);

    const continueRepayFlow = (resultData: IRepayCheckSubmitResponse) => {
      // 还款确认页路由 ( 后续补充离线包路由 )
      let confirmUrl = `${getRepaymentConfirmBaseUrl()}?surveyPageId=repayment_confirm`;
      const { showDialog, popInfo, confirmInfoV2, amcPopupInfo } =
        resultData || {};

      // 第一优先级: AMC 其他服务费拦截弹窗
      // 如果有未还的 AMC 费用,优先显示 AMC 拦截弹窗,引导用户支付
      if (amcPopupInfo) {
        handleAmcModalShow(amcPopupInfo);
        return;
      }

      // 第二优先级: showDialog===true 审核中拦截
      if (resultData && showDialog && popInfo) {
        setPayloadState({
          repayDialogConfig: popInfo,
          repayDialogContinueData: resultData,
          repayDialogVisible: true,
        });
      } else {
        if (channel && channel.length > 0) {
          // 还款确认url添加参数channel
          confirmUrl = `${confirmUrl}&channel=${channel}`;
        }
        const storageData = { ...resultData, ...params };
        const storageString = JSON.stringify(storageData);
        const submitParamsString = JSON.stringify(params);
        if (confirmInfoV2) {
          // 生成拦截弹窗确认后执行的事件
          popupEventFunc.current = {
            ...popupEventFunc.current,
            confirm: () => {
              handleRepayDataStore(
                confirmUrl,
                storageString,
                submitParamsString,
              );
            },
          };
          if (confirmInfoV2.repayCheckCouponPopUp) {
            setPayloadState({
              earlySettleDailogV1Config: confirmInfoV2,
              earlySettleDailogV1Visible: true,
            });
          } else {
            setPayloadState({
              earlySettleDailogV2Config: confirmInfoV2,
              earlySettleDailogV2Visible: true,
            });
          }
        } else {
          // 直接存储数据
          handleRepayDataStore(confirmUrl, storageString, submitParamsString);
        }
      }
    };

    if (enableEarlySettlementSurvey) {
      await openEarlySettlementSurvey({
        flowId,
        repayParams: params,
        onContinueRepay: continueRepayFlow,
      });
      return;
    }

    dispatch({
      type: 'loanDetailStore/repayCheckSubmit',
      payload: {
        params,
        callback: continueRepayFlow,
      },
    });
  };

  // 审核中拦截弹窗
  const submitToAuditWithOrderNoList = () => {
    const params = {
      uid: uid || p_u,
      earlySettleOrderNoList: repayDialogContinueData.earlySettleOrderNoList,
      [TRACK_FIELD.FLOW_ID]: getFlowId(),
    };
    dispatch({
      type: 'loanDetailStore/submitToAuditWithOrderNoList',
      payload: {
        params,
        callback: (resData: any) => {
          const { data: resultData, code, msg } = resData || {};
          if (code === 0 && resultData) {
            console.log('resultData: ', resultData);
            if (resultData?.showDialog && resultData?.popInfo) {
              setPayloadState({
                repayDialogConfig: resultData?.popInfo,
                repayDialogVisible: true,
              });
            }
          } else if (msg) {
            setModalConfig({
              content: msg,
              buttons: [
                {
                  name: '我知道了',
                  onClick: () => {
                    setModalVisible(false);
                  },
                },
              ],
            });
            setModalVisible(true);
          }
        },
      },
    });
  };
  const handleRepayDialogClickLeftBtn = () => {
    setPayloadState({ repayDialogVisible: false });
    if (repayDialogConfig.negativeInfo?.action === 'SUBMIT_AUDIT') {
      submitToAuditWithOrderNoList();
    }
  };
  const handleRepayDialogClickRightBtn = () => {
    setPayloadState({ repayDialogVisible: false });
    if (repayDialogConfig.positiveInfo?.action === 'SUBMIT_AUDIT') {
      submitToAuditWithOrderNoList();
    }
  };

  // 提前结清挽留弹窗
  const handleEarlySettleDailogV1Close = () => {
    setPayloadState({ earlySettleDailogV1Visible: false });
  };
  const hanldeEarlySettleDailogV1Confirm = () => {
    handleEarlySettleDailogV1Close();
    popupEventFunc.current?.confirm?.();
  };
  // 提前结清挽留弹窗 (使用优惠券)
  const handleEarlySettleDailogV2Close = () => {
    setPayloadState({ earlySettleDailogV2Visible: false });
  };
  const hanldeEarlySettleDailogV2Confirm = () => {
    handleEarlySettleDailogV2Close();
    popupEventFunc.current?.confirm?.();
  };

  // 合并分期弹窗操作
  const handleOverdueRepayModalClose = () => {
    // 关闭弹窗，清空数据
    setPayloadState({
      overdueRepayModalVisible: false,
      overdueRepayModalConfig: {},
    });
  };
  const handleOverdueRepayModalConfirm = (listData: any) => {
    const selectList = listData?.map((item: any) => {
      return item?.pendingNo;
    });
    trackExtra('page81_6_816', {
      stage_no: selectList,
    });
    console.log('debug-list ', listData, selectList);
    // 发起选中期的还款
    handleRepay(false, selectList);
    handleOverdueRepayModalClose();
  };
  const handleOverdueRepayModalTipClick = (data: any) => {
    setModalConfig({
      content: data?.message,
      buttons: [
        {
          name: '我知道了',
          onClick: () => {
            setModalVisible(false);
          },
        },
      ],
    });
    setModalVisible(true);
  };

  const comExtraProps = {
    track,
    trackExtra,
    dispatch,
    loanDetailStore,
    dataSource,
    openPage,
    setModalConfig,
    setModalVisible,
    actions: {
      [NOTICE_ACTICE_MAP.TO_REPAY]: handleRepay,
      [NOTICE_ACTICE_MAP.TO_ADD_DATE]: handleAddDateNoticeClick,
      [NOTICE_ACTICE_MAP.TO_CONSULT]: handleConsultView,
      [NOTICE_ACTICE_MAP.TO_CUSTOM]: handleCustomerService,
      [NOTICE_ACTICE_MAP.TO_SOLD_DETAIL]: handleSoldDetail,
    },
  };

  // 借款处理中 或 借款失败 仅展示卡片内信息，不展示计划、记录、按钮等内容
  const hasDetailList = useMemo(() => {
    return ![REPAY_STATUS_MAP.PROCESSING, REPAY_STATUS_MAP.FAILED].includes(
      dataSource?.orderStatus,
    );
  }, [dataSource]);

  const navConfig = useMemo(() => {
    const { isShow } = ruleDialogConfig || {};
    const isShowBtn = Object.keys(ruleDialogConfig)?.length > 0 && isShow;
    isShowBtn && track('page134_21_673');
    return {
      title: '借款详情',
      rightLabel: isShowBtn ? '还款规则' : '',
      className: styles.backgroundImageCover,
      rightClick: isShowBtn ? handleRuleClick : () => {},
    };
  }, [ruleDialogConfig]);

  const detailBoxRef = useRef();
  const detailTabRef = useRef();
  const [spaceTagHeight, setSpaceTagHeight] = useState(0);

  const handleBoxScroll = () => {
    if (spaceTagHeight === 0) {
      setSpaceTagHeight(
        detailBoxRef.current.offsetHeight -
          detailTabRef.current.offsetHeight -
          15,
      );
    }
  };

  return (
    <>
      <div className={styles.loanDetailPage}>
        {device.isInApp && (device.ios || device.mpaas) && (
          <div className={styles.spaceTag} />
        )}
        {device.isInApp && <NavBarCustom {...navConfig} />}
        <div className={styles.dataContentBox} ref={modalMountNode}>
          <div
            id={scrollBoxId}
            className={styles.dataContentInnerBox}
            onScroll={handleBoxScroll}
            ref={detailBoxRef}
          >
            <div className={styles.dataContent}>
              <TopTipsBar
                topTips={dataSource?.topTips}
                onButtonClick={handleSoldDetail}
              />
              <MainDetailCard {...comExtraProps} />
              {hasDetailList && (
                <>
                  <NoticeBarComs {...comExtraProps} />
                  <RepaymentDetailList
                    {...comExtraProps}
                    detailTabRef={detailTabRef}
                    spaceTagHeight={spaceTagHeight}
                    onChangeTab={handleBoxScroll}
                    scrollBoxId={scrollBoxId}
                    billOrderNo={orderNo}
                  />
                </>
              )}
            </div>
          </div>
          <ModalTip
            visible={modalVisible}
            {...modalConfig}
            mountNode={modalMountNode.current}
          />
          <RuleDialog
            visible={ruleDialogVisible}
            mountNode={modalMountNode.current}
            dialogData={ruleDialogConfig}
            onCloseDialog={(type) => {
              if (type === 'isBtn') {
                track('page134_36_688');
              } else {
                track('page134_37_689');
              }
              setPayloadState({ ruleDialogVisible: false });
            }}
          />
          <RepayDialog
            visible={repayDialogVisible}
            mountNode={modalMountNode.current}
            data={repayDialogConfig}
            onDoubleBtnLeftCLick={handleRepayDialogClickLeftBtn}
            onDoubleBtnRightCLick={handleRepayDialogClickRightBtn}
          />
          <EarlySettleDailogV1
            visible={earlySettleDailogV1Visible}
            DialogData={earlySettleDailogV1Config}
            mountNode={modalMountNode.current}
            onCloseDialog={handleEarlySettleDailogV1Close}
            onConfirm={hanldeEarlySettleDailogV1Confirm}
            onCancel={handleEarlySettleDailogV1Close}
          />
          <EarlySettleDailogV2
            visible={earlySettleDailogV2Visible}
            DialogData={earlySettleDailogV2Config}
            mountNode={modalMountNode.current}
            onCloseDialog={handleEarlySettleDailogV2Close}
            onConfirm={hanldeEarlySettleDailogV2Confirm}
            onCancel={handleEarlySettleDailogV2Close}
          />
          {overdueRepayModalVisible && (
            <OverdueRepayModal
              track={track}
              dialogWrapperCls={styles.overdueDialogBox}
              visible={overdueRepayModalVisible}
              dataSource={JSON.parse(JSON.stringify(overdueRepayModalConfig))}
              onClose={handleOverdueRepayModalClose}
              onConfirm={handleOverdueRepayModalConfirm}
              onIconClick={handleOverdueRepayModalTipClick}
            />
          )}
          {surveyRenderData ? (
            <EarlySettlementSurvey
              visible={surveyVisible}
              survey={surveyRenderData}
              submitting={surveySubmitting}
              onCancel={handleSurveyCancel}
              onSkip={handleSurveySkip}
              onNext={handleSurveyNext}
              onSubmit={handleSurveySubmit}
            />
          ) : null}
        </div>
      </div>
      {/* AMC 其他服务费拦截弹窗 */}
      <AmcRepayModal
        visible={amcModalVisible}
        amcPopupInfo={amcModalConfig}
        onCancel={handleAmcModalClose}
        onConfirm={() => {
          const submitData = getAmcSubmitData();
          if (submitData) {
            handleRepay(false, null, { amcSubmitData: submitData });
          }
          handleAmcModalClose();
        }}
        autoConfirm
      />
    </>
  );
};

export function LoanDetailPageApp(props: ILoanDetailProps) {
  const { dispatch } = props || {};
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    const judgeGray = () => {
      confplus
        .get('loan_detail_page_repay_tab_v2')
        .then((res) => {
          console.log('loan_detail_page_repay_tab_v2 config: ', res);
          const { data } = res;
          const { enableRepayTabPagination = false } = data || {};

          // 控制还款tab是否要走分页的逻辑
          dispatch({
            type: 'loanDetailStore/applyReduce',
            payload: {
              enableRepayTabPagination,
            },
          });
        })
        .finally(() => {
          setIsLoading(false);
        });
    };
    judgeGray();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  if (isLoading) {
    return null;
  }

  return <LoanDetailPage {...props} />;
}

export default connect((state: any) => {
  return {
    loanDetailStore: state.loanDetailStore,
    loading: state.loading,
  };
})(LoanDetailPageApp);
