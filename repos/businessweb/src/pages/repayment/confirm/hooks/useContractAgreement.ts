import { useMemo, useState } from 'react';

import { TYPE_MAP } from '../constants';
import type { RepayTool, RepayTypeContractInfo } from './types';

interface UseContractAgreementOptions {
  payWayList: RepayTool[];
  repayWay: string | undefined;
}

/**
 * 协议勾选管理 Hook
 * 根据当前选中的支付方式，判断是否需要展示协议并管理勾选状态
 */
export const useContractAgreement = ({
  payWayList,
  repayWay,
}: UseContractAgreementOptions) => {
  const [agreeContract, setAgreeContract] = useState(false);

  const needShowContract: RepayTypeContractInfo | false = useMemo(() => {
    setAgreeContract(false);
    const currentPayWay = payWayList?.find((itm) => {
      return itm?.type === TYPE_MAP?.[repayWay!];
    });

    if (currentPayWay) {
      const { repayTypeContractInfo } = currentPayWay;
      if (
        repayTypeContractInfo &&
        Object.keys(repayTypeContractInfo)?.length > 0
      ) {
        return repayTypeContractInfo;
      }
      return false;
    }
    return false;
  }, [payWayList, repayWay]);

  const onAgreeContractChange = () => {
    setAgreeContract(!agreeContract);
  };

  return {
    agreeContract,
    needShowContract,
    onAgreeContractChange,
  };
};
