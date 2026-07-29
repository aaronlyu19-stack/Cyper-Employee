import { useMemoizedFn } from '@shuhecomp/hooks';
import { Member } from '@shuhecomp/mobile-plus';
import { Toast } from '@shuhecomp/polyfill-js';
import { device } from '@shuhejs/device';
import React, { useEffect, useState } from 'react';

import { ProtocolGuideModal } from '@/components/ProtocolGuideModal';
import adaptAPI from '@/lib/adaptAPI';
import { openUrlWithPageVisible } from '@/utils/openUrlWithPageVisible';
import { formatRichText } from '@/utils/richText';

import selectedIcon from '../InsuranceAddOn/components/InsuranceAddOnModal/img/selected.svg';
import unselectedIcon from '../InsuranceAddOn/components/InsuranceAddOnModal/img/unselected.svg';
import {
  ISceneType,
  PAGE_TYPE,
  pageTypes,
  SCENE_TYPE,
  sceneTypes,
} from './constants';
import styles from './index.less';
import {
  getMembershipEntryInfo,
  GetMembershipEntryInfoResponse,
} from './services';

const MEMBER_POPUP_LINK = 'huanbei://openMemberPopup';

const reloadPage = () => {
  if (device.isInApp) {
    adaptAPI.reloadCurrentModule();
  } else {
    location?.reload();
  }
};

export const modalStructure = {
  MODAL: 'MODAL',
  CLOSE_ICON: 'CLOSE_ICON',
  MAIN_BUTTON: 'MAIN_BUTTON',
  TOAST_TEXT: 'TOAST_TEXT',
} as const;

export const bannerStructure = {
  BANNER: 'BANNER',
  BANNER_BUTTON: 'BANNER_BUTTON',
} as const;

export type ModalElement = typeof modalStructure[keyof typeof modalStructure];

export type BannerElement =
  typeof bannerStructure[keyof typeof bannerStructure];

export type TrackType = '$click' | '$show';

interface MembershipProps {
  pageType: PAGE_TYPE;
  scene: SCENE_TYPE;
  children?: React.ReactNode | string;
  plugComp?: JSX.Element | null;
  sceneType?: ISceneType;

  bannerTrackCallback?: (params: {
    element: BannerElement;
    trackType: TrackType;
    repayShowContentVo?: GetMembershipEntryInfoResponse['data']['repayShowContentVo'];
    [praName: string]: any;
  }) => void;

  memberPopupTrackCallback?: (params: {
    element: ModalElement;
    trackType: TrackType;
    [praName: string]: any;
  }) => void;

  triggerRefreshData?: boolean;
}

export type EntryInfo = GetMembershipEntryInfoResponse['data'] | null;

