import { Loading } from '@shuhecomp/polyfill-js';
import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import { useEffect, useMemo, useState } from 'react';

import adaptAPI from '@/lib/adaptAPI';
import { composeParams } from '@/utils/composeParams';
import { useTrack } from '@/utils/index';
import { openUrlByEnv } from '@/utils/openurlBaseEnv';

import { Dialog, PlatformInfoTag } from '../components';
import { arrowRightDeepGaryIcon } from '../images';
import { queryLoanDetail, queryRepayDetail } from '../services';
import {
  formatEventData,
  getTrackData,
  getTrackPageName,
} from '../utils/autoTrackPoint/trackData_1';
import { TransLogError } from './components';
import styles from './index.less';

interface IResp {
  data?: Object;
  code?: number;
  message?: string;
  developerMessage?: string;
}
interface RepaymentData {
  payType?: string;
  refundAmount?: string;
  refundDate?: string;
  refundType?: any;
  refundVOList?: RepaymentItemData[];
  deductDetails?: any;
}

interface RepaymentItemData {
  amount?: string;
  cusOrderNo?: string;
  lendDate?: string;
  logDesc?: string;
  orderNo: string;
  stage?: string;
  totalStage?: string;
  status?: any;
  detailUrl?: string;
  businessType?: string;
  zaimiNewFlag?: boolean;
  apiChannelName?: string;
  apiIcon?: string;
  apiDesc?: string;
  isAmc?: boolean;
}

// const composeParams = () => {
//   const allParams = {
//     ...ShuheAPI.allParams()?.sh_bizParams,
//     ...ShuheAPI.allParams(),
//   };
//   return allParams;
// };

const trackData = getTrackData('tradeRecordRepayDetail');
// console.log('debug-trackData', trackData);

const trackPageName = '还款详情V2';

const TAB_KEY = {
  REPAY: 'REPAY', // 还款明细
  PAY: 'PAY', // 支付明细
};

