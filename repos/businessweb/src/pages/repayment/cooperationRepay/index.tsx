/**
 * 提交机构还款页
 * REQ-34389
 *
 * 架构说明：
 * - 使用自定义hooks管理各模块逻辑
 * - 组件化拆分UI模块
 * - 主文件仅负责组装和协调
 */

// 第三方库导入
import { useMemoizedFn } from '@shuhecomp/hooks';
import { useEffect } from 'react';

import { useNavigationBar } from '@/hooks/useNavigationBar';
import { usePageVisibility } from '@/hooks/usePageVisibility';
import type { ISoldCardItem } from '@/pages/repayment/types';
import { composeParams } from '@/utils/composeParams';

// 组件
import { AmountSection } from './components/AmountSection';
import { CardListItem, CardListPopup } from './components/CardListPopup';
import { CardSection } from './components/CardSection';
import { MobileVcodePopup } from './components/MobileVcodePopup';
import { SubmitButton } from './components/SubmitButton';
import { showTip } from './components/TipModal';
// 自定义Hooks
import { useAmountInput } from './hooks/useAmountInput';
import { useCardListRefresh } from './hooks/useCardListRefresh';
import { useCardSelection } from './hooks/useCardSelection';
import { useCooperationRepayInit } from './hooks/useCooperationRepayInit';
import { useRepaySubmit } from './hooks/useRepaySubmit';
// 样式
import styles from './index.less';
// 埋点
import { usePageTrack } from './track/v1';
import { maskMobile } from './utils';

/**
 * 提交机构还款页组件
 * 负责协调各模块逻辑，组装UI
 */
export const CooperationRepayPage = () => {
  // URL参数解析：使用 composeParams 从上一个页面取参
  const allParams = composeParams();
  const { stageOrderNo = '', maxRepayAmount: maxRepayAmountStr = '' } =
    allParams;
  const maxRepayAmountFromParam = maxRepayAmountStr
    ? Number(maxRepayAmountStr)
    : undefined;

  // 埋点
  const { trackSubmitClick } = usePageTrack();

  // 设置导航栏标题，不显示客服入口
  const { updateNav } = useNavigationBar();
  useEffect(() => {
    updateNav({
      navTitle: '提交机构还款',
      showCustomerService: false,
    });
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  // 页面初始化Hook
  const {
    loading,
    initError,
    initData,
    cardList,
    selectedCard,
    repayAmount,
    setCardList,
    setSelectedCard,
    setRepayAmount,
  } = useCooperationRepayInit({
    stageOrderNo,
    maxRepayAmount: maxRepayAmountFromParam,
  });

  // 金额输入Hook
  const { amountValid, handleAmountChange } = useAmountInput();

  // 银行卡列表刷新Hook
  const { refreshCardList } = useCardListRefresh({
    stageOrderNo,
    setCardList,
    setSelectedCard,
  });

  // 银行卡选择Hook
  const {
    cardPopupVisible,
    setCardPopupVisible,
    handleSelectCard,
    handleAddCard,
  } = useCardSelection();

  // 还款提交Hook
  const { submitting, validateBeforeSubmit, onConfirmRepay, vcodeFlow } =
    useRepaySubmit({
      stageOrderNo,
    });

  // 页面可见性监听Hook（绑卡返回时刷新卡列表）
  //
  const { onVisibilityChange } = usePageVisibility();

  useEffect(() => {
    onVisibilityChange((pageVisible) => {
      if (pageVisible) {
        // 页面可见时刷新卡列表，有还款金额时按金额刷新，无还款金额时按首次进入逻辑刷新。
        const hasRepayAmount = repayAmount && repayAmount > 0;
        refreshCardList(
          hasRepayAmount ? repayAmount : undefined,
          hasRepayAmount ? selectedCard : null,
        );
      }
    });

    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [repayAmount, selectedCard]);

  // 事件处理函数
  /**
   * 金额变化处理
   */
  const onAmountChange = useMemoizedFn((value: number | null) => {
    handleAmountChange(value, initData.maxRepayAmount, setRepayAmount);
  });

  /**
   * 金额失焦处理：重新获取银行卡列表，按新金额刷新可用状态
   */
  const onAmountBlur = useMemoizedFn(async (amount: number | null) => {
    if (!amount || amount <= 0) return;

    try {
      await refreshCardList(amount, selectedCard);
    } catch (error) {
      console.warn('刷新银行卡列表失败:', error);
    }
  });

  /**
   * 选择银行卡：弹窗内切卡不调接口，弹窗里的卡列表已按当前金额校验过限额
   */
  const onSelectCard = useMemoizedFn((card: ISoldCardItem) => {
    handleSelectCard(card, setSelectedCard);
  });

  /**
   * 点击确认还款
   */
  const onSubmit = useMemoizedFn(async () => {
    if (
      !validateBeforeSubmit(
        amountValid,
        repayAmount,
        initData.maxRepayAmount,
        selectedCard,
        initData.minRepayAmount,
      )
    ) {
      return;
    }

    // 提交还款按钮埋点：字段对齐 REQ-34684 PRD
    trackSubmitClick({
      uid: allParams.uid || '',
      time: Date.now(),
      orderNo: stageOrderNo,
      bizCode: initData.soldToCode,
      repayAmount,
    });

    // validateBeforeSubmit 已校验 selectedCard 非空且可用，此处断言安全
    await onConfirmRepay(initData, repayAmount, selectedCard!);
  });

  /**
   * 关闭银行卡选择弹窗
   */
  const onCardPopupCancel = useMemoizedFn(() => {
    setCardPopupVisible(false);
  });

  /**
   * 渲染银行卡列表项
   */
  const renderCardItem = (card: ISoldCardItem) => {
    return (
      <CardListItem
        key={card.cardId}
        card={card}
        isSelected={selectedCard?.cardId === card.cardId}
        onSelect={onSelectCard}
        onTipClick={showTip}
      />
    );
  };

  // Loading状态 & 错误状态
  if (loading || initError) {
    return null;
  }

  return (
    <div className={styles.cooperationRepayPage}>
      {/* 金额输入区域 */}
      <AmountSection
        repayAmount={repayAmount}
        maxAmount={initData.maxRepayAmount}
        minAmount={initData.minRepayAmount}
        initialActive={initData.inputActivated}
        onAmountChange={onAmountChange}
        onBlur={onAmountBlur}
      />

      {/* 银行卡区域 */}
      <CardSection
        selectedCard={selectedCard}
        onCardClick={() => setCardPopupVisible(true)}
        onTipClick={showTip}
      />

      {/* 提交按钮 */}
      <SubmitButton
        text="确认还款"
        loading={submitting}
        onClick={onSubmit}
        tips={initData.repayAmountTip}
      />

      {/* 银行卡选择弹窗 */}
      <CardListPopup
        visible={cardPopupVisible}
        onCancel={onCardPopupCancel}
        cardDataSource={cardList}
        getSubCardList={renderCardItem}
        onAddCard={handleAddCard}
      />

      {/* 动码验证弹窗 */}
      <MobileVcodePopup
        visible={vcodeFlow.visible}
        mobile={maskMobile(vcodeFlow.mobile)}
        errorMsg={vcodeFlow.errorMsg}
        countdownText={vcodeFlow.countdownText}
        canResend={vcodeFlow.canResend}
        onCancel={vcodeFlow.handleCancel}
        onConfirm={vcodeFlow.handleConfirm}
        onResend={vcodeFlow.handleResend}
        onVcodeChange={vcodeFlow.handleVcodeChange}
      />
    </div>
  );
};

export default CooperationRepayPage;
