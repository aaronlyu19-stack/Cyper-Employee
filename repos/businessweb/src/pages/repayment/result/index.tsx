// eslint-disable-next-line import/extensions
import './style.less';

import { Loading, Toast } from '@shuhecomp/polyfill-js';
import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import { eventInterceptor } from '@shuhejs/utils';
import { useEffect, useState } from 'react';

import { InsuranceAddOn } from '@/components/InsuranceAddOn';
import { elementTypes as insuranceAddOnElementTypes } from '@/components/InsuranceAddOn/components/InsuranceAddOnModal/track';
import MembershipSlot, {
  bannerStructure,
  modalStructure,
} from '@/components/Member';
import {
  pageTypes,
  sceneType,
  sceneTypes,
} from '@/components/Member/constants';
import QuickLendPopup from '@/components/QuickLendPopup';
import adaptAPI from '@/lib/adaptAPI';
import ComponentTrack, {
  componentTrackSwitchInit,
} from '@/lib/component-track/componentTrack';
import confplus from '@/services/confplus';
import { useTrack } from '@/utils';
import { composeParams } from '@/utils/composeParams';
import { initBackFunc } from '@/utils/repaymentUtils';

import { REPAY_RESULT_POINT } from '../buriedPoint';
import { Banner, Guide, Handling, RepayResult } from '../components';
import {
  getRepayBtnsPoint,
  LOCAL_STORAGE_KEYS,
  REPAY_RESULT,
} from '../contant';
import { getBannerInfo, getMemory, getRepayState } from '../services';
import { bizTrack, onDevelopTrack } from '../util';
import { HeadInfoBox, TipBar } from './components';
import { CooperationRepayResultPage } from './cooperationRepayResultPage';
import {
  INSURANCE_ADD_ON_MODAL,
  trackTypes as insuranceAddOnTrackTypes,
} from './insuranceAddOnTrack';
import {
  MEMBER_BANNER,
  MEMBER_POPUP,
  RESULT_MEMBER_TRACK,
  trackTypes,
} from './memberTrack'; // 复用账单页会员营销资源位埋点事件配置
import { REPAYMENT_REPAY_RESULT_PAGE_TRACK_POINT } from './trackPoint';

eventInterceptor.init();
componentTrackSwitchInit();
const { onComponentTrack } = ComponentTrack;

const prefixCls = 'repayment-result';

let control = false;

