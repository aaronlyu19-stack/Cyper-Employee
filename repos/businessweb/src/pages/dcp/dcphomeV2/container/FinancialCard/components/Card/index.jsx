import './styles.less';

import { Loading, Toast } from '@shuhecomp/polyfill-js';
import ShuheAPI from '@shuhejs/shuheapi';
import React, { useRef, useState } from 'react';

import { TipsModal } from '@/components';
import { EVENT_TYPE } from '@/constant';
import { copy, useTrack } from '@/utils';

import { EVENT_KEY_V2 } from '../../../../constants';
import { sendVcode } from '../../../../services';
import BankInfoModal from '../BankInfoModal';
import CopyModal from '../CopyModal';
import { moreInfoIcon, rightArrowV2 } from '../imgs';
import VcodeModal from '../VcodeModal';

const PAGE_NAME = '还享花主页';

function Card({ dataSource = {} }) {
  const cardWrapperCls = 'cardWrapper';
  const vcodeScene = 'DCP_COPY_CARDNO';

  const track = useTrack(PAGE_NAME);

  const {
    availableStr = '',
    // cardNo = '',
    encryptionCardNo = '',
    totalLimitStr,
    bankInfo,
    accountLimitExplain,
    // openAccountBankExplain,
    guideButtonUrl = '',
    guideButtonName = '',
    dcpServeExplain = {},
  } = dataSource;
  const { bankLogoUrl = '', bankName = '' } = bankInfo || {};
  const availableArr = availableStr.split('.');
  const encryptedCardNo = `**** ${encryptionCardNo?.slice?.(-4)}`;

  const [vcodeModalVisible, setVcodeModalVisible] = useState(false);
  const vcodeModalConfig = useRef({});

  const [copyCardNoModalVisible, setCopyCardNoModalVisible] = useState(false);
  const copyCardNoModalConfig = useRef({});

  const [tipsModalVisible, setTipsModalVisible] = useState(false);
  const tipsModalConfig = useRef({});

  const [bankInfoModalVisible, setBankInfoModalVisible] = useState(false);
  const bankInfoModalConfig = useRef({});

  const generateVcodeModalConfig = ({
    title = '',
    sendVcodeScene = '',
    position = '',
    desc = '',
    dataSource: data = {},
    onClose = () => {},
    handleGetCardNo = () => {},
    isStartCountDown = true,
  }) => ({
    title,
    sendVcodeScene,
    position,
    desc,
    dataSource: data,
    onClose,
    handleGetCardNo,
    isStartCountDown,
  });

  const generateCopyCardNoModalConfig = ({
    content = '',
    cancel = () => {},
    ok = () => {},
  }) => ({
    content,
    cancel,
    ok,
    position: 'center',
  });

  const generateTipsModalConfig = ({ title, content, btns }) => ({
    title,
    content,
    btns: btns || [],
    position: 'center',
  });

  const generateBankInfoModalConfig = ({
    title,
    serveTips,
    capitalSource,
    accountProvider,
    onClose,
  }) => ({
    title,
    serveTips,
    capitalSource,
    accountProvider,
    onClose,
    position: 'bottom',
  });

  const renderTopArea = () => {
    const cardTopAreaCls = 'cardTopArea';

    const handleCheckCardNoClick = () => {
      track({
        eventKey: EVENT_KEY_V2.CARD_DEBIT_CLICK,
        eventType: EVENT_TYPE.CLICK.val,
        behaviorName: '查看卡号_元素点击',
      });

      const sendVcodeSuccess = (resp) => {
        const { data } = resp || {};
        const { mobile = '', seqNo = '' } = data || {};

        const desc = `已发送验证码至 ${mobile.replace(
          /^(.{3})(?:\d+)(.{4})$/,
          '$1****$2',
        )}`;

        vcodeModalConfig.current = generateVcodeModalConfig({
          title: '短信验证',
          sendVcodeScene: vcodeScene,
          position: 'bottom',
          desc,
          dataSource: { mobile, seqNo },
          onClose: () => setVcodeModalVisible(false),
          handleGetCardNo: (value) => {
            copyCardNoModalConfig.current = generateCopyCardNoModalConfig({
              content: value,
              ok: () => {
                setCopyCardNoModalVisible(false);
                copy(value, '复制成功');
              },
              cancel: () => setCopyCardNoModalVisible(false),
            });
            setVcodeModalVisible(false);
            setCopyCardNoModalVisible(true);
          },
        });

        setVcodeModalVisible(true);
      };

      const sendVcodeFail = (err) => {
        Toast.info(err?.message || '系统繁忙，请重试', '', 1000);
      };

      Loading.show();
      sendVcode({
        sence: vcodeScene,
      })
        .then(sendVcodeSuccess, sendVcodeFail)
        .finally(Loading.hide);
    };

    const handleMoreBankInfoClick = () => {
      track({
        eventKey: EVENT_KEY_V2.CARD_FUNDER_CLICK,
        eventType: EVENT_TYPE.CLICK.val,
        behaviorName: '资方说明_元素点击',
      });
      const {
        dcpServeTips = '',
        dcpCapitalSource = [],
        dcpAccountProvider = [],
      } = dcpServeExplain;
      bankInfoModalConfig.current = generateBankInfoModalConfig({
        title: '还享花服务说明',
        onClose: () => setBankInfoModalVisible(false),
        accountProvider: dcpAccountProvider,
        capitalSource: dcpCapitalSource,
        serveTips: dcpServeTips,
      });

      setBankInfoModalVisible(true);
    };

    return (
      <div className={cardTopAreaCls}>
        <div className={`${cardTopAreaCls}-left`}>
          <img
            className={`${cardTopAreaCls}-left__bankLogo`}
            src={bankLogoUrl}
            alt="#"
          />
          <div className={`${cardTopAreaCls}-left__bankName`}>{bankName}</div>

          <img
            className={`${cardTopAreaCls}-left__infoIcon`}
            src={rightArrowV2}
            alt="#"
            onClick={handleMoreBankInfoClick}
          />
        </div>
        <div className={`${cardTopAreaCls}-right`}>
          {encryptionCardNo && (
            <>
              <div
                className={`${cardTopAreaCls}-right__cardNumber`}
                dangerouslySetInnerHTML={{ __html: encryptedCardNo }}
              />
              <div
                className={`${cardTopAreaCls}-right__viewText`}
                onClick={handleCheckCardNoClick}
              >
                查看卡号
              </div>
            </>
          )}
        </div>
      </div>
    );
  };

  const renderCenterArea = () => {
    const cardContentAreaCls = 'cardContentArea';

    const handleMoreQuotaInfoClick = () => {
      track({
        eventKey: EVENT_KEY_V2.CARD_QUOTA_CLICK,
        eventType: EVENT_TYPE.CLICK.val,
        behaviorName: '额度说明_元素点击',
      });

      tipsModalConfig.current = generateTipsModalConfig({
        content: accountLimitExplain,
        btns: [
          {
            text: '我知道了',
            onClick: () => {
              setTipsModalVisible(false);
            },
          },
        ],
      });
      accountLimitExplain && setTipsModalVisible(true);
    };

    const handleGuideButtonClick = () => {
      console.log('guideButtonUrl: ', guideButtonUrl);
      track({
        eventKey: EVENT_KEY_V2.CARD_BUTTON_CLICK,
        eventType: EVENT_TYPE.CLICK.val,
        behaviorName: `主卡片按钮_${guideButtonName}_元素点击`,
      });
      if (guideButtonUrl) {
        ShuheAPI.openUrl(guideButtonUrl);
      }
    };

    return (
      <div className={cardContentAreaCls}>
        <div className={`${cardContentAreaCls}-left`}>
          <div className={`${cardContentAreaCls}-left__title`}>
            <div className={`${cardContentAreaCls}-left__title__text`}>
              可用额度(元)
            </div>
            <img
              className={`${cardContentAreaCls}-left__title__icon`}
              src={moreInfoIcon}
              alt="#"
              onClick={handleMoreQuotaInfoClick}
            />
          </div>
          <div className={`${cardContentAreaCls}-left__content`}>
            {availableArr[0]}
            {availableArr.length > 1 && (
              <span className={`${cardContentAreaCls}-left__content__point`}>
                .{availableArr[1]}
              </span>
            )}
          </div>
        </div>
        {guideButtonName && (
          <div
            className={`${cardContentAreaCls}-right__btn`}
            dangerouslySetInnerHTML={{
              __html: guideButtonName,
            }}
            onClick={handleGuideButtonClick}
          />
        )}
      </div>
    );
  };

  const renderBottomArea = () => {
    const cardBottomAreaCls = 'cardBottomArea';

    return (
      <div className={cardBottomAreaCls}>
        <div className={`${cardBottomAreaCls}-mask`} />
        <div
          className={`${cardBottomAreaCls}-text`}
          dangerouslySetInnerHTML={{ __html: totalLimitStr }}
        />
      </div>
    );
  };

  return (
    <>
      <div className={`${cardWrapperCls}`}>
        {renderTopArea()}
        {renderCenterArea()}
        {renderBottomArea()}
      </div>
      {vcodeModalVisible && <VcodeModal {...vcodeModalConfig.current} />}
      {copyCardNoModalVisible && (
        <CopyModal {...copyCardNoModalConfig.current} />
      )}
      {tipsModalVisible && <TipsModal {...tipsModalConfig.current} />}
      {bankInfoModalVisible && (
        <BankInfoModal {...bankInfoModalConfig.current} />
      )}
    </>
  );
}

export default Card;
