import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import { useEffect, useState } from 'react';

import { onlineConsultIcon } from '@/images/commonIcon';
import { useTrack } from '@/utils';
import { composeParams } from '@/utils/composeParams';

import { queryCouponInfo } from '../services';
import { Coupon } from './components';
import styles from './index.less';
import { TRADE_RECORD_COUPON_INFO_PAGE_TRACK_POINT } from './trackPoint';

// const composeParams = () => {
//   const allParams = {
//     ...ShuheAPI.allParams()?.sh_bizParams,
//     ...ShuheAPI.allParams(),
//   };
//   return allParams;
// };

interface couponInfoPageData {
  couponRules: string[];
  couponInfos: couponInfoItm[];
}

interface couponInfoItm {
  couponValue: string;
  couponName: string;
  couponMainName: string;
  effectiveUntilStr: string;
  useStatus: string;
  useStatusDesc: string;
  useCondDetailTitle: string;
  useRule: string;
  useCondDetail: string;
}

const CouponInfoPage = () => {
  const track = useTrack(TRADE_RECORD_COUPON_INFO_PAGE_TRACK_POINT.PAGE_NAME);

  const [couponInfoPageData, setCouponInfoPageData] =
    useState<couponInfoPageData>({
      couponRules: [],
      couponInfos: [],
    });

  const generateCouponItm = ({
    couponValue,
    couponName,
    couponMainName,
    effectiveUntilStr,
    useStatus,
    useStatusDesc,
    useCondDetailTitle,
    useRule,
    useCondDetail,
  }: couponInfoItm) => ({
    mainTitle: couponValue,
    name: couponName,
    campaignName: couponMainName,
    effectiveTime: effectiveUntilStr,
    status: useStatus,
    operation: useStatusDesc,
    detailTitle: useCondDetailTitle || '详细信息',
    detail: useRule,
    useCondDetail,
  });

  const renderTopTipsCard = () => {
    const { couponRules = [] as string[] } = couponInfoPageData;

    const hasTopTips = couponRules.length > 0;

    const topTipsTrack = () => {
      if (hasTopTips) {
        track({
          eventKey:
            TRADE_RECORD_COUPON_INFO_PAGE_TRACK_POINT.TOP_TIPS_EXPOSURE.key,
          eventType:
            TRADE_RECORD_COUPON_INFO_PAGE_TRACK_POINT.TOP_TIPS_EXPOSURE.type,
          behaviorName:
            TRADE_RECORD_COUPON_INFO_PAGE_TRACK_POINT.TOP_TIPS_EXPOSURE.value(),
        });
      }
    };

    topTipsTrack();

    return hasTopTips ? (
      <div className={styles.topTipsCard}>
        <div className={styles.topTipsCardTitle}>温馨提示：</div>
        <div className={styles.topTipsCardContent}>
          {couponRules.map((item: string, index: number) => {
            return (
              <div key={index} className={styles.topTipsCardContentItem}>
                <div className={styles.point} />
                <div className={styles.text}>{item}</div>
              </div>
            );
          })}
        </div>
      </div>
    ) : null;
  };

  const renderCouponItm = (itm: couponInfoItm, idx: number) => {
    const renderItm = generateCouponItm(itm);

    return <Coupon key={idx} {...renderItm} />;
  };

  const renderCouponList = () => {
    const { couponInfos = [] } = couponInfoPageData;
    return <div>{couponInfos.map(renderCouponItm)}</div>;
  };

  const getCouponPageData = () => {
    const querySuccess = (resp: { code: number; data: couponInfoPageData }) => {
      const { data = {} as couponInfoPageData } = resp || {};
      console.log('resp: ', resp);
      setCouponInfoPageData(data);
    };

    const queryFail = (err: any) => {
      console.log('err: ', err);
    };

    const { couponIds = '' } = composeParams();

    queryCouponInfo({
      couponIds,
    }).then(querySuccess, queryFail);
  };

  useEffect(() => {
    const setNav = () => {
      if (!device.isInApp) {
        document.title = '已使用优惠券';
        return;
      }

      track({
        eventKey:
          TRADE_RECORD_COUPON_INFO_PAGE_TRACK_POINT
            .ONLINE_CONSULTATION_ENTRY_EXPOSURE.key,
        eventType:
          TRADE_RECORD_COUPON_INFO_PAGE_TRACK_POINT
            .ONLINE_CONSULTATION_ENTRY_EXPOSURE.type,
        behaviorName:
          TRADE_RECORD_COUPON_INFO_PAGE_TRACK_POINT.ONLINE_CONSULTATION_ENTRY_EXPOSURE.value(),
      });

      const backHandler = () => {
        ShuheAPI.popWindow();
      };
      const extraPra: {
        imageName?: string;
        label?: string;
        imageUrl?: string;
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
        title: '已使用优惠券',
        rightBarItem: {
          ...extraPra,
          callback: () => {
            track({
              eventKey:
                TRADE_RECORD_COUPON_INFO_PAGE_TRACK_POINT
                  .ONLINE_CONSULTATION_ENTRY_CLICK.key,
              eventType:
                TRADE_RECORD_COUPON_INFO_PAGE_TRACK_POINT
                  .ONLINE_CONSULTATION_ENTRY_CLICK.type,
              behaviorName:
                TRADE_RECORD_COUPON_INFO_PAGE_TRACK_POINT.ONLINE_CONSULTATION_ENTRY_CLICK.value(),
            });

            ShuheAPI.openUrl(
              'huanbei://onlineConsult?enterPageId=Repay_Used_Coupons&enterId=1',
            );
          },
        },
      });
    };
    setNav();

    getCouponPageData();
  }, []);

  return (
    <div className={styles.couponInfoPage}>
      {renderTopTipsCard()}
      {renderCouponList()}
      <div className={styles.noMoreCoupon}>没有更多了</div>
    </div>
  );
};

export default CouponInfoPage;