function App() {
  const track = useTrack(REPAYMENT_REPAY_RESULT_PAGE_TRACK_POINT.PAGE_NAME);

  const allParams = composeParams();
  const { surveyPageId = '' || 'repayment_result', resultKey = '' } = allParams;

  const [dataSource, setDataSource] = useState({});
  const [repayLogId, setRepayLogId] = useState('');
  const [successInfo, setSuccessInfo] = useState({});
  const [handling, setHandling] = useState(true);
  const [handleInfo, setHandleInfo] = useState({});
  const [btnsBox, setBtnsBox] = useState([]);
  const [bannerData, setBannerData] = useState({});
  const [current, setCurrent] = useState(null);
  const [loop, setLoop] = useState(true);
  const [resetResultInfo, setResetResultInfo] = useState({
    status: 'REPAY_PAYING',
    describe: '',
    failCause: '',
  });
  const [resultObj, setResultObj] = useState(
    REPAY_RESULT[resetResultInfo.status],
  );
  const [tipBarConfig, setTipBarConfig] = useState({});

  const [surveyBizParams, setSurveyBizParams] = useState(null);

  // 是否展示保险搭售弹窗
  const [showInsuranceTying, setShowInsuranceTying] = useState(false);

  // 自定义资源位 Guide 信息
  const [customerGuideInfo, setCustomerGuideInfo] = useState(null);

  const onBack = () => {
    onComponentTrack('click_navigation_back');
    adaptAPI.callbackToInvokeModule();
  };

  if (device.wechat || device.taroIframe) {
    document.title = '还款结果';
  }

  useEffect(() => {
    if (device.isInApp) {
      adaptAPI.updateNavigationBar({
        backHandler: onBack,
        navTitle: '还款结果',
        rightBarItem: {
          label: '在线客服',
          callback: () => {
            onComponentTrack('click_navigation_go', { buttonText: '在线客服' });
            bizTrack(REPAY_RESULT_POINT.POINT_10);
            ShuheAPI.openUrl(
              'huanbei://onlineConsult?enterPageId=repayment_result&enterId=1',
            );
          },
        },
      });

      initBackFunc(onBack);
    }
  }, []);

  const exceptionHandle = (reason, result, displayReserve) => {
    const { repayToken = '' } = JSON.parse(result);
    let url = `${window?.location?.origin}${
      window?.head?.CONTEXT_PATH
    }repayment-confirm?pageId=repayment_confirm&surveyPageId=repayment_confirm&repayToken=${repayToken}&failMessage=${encodeURIComponent(
      reason,
    )}&displayReserve=${displayReserve}`;
    setLoop(false);

    if (device.mpaas) {
      url = `huanbei://mPaaS/repaymentConfirm?surveyPageId=repayment_confirm&repayToken=${repayToken}&failMessage=${encodeURIComponent(
        reason,
      )}&displayReserve=${displayReserve}`;
    }

    // 跳转到提交页面并展示弹窗
    if (device.isInApp) {
      ShuheAPI.openUrl(url, null, {
        dismissSelf: true,
        replace: true,
      });
    } else if (device.weWebview || device.taroIframe) {
      // 小程序环境返回上一页，上一页根据当前地址刷新
      localStorage.setItem(
        'repayment_cross_page_data_transfer',
        JSON.stringify({
          type: 'confirm_page',
          data: url,
          timeout: Date.now() + 5000,
        }),
      );
      ShuheAPI.popWindow();
    } else {
      ShuheAPI.openUrl(url, null, { replace: true });
    }
  };

  const getBanner = (id, status) => {
    getBannerInfo(id).then(({ data }) => {
      const { bannerAdvArray = [] } = data;
      setBannerData(
        bannerAdvArray.length > 0 ? { status, ...bannerAdvArray[0] } : {},
      );
    });
  };

  const changeHandling = (isHanding = false) => {
    // isHanding为false时，则倒计时面板消失，为了衔接还款结果状态的icon的动画效果，需要延迟1秒钟消失面板
    const time = isHanding ? 0 : 1000;
    const timerId = setTimeout(() => {
      setHandling(isHanding);
      clearTimeout(timerId);
    }, time);
  };

  const reset = (resultStatus, btns = []) => {
    setBtnsBox(btns);
    setResultObj(REPAY_RESULT[resultStatus] || {});
    changeHandling(false);
    setLoop(false);
  };

  // 配置tipBar组件内容
  const handleTipBarConfig = (configContent = {}, status) => {
    const { tip = '', description = '', buttons = [] } = configContent;
    const [mainBtn] = buttons;

    const config = {
      tipTitle: tip,
      tipContent: description,
      btnItem: {
        text: mainBtn?.text,
        light: mainBtn?.light,
        onClick: () => {
          getRepayBtnsPoint({ status, text: mainBtn.text });
          onComponentTrack('click_repay_result_btn', { btnText: mainBtn.text });
          ShuheAPI.openUrl(mainBtn?.url, null, { dismissSelf: true });
        },
      },
    };

    setTipBarConfig(config);
  };

  /**
   * 查询还款结果
   * @param {object} result
   */
  const getRepayResult = (result) => {
    if (!current) return false;
    getRepayState(repayLogId)
      .then(({ data: res }) => {
        const {
          displayReserve = false,
          status: resultStatus,
          accountType, // 轻重类型
          lendType, // 借款类型
          bizType, // 业务类型
          startConvenientSwitch,
          buttonInfo: btns = [],
          repayResult: confirmResult = '',
          failCause = '',
          describe: successDescribe = '',
          repayResultSuccessBannerInfo = {},
          repayResultSuccessInfo = {},
          tipBarComponent: tipBarInfo,
        } = res;

        if (startConvenientSwitch) {
          setSurveyBizParams({
            accountType, // 轻重类型
            lendType, // 借款类型
            bizType, // 业务类型
            scene: 'REPAY_RESULT_PAGE',
          });
        } else {
          setSurveyBizParams(null);
        }

        if (tipBarInfo) handleTipBarConfig(tipBarInfo, resultStatus);

        if (resultStatus === 'REPAY_SUCCESS') {
          control = true;
          getBanner(surveyPageId, resultStatus);
          setResetResultInfo({
            status: resultStatus,
            describe: successDescribe,
          });
          setSuccessInfo({
            repayResultSuccessBannerInfo,
            repayResultSuccessInfo,
            isSuccess: true,
          });
          reset(resultStatus, btns);
        } else if (resultStatus === 'REPAY_FAILED') {
          control = true;
          setResetResultInfo({ status: resultStatus });
          exceptionHandle(failCause, confirmResult, displayReserve);
          setLoop(false);
        } else if (
          resultStatus === 'REPAY_PAYING' &&
          current <= 1 &&
          handling
        ) {
          // 还款中状态都取提交页面的缓存数据：result.describe
          reset(resultStatus, result.buttonInfo);
          getBanner(surveyPageId, resultStatus);
          setResetResultInfo({
            status: result.status,
            describe: result.describe,
          });
          if (result.tipBarComponent)
            handleTipBarConfig(result.tipBarComponent, result.status);
        } else {
          return false;
        }
      })
      .catch(({ message }) => {
        Toast.info(message || '系统异常，请稍后再试');
        changeHandling(false);
      });
  };

  useEffect(() => {
    if (!control && loop && resetResultInfo.status !== 'REPAY_FAILED') {
      bizTrack('还款结果页_还款失败跳转确认页面');
      getRepayResult(dataSource);
    }
  }, [dataSource, current, loop]);

  useEffect(() => {
    // 获取自定义资源位信息，一般配置关注公众号的链接
    confplus.get('repyament_result_customer_guide_config').then((res: any) => {
      setCustomerGuideInfo(res?.data);
    });
  }, []);

  useEffect(() => {
    const sendResTrack = (list = []) => {
      const extraTrackData = {
        order_no: '',
        stage_no: [],
      };

      list.forEach((itm) => {
        extraTrackData.order_no = itm.orderNo;
        extraTrackData.stage_no.push(itm.pendingNo);
      });

      const originTrackExtraData =
        REPAYMENT_REPAY_RESULT_PAGE_TRACK_POINT.PAGE_EXPOSURE.extraData(
          extraTrackData,
        );

      track({
        eventKey: REPAYMENT_REPAY_RESULT_PAGE_TRACK_POINT.PAGE_EXPOSURE.key,
        eventType: REPAYMENT_REPAY_RESULT_PAGE_TRACK_POINT.PAGE_EXPOSURE.type,
        behaviorName:
          REPAYMENT_REPAY_RESULT_PAGE_TRACK_POINT.PAGE_EXPOSURE.value(),
        eventParams: device.mpaas ? originTrackExtraData : undefined,
        ...originTrackExtraData,
      });
    };

    const getMemorySuccess = ({ data: result }) => {
      const { key = '{}' } = result || {};
      const data =
        JSON.parse(key) ||
        JSON.parse(window.localStorage.getItem(LOCAL_STORAGE_KEYS.result)) ||
        {};

      setDataSource(data);
      setRepayLogId(data?.repayLogId);
      setHandleInfo(data?.repayResultWaitingTimeInfo);
      setCurrent(data?.repayResultWaitingTimeInfo?.waitingTime);
      // 设置会员资源位状态--showVipTying
      setShowVipBanner(data?.showVipTying);
      bizTrack(REPAY_RESULT_POINT[data?.status]);
      setShowInsuranceTying(Boolean(data?.showInsuranceTying));
      if (
        data?.repayResultBannerInfo &&
        Object.keys(data.repayResultBannerInfo).length
      ) {
        bizTrack(REPAY_RESULT_POINT.POINT_2);
      }

      window.localStorage.removeItem(LOCAL_STORAGE_KEYS.result);

      const orderInfoList = data?.repaymentList || [];
      sendResTrack(orderInfoList);
    };

    const getMemoryFail = (err) => console.log('getMemoryFail', err);

    const getMemoryFinally = () => Loading.hide();

    getMemory(resultKey)
      .then(getMemorySuccess, getMemoryFail)
      .finally(getMemoryFinally);
  }, []);

  const onBtnClick = (url, text) => {
    const { status } = resetResultInfo;
    getRepayBtnsPoint({ status, text });
    onComponentTrack('click_repay_result_btn', { btnText: text });
    ShuheAPI.openUrl(url);
  };

  const computedCurrent = (time) => {
    setCurrent(time);
  };

  useEffect(() => {
    if (device.mpaas) {
      onDevelopTrack(
        `新还款结果页(mpaas)-useEffect执行-用户系统：${
          device.ios ? 'ios' : 'android'
        }-device: ${JSON.stringify(device)}`,
      );
    } else {
      onDevelopTrack(
        `新还款结果页(非mpaas)-useEffect执行-用户系统：${
          device.ios ? 'ios' : 'android'
        }-device: ${JSON.stringify(device)}`,
      );
    }
    localStorage.setItem('INTO_REPAYMENT_RESULT', true);
  }, []);

  const [showVipBanner, setShowVipBanner] = useState(false);
  // 结果页会员营销资源位埋点方法: 其实和已声明的track一样，这里为会员相关重新创建了一个埋点方法
  const memberTrack = useTrack(
    REPAYMENT_REPAY_RESULT_PAGE_TRACK_POINT.PAGE_NAME,
  );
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
          eventKey: RESULT_MEMBER_TRACK.MEMBER_RES_EXPOSURE.key,
          eventType: RESULT_MEMBER_TRACK.MEMBER_RES_EXPOSURE.type,
          behaviorName: RESULT_MEMBER_TRACK.MEMBER_RES_EXPOSURE.value,
        });
        // 同时上报链接曝光
        memberTrack({
          eventKey: RESULT_MEMBER_TRACK.MEMBER_LINK_EXPOSURE.key,
          eventType: RESULT_MEMBER_TRACK.MEMBER_LINK_EXPOSURE.type,
          behaviorName: RESULT_MEMBER_TRACK.MEMBER_LINK_EXPOSURE.value.replace(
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
          eventKey: RESULT_MEMBER_TRACK.MEMBER_RES_CLICK.key,
          eventType: RESULT_MEMBER_TRACK.MEMBER_RES_CLICK.type,
          behaviorName: RESULT_MEMBER_TRACK.MEMBER_RES_CLICK.value,
        });
        // 同时上报链接点击
        memberTrack({
          eventKey: RESULT_MEMBER_TRACK.MEMBER_LINK_CLICK.key,
          eventType: RESULT_MEMBER_TRACK.MEMBER_LINK_CLICK.type,
          behaviorName: RESULT_MEMBER_TRACK.MEMBER_LINK_CLICK.value.replace(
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
      // 结果页该资源位需toast的曝光
      if (element === modalStructure.TOAST_TEXT && isExposure) {
        memberTrack({
          eventKey: RESULT_MEMBER_TRACK.MEMBER_TOAST_EXPOSURE.key,
          eventType: RESULT_MEMBER_TRACK.MEMBER_TOAST_EXPOSURE.type,
          behaviorName: RESULT_MEMBER_TRACK.MEMBER_TOAST_EXPOSURE.value,
          eventParams: { text: params?.text },
        });
      }
    };
    return showVipBanner ? (
      <MembershipSlot
        key={'memberBannerKey-banner'} // 若需要重渲染组件 可通过修改此处key值
        pageType={pageTypes.RESULT_PAGE}
        scene={sceneTypes.VIP_REPAY_TYING_SCENE}
        bannerTrackCallback={handleBannerTrack} // 埋点
        memberPopupTrackCallback={handleMemberPopupTrack} // 埋点
        triggerRefreshData // 触发数据刷新回调-不使用reload回调
        sceneType={sceneType.REPAYMENT_RESULT_PAGE} // 会员开通来源 还款结果页
      />
    ) : null;
  };

  // 结果页保险搭售资源位埋点方法: 其实和已声明的track一样，这里为保险搭售相关重新创建了一个埋点方法
  const insuranceAddOnTrack = useTrack(
    REPAYMENT_REPAY_RESULT_PAGE_TRACK_POINT.PAGE_NAME,
  );
  const renderInsuranceAddOn = () => {
    return showInsuranceTying ? (
      <InsuranceAddOn
        key="insuranceAddOn"
        membershipEntryParams={{
          pageType: pageTypes.RESULT_PAGE,
          scene: sceneTypes.VIP_REPAY_TYING_SCENE,
        }}
        trackFn={(params) => {
          const { element, trackType, modalData, extraData } = params || {};
          const { winButtonJumpUrl = '', winCloseButtonType = '' } =
            modalData || {};

          const extraTrackData = { url: winButtonJumpUrl };

          // 弹窗整体曝光（保持与原逻辑一致：只要是弹窗元素即上报）
          if (element === insuranceAddOnElementTypes.MODAL) {
            insuranceAddOnTrack({
              eventKey: INSURANCE_ADD_ON_MODAL.MODAL_EXPOSURE.key,
              eventType: INSURANCE_ADD_ON_MODAL.MODAL_EXPOSURE.type,
              behaviorName: INSURANCE_ADD_ON_MODAL.MODAL_EXPOSURE.value.replace(
                '${}',
                winCloseButtonType,
              ),
              ...extraTrackData,
              eventParams: device.mpaas ? extraTrackData : undefined,
            });
          } else {
            // 元素-埋点类型配置映射，便于扩展
            const linkSymbol = '_';
            const eventMap: Record<
              string,
              { key: string; value: string; type: string }
            > = {
              [`${insuranceAddOnElementTypes.MAIN_BUTTON}${linkSymbol}${insuranceAddOnTrackTypes.CLICK}`]:
                INSURANCE_ADD_ON_MODAL.MODAL_MAIN_BUTTON_CLICK,
              [`${insuranceAddOnElementTypes.MAIN_BUTTON}${linkSymbol}${insuranceAddOnTrackTypes.EXPOSURE}`]:
                INSURANCE_ADD_ON_MODAL.MODAL_MAIN_BUTTON_EXPOSURE,
              [`${insuranceAddOnElementTypes.CLOSE_BUTTON}${linkSymbol}${insuranceAddOnTrackTypes.CLICK}`]:
                INSURANCE_ADD_ON_MODAL.MODAL_CLOSE_BUTTON_CLICK,
              [`${insuranceAddOnElementTypes.CLOSE_BUTTON}${linkSymbol}${insuranceAddOnTrackTypes.EXPOSURE}`]:
                INSURANCE_ADD_ON_MODAL.MODAL_CLOSE_BUTTON_EXPOSURE,
              [`${insuranceAddOnElementTypes.SUB_BUTTON}${linkSymbol}${insuranceAddOnTrackTypes.CLICK}`]:
                INSURANCE_ADD_ON_MODAL.MODAL_SUB_BUTTON_CLICK,
              [`${insuranceAddOnElementTypes.SUB_BUTTON}${linkSymbol}${insuranceAddOnTrackTypes.EXPOSURE}`]:
                INSURANCE_ADD_ON_MODAL.MODAL_SUB_BUTTON_EXPOSURE,
            };

            const eventMapKey = `${element}${linkSymbol}${trackType}`;

            const eventConfig = eventMap[eventMapKey];
            if (eventConfig) {
              insuranceAddOnTrack({
                eventKey: eventConfig.key,
                eventType: eventConfig.type,
                behaviorName: eventConfig.value,
                eventParams: { auto: extraData?.auto },
              });
            }
          }
        }}
      />
    ) : null;
  };

  return (
    <div className={`${prefixCls}`}>
      {handling && (
        <Handling
          handleInfo={handleInfo}
          isHandling={changeHandling}
          track={REPAY_RESULT_POINT.POINT_5}
          computedCurrent={computedCurrent}
          loop={loop}
          payResult={resultObj}
        />
      )}
      {!handling && surveyBizParams && (
        <QuickLendPopup surveyBizParams={surveyBizParams} />
      )}
      {!handling && <div className={`${prefixCls}_mask`} />}
      {!handling && (
        <div>
          <HeadInfoBox {...resultObj} desc={resetResultInfo.describe} />
          {Object.keys(tipBarConfig).length > 0 && <TipBar {...tipBarConfig} />}
          <RepayResult
            dataSource={dataSource}
            hasHervyLine
            successInfo={successInfo}
          />
          {JSON.stringify(bannerData) !== '{}' && <Banner {...bannerData} />}
          {renderMembershipSlot()}
          {renderInsuranceAddOn()}
          <Guide
            guideInfo={dataSource?.repayResultResourceInfo}
            customerGuideInfo={customerGuideInfo}
          />
          {btnsBox.length > 0 && (
            <div className={`${prefixCls}-btns`}>
              {btnsBox.map((itm, index) =>
                itm ? (
                  <button
                    key={itm.url}
                    type="button"
                    className={`${
                      btnsBox.length === 2 && index === 0 ? 'gap' : ''
                    } ${prefixCls}-btns_${itm.light ? 'on' : 'off'}`}
                    onClick={() => onBtnClick(itm.url, itm.text)}
                  >
                    {itm.text}
                  </button>
                ) : null,
              )}
            </div>
          )}
          <div className={`${prefixCls}-bottom-safaArea`} />
        </div>
      )}
    </div>
  );
}

function ResultPage() {
  const allParams = composeParams();
  const { fromCooperationRepay } = allParams;

  if (fromCooperationRepay === '1') {
    return <CooperationRepayResultPage />;
  }

  return <App />;
}

export default ResultPage;