const Membership = (props: MembershipProps): JSX.Element | null => {
  const {
    pageType = pageTypes.BILL_PAGE,
    scene = sceneTypes.VIP_REPAY_TYING_SCENE,
    children,
    bannerTrackCallback,
    memberPopupTrackCallback,
    plugComp = null,
    triggerRefreshData, // 触发刷新数据，阻止reload
    sceneType,
  } = props;

  const [entryInfo, setEntryInfo] = useState<EntryInfo>(null);
  const [membershipModalKey, setMembershipModalKey] = useState(0);

  // 协议相关状态
  const [agreed, setAgreed] = useState(false);
  const [showProtocolGuide, setShowProtocolGuide] = useState(false);

  const { entry = false, repayShowContentVo } = entryInfo || {};
  const {
    buttonText,
    bannerDeputyText,
    bannerText,
    backgroundImageUrl,
    buttonUrl = '',
    protocolDesc,
  } = repayShowContentVo || {};

  // 当协议文案变化时重置勾选状态
  useEffect(() => {
    setAgreed(false);
  }, [protocolDesc]);

  const initBannerData = (params: {
    reqPageType: string;
    reqScene: string;
  }) => {
    const { reqPageType, reqScene } = params || {};

    getMembershipEntryInfo({
      pageType: reqPageType,
      scene: reqScene,
    })
      .then((res) => {
        setEntryInfo(res.data);
      })
      .catch(() => {
        setEntryInfo(null);
        setMembershipModalKey(0);
      });
  };

  useEffect(() => {
    if (pageType && scene) {
      initBannerData({ reqPageType: pageType, reqScene: scene });
    }
  }, [pageType, scene]);

  useEffect(() => {
    if (entry && bannerTrackCallback) {
      bannerTrackCallback({
        element: 'BANNER_BUTTON',
        trackType: '$show',
      });

      bannerTrackCallback({
        element: 'BANNER',
        trackType: '$show',
        repayShowContentVo,
      });
    }
  }, [entry, bannerTrackCallback, repayShowContentVo]);

  // 执行 banner 原有点击逻辑（跳转 or 弹窗）
  const executeBannerAction = useMemoizedFn(() => {
    const isOpenMemberPopup = [MEMBER_POPUP_LINK].includes(buttonUrl);

    bannerTrackCallback?.({
      element: 'BANNER_BUTTON',
      trackType: '$click',
      repayShowContentVo,
    });

    if (isOpenMemberPopup) {
      setMembershipModalKey((prev) => prev + 1);
    } else {
      buttonUrl &&
        openUrlWithPageVisible({
          url: buttonUrl,
          callback: () =>
            initBannerData({ reqPageType: pageType, reqScene: scene }),
        });
    }
  });

  // banner 点击：有协议且未勾选时先弹引导弹窗
  const handleBannerClick = useMemoizedFn(() => {
    if (protocolDesc && !agreed) {
      setShowProtocolGuide(true);
      return;
    }
    executeBannerAction();
  });

  // 协议引导弹窗主按钮（同意并继续）
  const handleProtocolGuideConfirm = useMemoizedFn(() => {
    setAgreed(true);
    setShowProtocolGuide(false);
    executeBannerAction();
  });

  // 协议引导弹窗关闭按钮
  const handleProtocolGuideClose = useMemoizedFn(() => {
    setShowProtocolGuide(false);
  });

  // 协议条点击切换勾选状态
  const handleProtocolToggle = useMemoizedFn(() => {
    setAgreed((prev) => !prev);
  });

  const renderMembershipBanner = () => {
    const backgroundStyle = backgroundImageUrl
      ? {
          backgroundImage: `url(${backgroundImageUrl})`,
          backgroundSize: 'cover',
          backgroundPosition: 'top',
          backgroundRepeat: 'no-repeat',
        }
      : {};

    return (
      <>
        {/* Banner + 协议条容器（用于叠压效果） */}
        <div className={styles.bannerWrapper}>
          {/* Banner 主卡片 */}
          <div
            onClick={handleBannerClick}
            className={`${styles.membershipSlot}${
              protocolDesc ? ` ${styles.withProtocol}` : ''
            }`}
            style={backgroundStyle}
          >
            {/* 第一行：主文案 + 按钮 */}
            <div className={styles.topRow}>
              <div
                className={styles.mainText}
                dangerouslySetInnerHTML={{
                  __html: formatRichText(bannerDeputyText || ''),
                }}
              />
              <div
                className={styles.btn}
                dangerouslySetInnerHTML={{
                  __html: formatRichText(buttonText || ''),
                }}
              />
            </div>
            {/* 第二行：副文案（在按钮下方） */}
            {Boolean(bannerText) && (
              <div
                className={styles.descText}
                dangerouslySetInnerHTML={{
                  __html: formatRichText(bannerText || ''),
                }}
              />
            )}
          </div>

          {/* 协议条（仅在有协议文案时显示） */}
          {Boolean(protocolDesc) && (
            <div
              className={styles.protocolStrip}
              onClick={handleProtocolToggle}
            >
              <img
                src={agreed ? selectedIcon : unselectedIcon}
                alt="checkbox"
                className={styles.protocolCheckbox}
              />
              <span className={styles.protocolCheckboxPlaceholder} />
              <span
                className={styles.protocolText}
                dangerouslySetInnerHTML={{
                  __html: formatRichText(protocolDesc || ''),
                }}
              />
            </div>
          )}
        </div>

        {/* 协议引导弹窗 */}
        <ProtocolGuideModal
          visible={showProtocolGuide}
          onClose={handleProtocolGuideClose}
          onConfirm={handleProtocolGuideConfirm}
          protocolDesc={protocolDesc}
        />
      </>
    );
  };

  const renderMembershipModal = () => {
    const { token } = entryInfo || {};

    const handlePaySuccess = (...args: unknown[]) => {
      console.log('success callback:', args);
      const { productClass = '' } = args[1] || {};
      // 不展示栏位，清除所有数据
      setEntryInfo(null);
      setMembershipModalKey(0);

      const insure = ['INSURE'].includes(productClass);
      Toast.info(`${insure ? '权益卡' : '会员'}已开通成功`);
      // 埋点
      memberPopupTrackCallback?.({
        element: modalStructure.TOAST_TEXT,
        trackType: '$show',
        text: `${insure ? '权益卡' : '会员'}已开通成功`,
      });
      // 重新请求搭售
      initBannerData({ reqPageType: pageType, reqScene: scene });
    };

    const handlePayFail = (...args: unknown[]) => {
      console.log('fail callback:', args);
      // TEST
      // reloadPage();
    };

    const handlePayProcess = (...args: unknown[]) => {
      console.log('process callback:', args);
      if (triggerRefreshData) {
        // 此参数为true  不触发reload 触发数据刷新
        initBannerData({ reqPageType: pageType, reqScene: scene });
        return;
      }
      reloadPage();
    };

    const createOrderExtraParams = {
      sceneType,
    };

    return membershipModalKey ? (
      <Member
        key={membershipModalKey}
        is2x
        token={token}
        paySuccessCallback={handlePaySuccess}
        payFailCallback={handlePayFail}
        payProcessCallback={handlePayProcess}
        openSource={scene}
        trackHandle={memberPopupTrackCallback}
        createOrderExtraParams={createOrderExtraParams}
      />
    ) : null;
  };

  return entry && Boolean(repayShowContentVo) ? (
    <>
      {renderMembershipBanner()}
      {renderMembershipModal()}
      {children}
    </>
  ) : (
    plugComp
  );
};

export default Membership;
