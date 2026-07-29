import { useMemoizedFn } from '@shuhecomp/hooks';
import { Dialog } from '@shuhecomp/mobile-plus';
import clsx from 'clsx';
import { useMemo, useState } from 'react';

import { ProtocolGuideModal } from '@/components/ProtocolGuideModal';
import { useLockBodyScroll } from '@/hooks/useLockBodyScroll';
import { openUrlWithPageVisible } from '@/utils/openUrlWithPageVisible';

import { ModalContent } from './components/ModalContent';
import { ModalFooter } from './components/ModalFooter';
import { ModalHeader } from './components/ModalHeader';
import { ButtonLayoutType } from './constants';
import { useAutoCountdown } from './hooks/useAutoCountDown';
import { useTracking } from './hooks/useTracking';
import styles from './index.less';
import { elementTypes, trackTypes } from './track';
import { IButtonConfig, InsuranceAddOnModalProps } from './types';
import {
  getButtonLayoutType,
  getCountdownBadgeText,
  getCountdownSuffixText,
  shouldEnableCountdown,
} from './utils';

/**
 * 保险搭售弹窗组件
 * 负责展示保险搭售相关的营销内容和操作按钮
 */
export const InsuranceAddOnModal = ({
  visible = true,
  onClose,
  dataSource,
  trackFn,
  onPageVisible,
}: InsuranceAddOnModalProps) => {
  const {
    winTitleText,
    winMarketingImageUrl,
    winProtocolDesc,
    winCloseButtonType,
    winButtonText,
    winButtonJumpUrl,
    winButtonImageUrl,
    winCloseButtonText,
    winCloseButtonImageUrl,
    countdownType,
    countdownText,
    countdownSeconds,
    countdownEnabled,
  } = dataSource || {};

  // 获取按钮布局类型
  const buttonLayout = getButtonLayoutType(winCloseButtonType);

  // 判断是否显示关闭图标
  const showCloseIcon = buttonLayout === ButtonLayoutType.YSGB;

  // 判断是否启用倒计时
  const enableCountdown = shouldEnableCountdown(
    countdownEnabled,
    winCloseButtonType,
    visible,
  );

  // 协议勾选状态
  const [agreed, setAgreed] = useState(false);

  // 协议引导弹窗显示状态
  const [showProtocolGuide, setShowProtocolGuide] = useState(false);

  // 执行实际的提交逻辑
  const executeSubmit = useMemoizedFn(
    ({ auto = false }: { auto?: boolean } = {}) => {
      if (winButtonJumpUrl) {
        openUrlWithPageVisible({
          url: winButtonJumpUrl,
          callback: onPageVisible,
        });
      }
      onClose?.();
      stopCountDown();
      trackFn?.({
        element: elementTypes.MAIN_BUTTON,
        trackType: trackTypes.CLICK,
        modalData: dataSource,
        extraData: {
          auto,
        },
      });
    },
  );

  // 提交按钮点击处理
  const handleSubmit = useMemoizedFn(
    ({ auto = false }: { auto?: boolean } = {}) => {
      // 如果有协议且未勾选，显示协议引导弹窗
      if (winProtocolDesc && !agreed) {
        setShowProtocolGuide(true);
        return;
      }

      // 否则直接执行提交逻辑
      executeSubmit({ auto });
    },
  );

  // 关闭按钮点击处理
  const handleClose = useMemoizedFn(() => {
    onClose?.();
    stopCountDown();

    const isCloseButton = buttonLayout === ButtonLayoutType.YSGB;

    trackFn?.({
      element: isCloseButton
        ? elementTypes.CLOSE_BUTTON
        : elementTypes.SUB_BUTTON,
      trackType: trackTypes.CLICK,
      modalData: dataSource,
    });
  });

  // 倒计时 Hook
  const { remainingSeconds, isCountingDown, stopCountDown } = useAutoCountdown({
    enabled: enableCountdown,
    countdownSeconds,
    onCountdownEnd: () => handleSubmit({ auto: true }),
  });

  // 计算按钮后缀文案(倒计时显示在按钮内部)
  const buttonSuffixText = getCountdownSuffixText(
    countdownType,
    isCountingDown,
    remainingSeconds,
  );

  // 计算角标文案(倒计时显示在角标)
  const cornerMarkText = getCountdownBadgeText(
    countdownType,
    isCountingDown,
    remainingSeconds,
    countdownText,
  );

  // 提交按钮配置
  const submitButtonConfig: IButtonConfig = useMemo(
    () => ({
      text: winButtonText,
      imageUrl: winButtonImageUrl,
      onClick: () => handleSubmit({ auto: false }),
      cornerMark: cornerMarkText,
      suffixText: buttonSuffixText,
    }),
    [
      winButtonText,
      winButtonImageUrl,
      cornerMarkText,
      buttonSuffixText,
      handleSubmit,
    ],
  );

  // 取消按钮配置
  const cancelButtonConfig: IButtonConfig | undefined = useMemo(() => {
    // YSGB 布局没有取消按钮
    if (buttonLayout === ButtonLayoutType.YSGB) {
      return undefined;
    }

    return {
      text: winCloseButtonText,
      imageUrl: winCloseButtonImageUrl,
      onClick: handleClose,
    };
  }, [buttonLayout, winCloseButtonText, winCloseButtonImageUrl, handleClose]);

  useTracking({
    visible,
    dataSource,
    buttonLayout,
    trackFn,
  });

  // 锁定/解锁页面滚动，防止滚动穿透
  useLockBodyScroll(visible);

  // 协议引导弹窗确认处理
  const handleProtocolGuideConfirm = useMemoizedFn(() => {
    // 勾选协议
    setAgreed(true);
    // 关闭协议引导弹窗
    setShowProtocolGuide(false);
    // 执行实际的提交逻辑
    executeSubmit({ auto: false });
  });

  // 协议引导弹窗关闭处理
  const handleProtocolGuideClose = useMemoizedFn(() => {
    setShowProtocolGuide(false);
  });

  return (
    <>
      <Dialog
        visible={visible}
        destroyOnClose
        dialogClassName={clsx(styles.modalContainer)}
        dialogWrapClassName={clsx(styles.modalWrap)}
        dialogBodyClassName={clsx(styles.modalBody)}
        dialogAnimation="bottom-slide"
        headerNode={
          <ModalHeader
            title={winTitleText}
            showCloseIcon={showCloseIcon}
            onClose={handleClose}
          />
        }
        footerNode={
          <ModalFooter
            layout={buttonLayout}
            submitButton={submitButtonConfig}
            cancelButton={cancelButtonConfig}
            protocolDesc={winProtocolDesc}
            agreed={agreed}
            onAgreedChange={setAgreed}
          />
        }
        maskAnimation="fade"
      >
        <ModalContent imageUrl={winMarketingImageUrl} />
      </Dialog>

      {/* 协议引导弹窗 */}
      <ProtocolGuideModal
        visible={showProtocolGuide}
        onClose={handleProtocolGuideClose}
        onConfirm={handleProtocolGuideConfirm}
        protocolDesc={winProtocolDesc}
      />
    </>
  );
};
