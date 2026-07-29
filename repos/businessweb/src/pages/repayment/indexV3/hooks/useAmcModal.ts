import { useCallback, useEffect, useRef, useState } from 'react';

interface IAmcPopupInfo {
  title: string;
  subTitle: string;
  content: {
    title: string;
    description: string;
    amount: string;
  };
  submitData: {
    repaymentList: Array<{
      stageNo: number;
      orderNo: string;
      pendingNo: string;
    }>;
    totalAmount: number;
  };
  positiveInfo: {
    text: string;
  };
}

type IGetAmcRepayParams = (amcPopupInfo: IAmcPopupInfo) => {
  isOverdueStage: boolean;
  clickStage: {
    stageNo?: number;
    orderNo?: string;
    pendingNo?: string;
    repayAmt?: number;
  };
  overdueStageList: any[];
};

const getAmcRepayParams: IGetAmcRepayParams = (amcPopupInfo) => {
  const { submitData } = amcPopupInfo || {};
  const { repaymentList, totalAmount } = submitData || {};
  if (!repaymentList?.length)
    return {
      isOverdueStage: false,
      clickStage: {},
      overdueStageList: [],
    };
  const stageInfo = repaymentList[0];
  return {
    isOverdueStage: false,
    clickStage: {
      ...stageInfo,
      repayAmt: totalAmount || 0,
    },
    overdueStageList: [],
  };
};

const useAmcModal = ({
  matchVisibleViewData,
  onRepayBtn,
  setActiveTab,
}: {
  matchVisibleViewData: () => any;
  onRepayBtn?: (repayStageData: {
    isOverdueStage: boolean;
    clickStage: Object; // 选择的分期
    overdueStageList: any[]; // 逾期列表
  }) => void;
  setActiveTab?: (tabName: string) => void;
}) => {
  // AMC还款拦截弹窗
  const [amcRepayModalVisible, setAmcRepayModalVisible] = useState(false);
  const [amcRepayModalConfig, setAmcRepayModalConfig] = useState({});
  const amcRepayModalHasShown = useRef(false);

  const onCancel = useCallback((callback) => {
    setAmcRepayModalVisible(false);
    callback?.();
  }, []);

  const onConfirm = useCallback((callback) => {
    setAmcRepayModalVisible(false);
    callback?.();
  }, []);

  // 唤起amc费用智能还款提示弹窗
  const showAmcRepayModal = useCallback(
    ({
      visible,
      config,
    }: {
      visible: boolean;
      config: {
        amcPopupInfo: IAmcPopupInfo;
      };
    }) => {
      // 当前已有弹窗展示时，忽略该次弹窗展示逻辑
      if (amcRepayModalVisible) {
        return;
      }
      if (
        !config?.amcPopupInfo ||
        Object.keys(config?.amcPopupInfo).length === 0
      ) {
        return;
      }
      setAmcRepayModalVisible(visible);
      setAmcRepayModalConfig({
        ...config,
        onCancel: () => {
          onCancel(() => {});
        },
        onConfirm: () => {
          onConfirm(() => {
            onRepayBtn?.(getAmcRepayParams(config?.amcPopupInfo));
          });
        },
      });
    },
    [amcRepayModalVisible, onCancel, onConfirm, onRepayBtn],
  );

  useEffect(() => {
    // 触发amc费用智能还款提示弹窗
    if (amcRepayModalVisible) {
      return;
    }
    const dataSource = matchVisibleViewData() || {};
    const { amcPopupInfo = {} } = dataSource;
    const needShowAmcPopup =
      !amcRepayModalHasShown.current && Object.keys(amcPopupInfo).length;
    if (needShowAmcPopup) {
      setAmcRepayModalConfig({
        amcPopupInfo,
        onCancel: () => {
          onCancel(() => {
            setActiveTab?.('amcBill');
          });
        },
        onConfirm: () => {
          onConfirm(() => {
            onRepayBtn?.(getAmcRepayParams(amcPopupInfo));
          });
        },
      });
      setAmcRepayModalVisible(true);
      amcRepayModalHasShown.current = true;
    }
  }, [
    matchVisibleViewData,
    onCancel,
    onConfirm,
    onRepayBtn,
    setActiveTab,
    amcRepayModalVisible,
  ]);

  return { showAmcRepayModal, amcRepayModalVisible, amcRepayModalConfig };
};

export { useAmcModal };
