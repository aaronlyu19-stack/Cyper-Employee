import { Toast } from '@shuhecomp/polyfill-js';
import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import { useEffect, useRef, useState } from 'react';

import { ModalWrap } from '@/components/NormalModal';
import { onlineConsultIcon } from '@/images/commonIcon';
import adaptAPI from '@/lib/adaptAPI';
import { compareAppVersion } from '@/pages/tradeRecord/loanDetail/components/noticeBarCom/index.tsx';
import { composeParams } from '@/utils/composeParams';
import { copy, useTrack } from '@/utils/index';

import { infoIcon, jmpIcon, noticeIcon } from '../images';
import {
  getCalendarSettingInfo,
  markUserSettingCalendarSuccess,
  queryLoanInfo,
} from '../services';
import {
  formatEventData,
  getTrackData,
  getTrackPageName,
} from '../utils/autoTrackPoint/trackData_1';
import { addNoticeToCalendar } from '../utils/calendar';
import styles from './index.less';

const ICON_BORROW_ALERT_CLOSE = `data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAC0AAAAtCAYAAAA6GuKaAAAACXBIWXMAACE4AAAhOAFFljFgAAAAAXNSR0IArs4c6QAAAARnQU1BAACxjwv8YQUAAAHcSURBVHgB7ZgxbsIwFIZNwtCRFRjgCBEsHekNeoRygs6dytitK51KN67QqTCDUHsDusAlEqXvjxoprezEsd+b8CdZwsbx+/II8ZOVCgQCgYshrvtyMpk89/v9JbXe+XzeKmGm0+k9xVoPh8Px6XR6N80zSidJMouiaNnpdHrUZrSYkhSnBD1SnCfEo+41iW9J/KibG5kW6Xa7f/q02AILKwF+hRfVsTRNj6b5xkzjLim737TYbTkmkXGdMP3C88PhsDFdU/tMk9ynpLhJeLfbrequq5UGUuKuwqBRGnCL+wgDK2nAJe4rDKylga84hzBoJQ1cxbmEQWtp0FacUxg4SQNbcW5h4CwNmsQlhIsYigGSuyO513/DG2qz6gCHMPDKdIku48S4OodLGLBIA4N4AadwsZ7iZaQbzLJspBhhy7TuT1fCXR2ySBuE36glZYdT3Fva9Frb7/cLqbLWS7rpPSxV1jpL224cEuJO0m13Om7x1tKuWzOneCtp31qCS9xamqv44RC3kuau1nzFG6Wlyksf8aazPBHhEldxYz2Ns7w4jj+UkHAVXT1O/RvaVTe6+dZneVLCgI7AVnmez23n25zloftAd71WguBRGQwGX/TximK+SMcLBAKXyA+sUX8dwzS/fQAAAABJRU5ErkJggg==`;

interface LoanInfo {
  itemName: string;
  itemValue: string;
  itemCode: string;
  iconLogoUrl: string;
}

interface RepayInfo {
  repayRemind: {
    repayRemindAddTips: string;
  };
  repayInfoItems: LoanInfo[];
}
interface LoanInfoPageData {
  lendInfo: LoanInfo;
  repayInfo: RepayInfo;
}

const trackData = getTrackData('tradeRecordLoanInfo');
// console.log('debug-trackData', trackData);

const itemCodeMap = {
  LEND_CERT: 'LEND_CERT', // 借款凭证
  LEND_CARD: 'LEND_CARD', // 借记卡
  LEND_ORDER_NO: 'LEND_ORDER_NO', // 订单号
  NORMAL: 'NORMAL', // 普通 默认纯展示item
};

// const composeParams = () => {
//   const allParams = {
//     ...ShuheAPI.allParams()?.sh_bizParams,
//     ...ShuheAPI.allParams(),
//   };
//   return allParams;
// };

