import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import { Fragment, useEffect, useRef, useState } from 'react';

import { onlineConsultIcon } from '@/images/commonIcon';
import adaptAPI from '@/lib/adaptAPI';
import confplus from '@/services/confplus';
import { useTrack } from '@/utils';

import { ModalSettle } from '../components';
import { noBillV2, rightArrowV3 } from '../img';
import { queryAllBill } from '../services';
import { CardV7 } from './components';
import styles from './index.less';
import { REPAYMENT_ALL_BILL_PAGE_TRACK_POINT } from './trackPoint';

const AllBillPage = () => {
  const track = useTrack(REPAYMENT_ALL_BILL_PAGE_TRACK_POINT.PAGE_NAME);

  const [allBillPageData, setAllBillPageData] = useState({});
  const [borrowingRecordStatus, setBorrowingRecordStatus] = useState({});

  // 账单加载超时，显示账单不全弹窗
  const [billLoadFailModalVisible, setBillLoadFailModalVisible] =
    useState(false);
  const billLoadFailModalConfig = useRef({});

  const billListItmTrackFnList = useRef([]);

  const getConfplusConfig = () => {
    const borrowingRecordKey = 'repayment_borrowing_record_visible_config';
    confplus.get(borrowingRecordKey).then((res) => {
      const { data = {} } = res;
      setBorrowingRecordStatus(data);
    });
  };

  const getAllBillData = () => {
    const queryAllBillSuccess = (resp) => {
      const { data = {} } = resp || {};
      // console.log('data', data);
      setAllBillPageData(data);
    };

    const queryAllBillFail = (error) => {
      console.log('error', error);
    };

    queryAllBill().then(queryAllBillSuccess).catch(queryAllBillFail);
  };

  const groupByYear = (monthBillList) => {
    return monthBillList.reduce((acc, currentItem) => {
      const year = currentItem.billCycle.slice(0, 4); // 提取年份

      // 检查acc中是否已经存在该年份的数组，如果不存在则初始化为空数组
      if (!acc[year]) {
        acc[year] = [];
      }

      // 将当前项添加到相应年份的数组中
      acc[year].push(currentItem);

      return acc;
    }, {});
  };

  const convertToObjectList = (groupedByYear) => {
    return Object.entries(groupedByYear).map(([year, bills]) => ({
      year,
      bills,
    }));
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

  const renderTopCard = (dataSource) => {
    const { queryFailExplain = '' } = dataSource || {};

    const { TOTAL = false } = borrowingRecordStatus || {};

    const handleTimeoutModalClick = () => {
      generateTimeoutModelConfig({
        message: queryFailExplain,
      });
      setBillLoadFailModalVisible(true);
    };

    // 初始化渲染账单信息服务端未返回时不展示卡片
    if (!dataSource || Object.keys(dataSource).length === 0) return null;

    return (
      <CardV7
        dataSource={dataSource}
        timeoutModalClick={handleTimeoutModalClick}
        hasBorrowingRecord={TOTAL}
      />
    );
  };

  const renderBillListByYear = () => {
    const { monthBillList = [] } = allBillPageData || {};

    const groupedByYear = groupByYear(monthBillList);

    const objectList = convertToObjectList(groupedByYear);

    const renderBillListItm = (itm, index) => {
      const {
        monthBillTitle = '',
        repayAmtStr = '',
        overDue = false,
        billStatusTag = '',
        billCycle = '',
      } = itm || {};

      const isShowOverdueTage = Boolean(overDue && billStatusTag);

      const hiddenStyl = {
        display: 'none',
      };

      const billListItmTrack = () => {
        if (isShowOverdueTage) {
          track({
            eventKey:
              REPAYMENT_ALL_BILL_PAGE_TRACK_POINT.OVERDUE_TAG_EXPOSURE.key,
            eventType:
              REPAYMENT_ALL_BILL_PAGE_TRACK_POINT.OVERDUE_TAG_EXPOSURE.type,
            behaviorName:
              REPAYMENT_ALL_BILL_PAGE_TRACK_POINT.OVERDUE_TAG_EXPOSURE.value(),
          });
        }
      };

      billListItmTrackFnList.current.push(billListItmTrack);

      const handleRightIconClick = () => {
        track({
          eventKey:
            REPAYMENT_ALL_BILL_PAGE_TRACK_POINT.MONTHLY_BILL_ENTRY_CLICK.key,
          eventType:
            REPAYMENT_ALL_BILL_PAGE_TRACK_POINT.MONTHLY_BILL_ENTRY_CLICK.type,
          behaviorName:
            REPAYMENT_ALL_BILL_PAGE_TRACK_POINT.MONTHLY_BILL_ENTRY_CLICK.value(),
        });

        let url = `${window.origin}/businessweb/repayment-monthBill`;

        if (device.mpaas) {
          url = 'huanbei://mPaaS/repaymentMonthBill';
        }

        const jumpParams = {
          billMonth: billCycle,
        };

        // console.log('jumpUrl jumpParams: ', url, jumpParams);
        ShuheAPI.openUrl(url, jumpParams);
      };

      return (
        <div key={index} className={styles.cardListItmBox}>
          <div className={styles.itmLeft}>
            <div className={styles.leftText}>{monthBillTitle}</div>
            <div
              className={styles.leftTag}
              style={isShowOverdueTage ? {} : hiddenStyl}
            >
              {billStatusTag}
            </div>
          </div>
          <div className={styles.itmRight} onClick={handleRightIconClick}>
            <div className={styles.rightText}>{repayAmtStr}</div>
            <img className={styles.rightIcon} src={rightArrowV3} />
          </div>
        </div>
      );
    };

    const renderBillListCard = (item, index) => {
      const { year, bills } = item || {};
      return (
        <Fragment key={year}>
          <div className={styles.dividerV2} />
          <div key={index} className={styles.cardBox}>
            <div className={styles.cardTitleBox}>{`${year}年`}</div>
            <div key={index} className={styles.cardListBox}>
              {bills.map(renderBillListItm)}
            </div>
          </div>
        </Fragment>
      );
    };

    return (
      <div className={styles.listContent}>
        {objectList.map(renderBillListCard)}
      </div>
    );
  };

  const renderNoMoreDataBar = () => {
    const { monthBillList = [] } = allBillPageData || {};
    return monthBillList?.length ? (
      <div className={styles.noMoreDataBar}>没有更多了</div>
    ) : null;
  };

  const renderNoBillDataView = () => {
    const { notHaveBillGuideInfo = {} } = allBillPageData || {};

    const {
      buttonName = '',
      buttonUrl = '',
      guideTips = '',
    } = notHaveBillGuideInfo || {};

    const handleBottomBtnClick = () => {
      // console.log('buttonUrl: ', buttonUrl);
      ShuheAPI.openUrl(buttonUrl);
    };

    return (
      <div className={styles.allBillPage}>
        <div className={styles.divider} />
        <div className={styles.divider} />
        <div className={styles.divider} />
        <div className={styles.divider} />

        <div className={styles.emptyView}>
          <div className={styles.emptyImgBox}>
            <img className={styles.emptyImg} src={noBillV2} />
          </div>
          {Boolean(guideTips) && (
            <div className={styles.emptyGuideTips}>{guideTips}</div>
          )}
          {Boolean(buttonName) && (
            <div className={styles.emptyGuideBtnBox}>
              <div
                className={styles.emptyGuideBtn}
                onClick={handleBottomBtnClick}
              >
                {buttonName}
              </div>
            </div>
          )}
        </div>
      </div>
    );
  };

  const renderNormalBillDataView = () => {
    const { topCardInfo = {} } = allBillPageData || {};
    return (
      <div className={styles.allBillPage}>
        <div className={styles.divider} />

        {renderTopCard(topCardInfo)}

        {renderBillListByYear()}

        <div className={styles.divider} />

        {renderNoMoreDataBar()}

        <div className={styles.dividerV2} />

        <ModalSettle
          visible={billLoadFailModalVisible}
          {...billLoadFailModalConfig.current}
        />
      </div>
    );
  };

  const dynamicRenderView = () => {
    const { notHaveBillGuideInfo } = allBillPageData || {};

    return notHaveBillGuideInfo
      ? renderNoBillDataView()
      : renderNormalBillDataView();
  };

  useEffect(() => {
    track({
      eventKey: REPAYMENT_ALL_BILL_PAGE_TRACK_POINT.PAGE_EXPOSURE.key,
      eventType: REPAYMENT_ALL_BILL_PAGE_TRACK_POINT.PAGE_EXPOSURE.type,
      behaviorName: REPAYMENT_ALL_BILL_PAGE_TRACK_POINT.PAGE_EXPOSURE.value(),
    });

    const setNav = () => {
      if (!device.isInApp) {
        document.title = '全部账单';
        return;
      }

      track({
        eventKey:
          REPAYMENT_ALL_BILL_PAGE_TRACK_POINT.ONLINE_CONSULTATION_ENTRY_EXPOSURE
            .key,
        eventType:
          REPAYMENT_ALL_BILL_PAGE_TRACK_POINT.ONLINE_CONSULTATION_ENTRY_EXPOSURE
            .type,
        behaviorName:
          REPAYMENT_ALL_BILL_PAGE_TRACK_POINT.ONLINE_CONSULTATION_ENTRY_EXPOSURE.value(),
      });

      const backHandler = () => {
        ShuheAPI.popWindow();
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
        navTitle: '全部账单',
        rightBarItem: {
          ...extraPra,
          callback: () => {
            track({
              eventKey:
                REPAYMENT_ALL_BILL_PAGE_TRACK_POINT
                  .ONLINE_CONSULTATION_ENTRY_CLICK.key,
              eventType:
                REPAYMENT_ALL_BILL_PAGE_TRACK_POINT
                  .ONLINE_CONSULTATION_ENTRY_CLICK.type,
              behaviorName:
                REPAYMENT_ALL_BILL_PAGE_TRACK_POINT.ONLINE_CONSULTATION_ENTRY_CLICK.value(),
            });

            ShuheAPI.openUrl(
              'huanbei://onlineConsult?enterPageId=Repay_All_bills&enterId=1',
            );
          },
        },
      });
    };

    setNav();

    getAllBillData();
    getConfplusConfig();
  }, []);

  useEffect(() => {
    // console.log('allBillPageData', allBillPageData);
    // 优化埋点曝光逻辑
    billListItmTrackFnList.current.forEach((fn) => fn && fn());
    billListItmTrackFnList.current = [];
  }, [allBillPageData]);

  return dynamicRenderView();
};

export default AllBillPage;
