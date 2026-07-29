import { Loading } from '@shuhecomp/polyfill-js';
import device from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import React, { useEffect, useState } from 'react';

import ComponentTrack from '@/lib/component-track/componentTrack';

import { ModalSettle, ModalTip } from '../../../repayment/components';
import { submitRepayAudit } from '../../../repayment/services';

const { onComponentTrack } = ComponentTrack;
const checkBinding = (e, callback) => {
  const bindingId = window.localStorage.getItem('repayment-binding-id');
  if (e?.status === 422 && (e?.code === 1006 || e?.code === 1007)) {
    if (device.weWebview || device.taroIframe) {
      ShuheAPI.onReady(ShuheAPI.goLogin);
    } else if (bindingId) {
      // 有bindingId表明在微信公众号环境下
      ShuheAPI.openUrl(
        `${window.location.origin}/loanweb/binding/${bindingId}${location.search}`,
      );
    }
  } else {
    callback && callback();
  }
};

const EarlySettleDialog = (props) => {
  const { earlyRepayData, setEarlyRepayData } = props;

  const [settleVisible, setSettleVisible] = useState(false);
  const [modalConfig, setModalConfig] = useState({});
  const [tipVisible, setTipVisible] = useState(false);

  useEffect(() => {
    if (!tipVisible && !settleVisible) {
      setEarlyRepayData(null);
      // console.log('debug-xxxclear');
    }
  }, [tipVisible, settleVisible, setEarlyRepayData]);

  const handleErrorTip = (content) => {
    const config = {
      content,
      buttons: [
        {
          name: '我知道了',
          onClick: () => {
            onComponentTrack('click_main_btn', { bizKey: 'repayment' });
            // bizTrack(`${pageName}_提交还款_拦截弹窗_我知道了_曝光`, {
            //   reason: content,
            // });
            setTipVisible(false);
          },
        },
      ],
    };
    // bizTrack(`${pageName}_提交还款_拦截弹窗_曝光`, { reason: content });
    setModalConfig(config);
    setTipVisible(true);
  };
  const handleEarlySettle = (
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
        Loading.show('加载中');
        submitRepayAudit({ earlySettleOrderNoList, productType })
          .then((resp) => {
            Loading.hide();
            handleEarlySettle(resp.data, productType);
          })
          .catch((e) => {
            Loading.hide();
            checkBinding(e, () => {
              setSettleVisible(false);
              handleErrorTip(e?.message);
            });
          });
      } else {
        onComponentTrack('click_secondary_btn', { bizKey: 'repayment' });
        setSettleVisible(false);
      }
      // bizTrack(`${pageName}_确认还款_提前结清拦截弹窗_${title}_${name}_点击`);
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
    // bizTrack(`${pageName}_确认还款_提前结清拦截弹窗_${title}_曝光`);
    setSettleVisible(true);
    setModalConfig(config);
  };

  useEffect(() => {
    const { data: orgData, productType: orgProductType } = earlyRepayData || {};
    if (earlyRepayData && orgData && orgProductType) {
      handleEarlySettle(orgData, orgProductType);
    }
  }, [earlyRepayData]);

  return (
    <>
      <ModalSettle visible={settleVisible} {...modalConfig} />
      <ModalTip visible={tipVisible} {...modalConfig} />
    </>
  );
};

export default EarlySettleDialog;