const RepayDetailPage = () => {
  const _track = useTrack(getTrackPageName('tradeRecordRepayDetail'));
  const track = (trackId: string, ...args: any[]) => {
    _track(formatEventData(trackData[trackId], ...args));
  };
  const [repaymentData, setRepaymentData] = useState<RepaymentData>({});

  const [requestError, setRequestError] = useState(false);

  const [dialogVisible, setDialogVisible] = useState(false);
  const [dialogData, setDialogData] = useState<any>({});

  const [selectTabKey, setSelectTabKey] = useState(TAB_KEY.REPAY);

  const isTabTitle = useMemo(() => {
    const { deductDetails } = repaymentData || {};
    if (deductDetails) {
      return true;
    }
    return false;
  }, [repaymentData]);

  const transferData = (data) => {
    const {
      mainCardInfo,
      rebateInfo,
      repayDetailsList = [],
      deductDetails = {},
    } = data;

    const { payType, repayAmt, repayAmtStr, repayDate, repayType } =
      mainCardInfo || {};

    const repayDetailsListData = repayDetailsList?.map((itm: any) => {
      const {
        apiChannelName,
        apiIcon,
        apiDesc,
        businessType,
        lendBillTitle,
        lendDate,
        orderNo,
        repayAmtStr: repayAmtStr2,
        repayStatus,
        repayStatusDesc,
        stageStr,
      } = itm || {};
      return {
        ...itm,
        apiChannelName,
        apiIcon,
        apiDesc,
        businessType,
        orderNo,
        lendDate,
        logDesc: lendBillTitle,
        status: {
          value: repayStatusDesc,
          code: repayStatus,
        },
        amount: repayAmtStr2,
        stageStr,
      };
    });

    return {
      repayAmt,
      payType,
      refundAmount: repayAmtStr,
      refundDate: repayDate,
      refundType: repayType,
      rebateInfo,
      refundVOList: repayDetailsListData,
      deductDetails: Object.keys(deductDetails)?.length ? deductDetails : null,
    };
  };

  const requestRepaymentData = () => {
    if (requestError) {
      setRequestError(false);
    }

    const getRepayDetailDataSuccess = (resp: IResp) => {
      const { data: pageData, code } = resp;
      if (code === 0) {
        setRepaymentData(transferData(pageData));
      } else {
        setRequestError(true);
      }
    };

    const getRepayDetailDataFail = () => {
      setRequestError(true);
    };

    const _params = composeParams();
    const { repayApplyId } = _params;
    queryRepayDetail(repayApplyId).then(
      getRepayDetailDataSuccess,
      getRepayDetailDataFail,
    );
  };

  const pageDidVisibleReloadPage = () => {
    if (device.isInApp) {
      // 延迟注入事件，解决ios和安卓pageDidBecomeVisible两端不一致问题
      setTimeout(() => {
        adaptAPI.pageDidBecomeVisible(adaptAPI.reloadCurrentModule);
      }, 2000);
    } else {
      ShuheAPI.pageDidBecomeVisible(() => window?.location?.reload(), {
        once: false,
      });
    }
  };

  useEffect(() => {
    // TODO: 登录后重新刷新页面 小程序内，app内
    pageDidVisibleReloadPage();

    document.title = '还款详情';

    requestRepaymentData();
  }, []);

  const handleItemClick = (itemData: RepaymentItemData) => {
    if (itemData.detailUrl) {
      ShuheAPI.openUrl(itemData.detailUrl);
      return;
    }
    const { businessType, billCycle } = itemData || {};
    // 还享花跳转月账单
    if (businessType === 'ENJOY_PAY') {
      openUrlByEnv({
        params: {
          billMonthStr: billCycle || '',
          titleBarHidden: 1,
        },
        webUrl: 'dcp-month-bill',
      });
      return;
    }

    const { orderNo, isAmc } = itemData; // isAmc 为true时表示跳'其他服务费详情'
    if (isAmc) {
      // amc 直接跳转 其他服务费详情
      const jumpUrl = `${window.origin}/businessweb/tradeRecord-amcDetail?titleBarHidden=1`;
      ShuheAPI.openUrl(jumpUrl, { orderNo });
      return;
    }
    // REQ-24630 大地保险还款入口关闭，此处弹窗提示，这样会导致多发一次查询详情的接口，建议等后续大地保险下线后，去除此处逻辑
    Loading.show();
    queryLoanDetail(orderNo, {
      repayType: 'NORMAL', // 表示查询借款详情信息 （理论上可以不加，这里只是查询能不能跳转借款详情，正常来说有“综合详情”就可以有“非amc详情")
    })
      .then((resp: IResp) => {
        Loading.hide();
        // TODO: 大地保险还款入口弹窗逻辑保留
        const { code } = resp || {};
        if (code === 0) {
          // 默认跳转到借款详情
          const jumpUrl = `${window.origin}/businessweb/tradeRecord-loanDetail?titleBarHidden=1&enableRepaymentType=1`; // enableRepaymentType 标识当前为新版本,进入详情页携带该参数时，查询详情需携带repaymentType参数
          ShuheAPI.openUrl(jumpUrl, { orderNo });
        } else if (code === 300002) {
          const { developerMessage } = resp;
          // 弹窗
          setDialogData(JSON.parse(developerMessage || '{}'));
          setDialogVisible(true);
        }
      })
      .catch((err: any) => {
        Loading.hide();
        if (err?.code === 300002) {
          const { developerMessage } = err;
          // 弹窗
          setDialogData(JSON.parse(developerMessage || '{}'));
          setDialogVisible(true);
        }
      });
  };

  const RepaymentItemView = (itemData: RepaymentItemData) => {
    const { stageStr = '' } = itemData || {};

    const [stage, totalStage] = stageStr.split('/');

    return (
      <div>
        <div className={styles.itemRootPadding}>
          <div className={styles.itemPlatform}>
            {/* 左上渠道icon */}
            {itemData.apiChannelName && (
              <PlatformInfoTag
                trackPageName={trackPageName}
                platformName={itemData.apiChannelName}
                platformIconSrc={itemData.apiIcon}
                platformDes={itemData.apiDesc}
                platformNameEventKey="6170fcf2-3e6a-4237-b11b-9e0487f08b80"
                platformExplainEventKey="220e3f90-aedd-42b8-9e06-f81853f8ceff"
                platformIconEventKey="5e0cb12d-61c1-469a-9afe-8f4eb7828e2d"
              />
            )}
          </div>
          <div
            className={styles.itemRoot}
            onClick={() => {
              handleItemClick(itemData);
            }}
          >
            <div className={styles.itemLeft}>
              <div className={styles.itemLeftTop}>
                <div className={styles.itemTextTop}>{itemData.logDesc}</div>
                {stage && totalStage ? (
                  <>
                    <div className={styles.itemTextStage}>{stage}</div>
                    <div className={styles.itemTextTotalStage}>
                      /{totalStage}
                    </div>
                  </>
                ) : (
                  <></>
                )}
              </div>

              <div className={styles.itemTextBottom}>{itemData.lendDate}</div>
            </div>

            <div className={styles.itemRightLayout}>
              <div className={styles.itemRight}>
                <div className={styles.itemTextTop}>{itemData.amount}</div>
                <div className={styles.itemTextBottom}>
                  {itemData?.status?.value}
                </div>
              </div>

              <img className={styles.itemImg} src={arrowRightDeepGaryIcon} />
            </div>
          </div>
        </div>

        <div className={styles.itemDivider} />
      </div>
    );
  };

  const getHeader = (title: string) => {
    if (title.length > 0) {
      return (
        <div className={styles.title}>
          <span>{title}</span>
        </div>
      );
    } else {
      return <></>;
    }
  };

  const getFooter = (positiveInfo: { text: string }) => {
    if (Object.keys(positiveInfo).length > 0) {
      return (
        <div
          className={styles.bottom}
          onClick={() => {
            setDialogVisible(false);
          }}
        >
          <div className={styles.button}>{positiveInfo.text}</div>
        </div>
      );
    } else {
      return <></>;
    }
  };

  const renderInfoCard = () => {
    const { rebateInfo } = repaymentData || {};

    const { rebateTips = '' } = rebateInfo || {};
    // TODO: 返现卡片
    const haveImg = rebateTips.includes('img');
    const styl = {
      display: 'flex',
      alignItems: 'center',
    };
    if (!rebateTips) {
      return null;
    }
    return (
      <>
        <div className={styles.repaymentDivider} />
        <div
          className={styles.infoCardBox}
          style={haveImg ? styl : {}}
          dangerouslySetInnerHTML={{ __html: rebateTips }}
        />
      </>
    );
  };

  const renderTabTitle = () => {
    if (isTabTitle) {
      return (
        <div className={styles.repaymentListTitleTab}>
          <div
            onClick={() => {
              setSelectTabKey(TAB_KEY.REPAY);
            }}
            className={`${styles.tabItem} ${
              selectTabKey === TAB_KEY.REPAY ? styles.tabItemSelected : ''
            }`}
          >
            还款明细
            {selectTabKey === TAB_KEY.REPAY && (
              <div className={styles.tabItemSelectedLine} />
            )}
          </div>
          <div
            onClick={() => {
              track('page7_4_576');
              setSelectTabKey(TAB_KEY.PAY);
            }}
            className={`${styles.tabItem} ${
              selectTabKey === TAB_KEY.PAY ? styles.tabItemSelected : ''
            }`}
          >
            支付明细
            {selectTabKey === TAB_KEY.PAY && (
              <div className={styles.tabItemSelectedLine} />
            )}
          </div>
        </div>
      );
    }

    const hasMultipleRefunds = repaymentData?.refundVOList?.length > 0;
    return hasMultipleRefunds ? (
      <div className={styles.repaymentListTitle}>还款明细</div>
    ) : null;
  };

  const renderDeduct = () => {
    const { deductDetails = {} } = repaymentData || {};
    const { deductTips, deductInfoList = [] } = deductDetails;
    const localDeductInfoList = [
      {
        deductTypeDesc: '银行卡',
        deductAmtStr: '支付金额',
      },
      ...deductInfoList,
    ];
    return (
      <div className={styles.payDeductBox}>
        {!!deductTips && <div className={styles.payTipBox}>{deductTips}</div>}
        <div className={styles.payDataBox}>
          {localDeductInfoList?.map((item: any, index: number) => {
            const { deductTypeDesc, deductAmtStr } = item || {};
            return (
              <div key={index} className={styles.payItemBox}>
                <div className={styles.payItemCell}>{deductTypeDesc}</div>
                <div className={styles.payItemCell}>{deductAmtStr}</div>
              </div>
            );
          })}
        </div>
      </div>
    );
  };

  const renderRepaymentBillView = () => {
    return (
      <div className={styles.repayDetailPage}>
        <div className={styles.repaymentText}>还款金额（元）</div>
        <div className={styles.amountLayout}>
          <div className={styles.repaymentAmount}>
            {repaymentData.refundAmount}
          </div>
          <div
            className={styles.repaymentType}
            style={{
              color: repaymentData.refundType?.color,
              borderColor: repaymentData.refundType?.color,
            }}
          >
            {repaymentData.refundType?.value}
          </div>
        </div>

        <div className={styles.infoLayout}>
          <div className={styles.infoItem}>
            <div className={styles.infoItemTitle}>支付方式</div>
            <div className={styles.infoItemValue}>{repaymentData.payType}</div>
          </div>
          <div className={styles.infoItem}>
            <div className={styles.infoItemTitle}>还款时间</div>
            <div className={styles.infoItemValue}>
              {repaymentData.refundDate}
            </div>
          </div>
        </div>
        {renderInfoCard()}
        <div className={styles.repaymentDivider} />

        {/* 仅还款明细时 为title， 当包含支付明细时，为tab */}
        {renderTabTitle()}

        {selectTabKey === TAB_KEY.REPAY && (
          <>
            {repaymentData?.refundVOList?.map((item) => {
              return RepaymentItemView(item);
            })}
          </>
        )}

        {selectTabKey === TAB_KEY.PAY && renderDeduct()}

        <Dialog
          visible={dialogVisible}
          customNavBar={false}
          header={getHeader(dialogData?.title || '')}
          footer={getFooter(dialogData?.positiveInfo || {})}
          dialogWrapperCls={styles.modalWrapper}
          dialogContentCls={styles.modalCommonContent}
        >
          <div
            className={styles.content}
            dangerouslySetInnerHTML={{ __html: dialogData?.message }}
          />
        </Dialog>
      </div>
    );
  };

  const renderErrorView = () => {
    return requestError ? (
      <TransLogError retryCallBack={() => requestRepaymentData()} />
    ) : null;
  };

  useEffect(() => {
    if (repaymentData?.refundType?.value) {
      track('page7_1_573');
    }
  }, [repaymentData?.refundType?.value]);

  useEffect(() => {
    if (repaymentData?.rebateInfo?.rebateTips) {
      track('page7_2_574');
    }
  }, [repaymentData?.rebateInfo?.rebateTips]);
  useEffect(() => {
    if (isTabTitle) {
      track('page7_3_575');
    }
  }, [isTabTitle]);

  return repaymentData.payType ? renderRepaymentBillView() : renderErrorView();
};

export default RepayDetailPage;