const LoanInfoPage = () => {
  const _track = useTrack(getTrackPageName('tradeRecordLoanInfo'));
  const track = (trackId: string, ...args: any[]) => {
    _track(formatEventData(trackData[trackId], ...args));
  };
  const [loanInfoData, setLoanInfoData] = useState<LoanInfoPageData>({});
  const calendarEventConfig = useRef<Object>({});
  const [addCalendarVisible, setAddCalendarVisible] = useState(false);
  const [guaranteeStatementDialogVisible, setGuaranteeStatementDialogVisible] =
    useState<boolean>(false);
  const [guaranteeStatementDialogConfig, setGuaranteeStatementDialogConfig] =
    useState<any>({});
  const modalMountNode = useRef<any>(); // 弹窗挂载节点
  const addCalendarClicked = useRef(false);

  const getLoanInfoData = () => {
    const queryLoanInfoSuccess = (resp) => {
      const { data } = resp;
      setLoanInfoData(data);
      const { unionLoanInsureDesc, unionLoanInsureDetail } = data || {};
      setGuaranteeStatementDialogConfig({
        unionLoanInsureDesc,
        unionLoanInsureDetail,
      });
      if (unionLoanInsureDesc) {
        track('page173_9_650');
      }
    };
    const queryLoanInfoFail = (err) => {
      console.log('获取数据失败', err);
    };
    const { orderNo } = composeParams();
    queryLoanInfo(orderNo).then(queryLoanInfoSuccess, queryLoanInfoFail);
  };

  const getCalendarSettingData = () => {
    const getCalendarSettingInfoSuccess = (resp: any) => {
      setAddCalendarVisible(true);
      calendarEventConfig.current = { action: 'add', calendarData: resp?.data };
      console.log('calendarEventConfig: ', calendarEventConfig.current);
      // const { data } = resp || {};
      // const { events = [] } = data || {};

      // const _remindEvents = events.map((event: any) => {
      //   const {
      //     startTime = '',
      //     endTime = '',
      //     remindEndTime = '',
      //     remindStartTime = '',
      //     repaySettingTitle = '',
      //     settingRemark = '',
      //     repetitionRemind,
      //   } = event;
      //   return {
      //     title: repaySettingTitle,
      //     notes: settingRemark,
      //     startDate: `${remindStartTime} ${startTime}`,
      //     endDate: `${remindEndTime} ${endTime}`,
      //     alarmOffset: 0,
      //     recurrence: repetitionRemind ? 'monthly' : '',
      //     recurrenceEndDate: remindEndTime,
      //   };
      // });

      // calendarEventConfig.current = { action: 'add', events: _remindEvents };
      // console.log('calendarEventConfig: ', calendarEventConfig.current);
    };

    const getCalendarSettingInfoFail = (err) => {
      console.log('获取数据失败', err);
    };

    const { orderNo } = composeParams();
    getCalendarSettingInfo({
      orderNo,
    }).then(getCalendarSettingInfoSuccess, getCalendarSettingInfoFail);
  };

  const postCalendarSetSuccess = () => {
    setAddCalendarVisible(false);
    Toast.info('添加成功');
    const { p_u: uid, orderNo } = composeParams();
    markUserSettingCalendarSuccess({
      uid,
      settingType: 'REPAY_REMIND',
      orderNo,
    });
  };

  const renderCardItem = (itm: LoanInfo, idx: number) => {
    const { itemName, itemValue, itemCode, iconLogoUrl } = itm;

    let rightNode = null;

    let lenOverflow = false;

    if (itemCodeMap.LEND_CERT === itemCode) {
      if (itemValue?.entranceFlag) {
        if (itemValue?.existFlag) {
          track('page173_6_647');
        } else {
          track('page173_4_645');
        }
      }
    }

    switch (itemCode) {
      case itemCodeMap.LEND_ORDER_NO: {
        let itemV = '';
        let itmeV2 = '';
        lenOverflow = itemValue?.length > 20;
        if (lenOverflow) {
          itemV = itemValue?.slice(0, 20);
          itmeV2 = itemValue?.slice(20);
        }
        rightNode = itemValue ? (
          <div className={styles.cardItemRightBox}>
            {lenOverflow ? (
              <div className={styles.copyTextValOverflow}>
                <div className={styles.divItm}>{itemV}</div>
                <div className={styles.divItm}>{itmeV2}</div>
              </div>
            ) : (
              <span className={styles.copyTextVal}>{itemValue}</span>
            )}
            <span
              className={styles.copyText}
              onClick={() => {
                track('page173_3_644');
                copy(itemValue, '复制成功');
              }}
              style={
                lenOverflow
                  ? {
                      alignSelf: 'flex-start',
                    }
                  : {}
              }
            >
              复制
            </span>
          </div>
        ) : null;
        break;
      }
      case itemCodeMap.LEND_CARD: {
        rightNode = itemValue ? (
          <div className={styles.cardItemRightBox}>
            {iconLogoUrl && (
              <img src={iconLogoUrl} className={styles.bankLogo} />
            )}
            <span className={styles.bankName}>{itemValue}</span>
          </div>
        ) : null;
        break;
      }
      case itemCodeMap.LEND_CERT: {
        const handleJmpToLoanProofPage = () => {
          track('page173_5_646');
          // 跳转借款证明上传 app内用H5链接，非app内用huanbei链接，taro路由会解析
          const { orderNo, p_u: uid } = composeParams();
          const param = { orderNo, uid };
          let jumpUrl = '';
          if (device.isInApp) {
            jumpUrl = `${window.origin}/taroweb/loan/borrwoed-credential-upload`;
          } else {
            jumpUrl = 'huanbei://credentialUpload';
          }
          console.log('jumpUrl & param :', jumpUrl, param);
          ShuheAPI.openUrl(jumpUrl, param);
        };
        const { entranceFlag = false, existFlag = false } = itemValue || {};

        if (entranceFlag) {
          const styl = {
            color: '#999',
          };
          rightNode = (
            <div
              className={styles.cardItemRightBox}
              onClick={existFlag ? () => {} : handleJmpToLoanProofPage}
            >
              <span
                className={styles.loanProofText}
                style={existFlag ? styl : {}}
              >
                {existFlag ? '已上传' : '请上传'}
              </span>
              {existFlag ? null : (
                <img src={jmpIcon} className={styles.loanProofIcon} />
              )}
            </div>
          );
        } else {
          rightNode = null;
        }
        break;
      }
      default:
        rightNode = itemValue ? (
          <div className={styles.cardItemRightBox}>{itemValue}</div>
        ) : null;
        break;
    }

    return (
      rightNode && (
        <div key={idx} className={styles.cardItemBox}>
          <div
            className={styles.cardItemLeftBox}
            style={
              lenOverflow
                ? {
                    alignSelf: 'flex-start',
                  }
                : {}
            }
          >
            {itemName}
          </div>
          {rightNode}
        </div>
      )
    );
  };

  const renderLoanInfoCard = () => {
    const { lendInfo = [] } = loanInfoData;
    return (
      <div className={styles.loanInfoCardBox}>
        <div className={styles.loanInfoCardTitle}>借款信息</div>
        {lendInfo.map(renderCardItem)}
      </div>
    );
  };

  const renderRepayInfoCard = () => {
    const { repayInfo = {} } = loanInfoData;
    const { repayInfoItems = [] } = repayInfo;
    if (repayInfoItems.length <= 1) {
      const repayDayInfo = repayInfoItems[0] || {};
      const { itemValue: val } = repayDayInfo;
      // 没有还款日整个卡片都不展示了
      if (!val) {
        return null;
      }
    }

    return (
      <>
        <div className={styles.divider} />
        <div className={styles.repayInfoCardBox}>
          <div className={styles.repayInfoCardTitle}>还款信息</div>
          {repayInfoItems.map(renderCardItem)}
        </div>
      </>
    );
  };

  const renderRepayRemindBar = () => {
    if (!addCalendarVisible) {
      return null;
    }
    if (!compareAppVersion()) {
      return null;
    }
    const { repayInfo = {} } = loanInfoData;
    const { repayRemind = {} } = repayInfo;
    const { repayRemindAddTips = '' } = repayRemind;

    if (repayRemindAddTips) {
      track('page173_7_648');
    }

    const handleAddRepayRemind = () => {
      track('page173_8_649');
      if (addCalendarClicked.current) {
        return;
      }
      addCalendarClicked.current = true;
      console.log('添加还款日历');

      addNoticeToCalendar(
        calendarEventConfig.current,
        postCalendarSetSuccess,
        () => {
          addCalendarClicked.current = false;
        },
      );
    };

    return repayRemindAddTips ? (
      <>
        <div className={styles.divider} />
        <div className={styles.repayRemindBarBox}>
          <div className={styles.repayRemindBarLeftBox}>
            <img src={noticeIcon} className={styles.repayRemindIcon} />
            <div className={styles.repayRemindText}>{repayRemindAddTips}</div>
          </div>
          <div className={styles.repayRemindBarRightBox}>
            <div
              className={styles.repayRemindBtn}
              onClick={handleAddRepayRemind}
            >
              去添加
            </div>
          </div>
        </div>
      </>
    ) : null;
  };

  const renderBottomTips = () => {
    const { unionLoanInsureDesc: tipsText } =
      guaranteeStatementDialogConfig || {};
    return tipsText ? (
      <div className={styles.bottomTipsBox}>
        <span className={styles.bottomTipsText}>
          <span
            className={styles.bottomTipsTextInline}
            dangerouslySetInnerHTML={{
              __html: tipsText,
            }}
          />
          <img
            className={styles.bottomTipsIcon}
            onClick={() => {
              track('page173_10_651');
              setGuaranteeStatementDialogVisible(true);
              track('page173_11_652');
            }}
            src={infoIcon}
          />
        </span>
      </div>
    ) : null;
  };

  const renderDialogHeader = () => {
    const { title: titleStr = '说明' } = guaranteeStatementDialogConfig || {};
    return (
      <div className={styles.modalHeader}>
        <span className={styles.modalCloseImage} />
        <span className={styles.modalTitle}>{titleStr}</span>
        <div
          className={styles.modalCloseWrapper}
          onClick={() => {
            track('page173_13_705');
            setGuaranteeStatementDialogVisible(false);
          }}
        >
          <img
            className={styles.modalCloseImage}
            src={ICON_BORROW_ALERT_CLOSE}
          />
        </div>
      </div>
    );
  };

  const renderDialogContent = () => {
    const { unionLoanInsureDetail = {} } = guaranteeStatementDialogConfig || {};
    const { insureDesc, itemList = [], title } = unionLoanInsureDetail;
    const renderItem = (item) => {
      const { desc = '-', key = '' } = item;
      return (
        <div className={styles.contentLine2Item}>
          <div>{key}</div>
          <div>{desc}</div>
        </div>
      );
    };
    return (
      <div className={styles.modalContent}>
        {title && <div className={styles.contentLine1}>{title}</div>}
        {itemList?.length && (
          <div className={styles.contentLine2}>
            {itemList?.map((item) => renderItem(item))}
          </div>
        )}
        {insureDesc && <div className={styles.contentLine3}>{insureDesc}</div>}
      </div>
    );
  };

  const renderDialogFooter = () => {
    const { btnText = '我知道了' } = guaranteeStatementDialogConfig || {};
    return (
      <div className={styles.modaleFooter}>
        <div
          className={styles.buttomBtn}
          onClick={() => {
            track('page173_12_704');
            setGuaranteeStatementDialogVisible(false);
          }}
        >
          {btnText}
        </div>
      </div>
    );
  };

  const pageDidVisibleReloadPage = () => {
    if (device.isInApp) {
      // 延迟注入事件，解决ios和安卓pageDidBecomeVisible两端不一致问题
      setTimeout(() => {
        adaptAPI.pageDidBecomeVisible(getLoanInfoData);
      }, 2000);
    } else {
      ShuheAPI.pageDidBecomeVisible(() => getLoanInfoData(), {
        once: false,
      });
    }
  };
  useEffect(() => {
    const setNav = () => {
      if (!device.isInApp) {
        document.title = '借款明细';
        return;
      }

      const backHandler = () => {
        ShuheAPI.popWindow();
      };
      const extraPra: {
        imageName?: string;
        label?: string;
      } = {};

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

      ShuheAPI.updateNavigationBar({
        backHandler,
        title: '借款明细',
        rightBarItem: {
          ...extraPra,
          callback: () => {
            track('page173_2_643');
            ShuheAPI.openUrl(
              'huanbei://onlineConsult?enterPageId=Repay_Loan_Details&enterId=1',
            );
          },
        },
      });
      track('page173_1_642');
    };
    setNav();

    // 页面重回栈顶时重载页面
    pageDidVisibleReloadPage();

    getLoanInfoData();
    getCalendarSettingData();
  }, []);

  return (
    <div className={styles.loanInfoPage} ref={modalMountNode}>
      <div className={styles.divider} />
      {renderLoanInfoCard()}
      {renderRepayInfoCard()}
      {renderRepayRemindBar()}
      <div className={styles.divider} />
      {renderBottomTips()}
      <ModalWrap
        visible={guaranteeStatementDialogVisible}
        mountNode={modalMountNode.current}
        type="bottom"
      >
        <div className={styles.infoModalBox}>
          {renderDialogHeader()}
          {renderDialogContent()}
          {renderDialogFooter()}
        </div>
      </ModalWrap>
    </div>
  );
};

export default LoanInfoPage;
