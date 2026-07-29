import './styles.less';

import React, { useContext } from 'react';

import { ExposureHoc } from '@/components';
import Context, { ContextProvider } from '@/pages/dcp/lib/Context';

import {
  BulletinBoard,
  Card,
  RepayStatusTips,
  Tips,
  TypeList,
} from './components';

const FinancialCard = ({ dataSource = {}, jumpAndTrack }) => {
  const { LAYOUTS, cardDataSource, popList, updatePopList } =
    useContext(Context);
  const {
    topTips,
    mainCardInfo,
    middleCardInfo,
    dcpBillPendingRepayInfo,
    accountLimitExplain,
    // openAccountBankExplain,
  } = cardDataSource || {};
  const { overpayInfo } = mainCardInfo || {};
  const { overpaymentTips } = overpayInfo || {};

  const { componentOrder } = dataSource;

  return (
    <ContextProvider value={{ LAYOUTS, jumpAndTrack, popList, updatePopList }}>
      <>
        <div
          id={`financial-card-component-${componentOrder}`}
          className="financial-card-wrapper"
          data-exposure-id={componentOrder}
        >
          {topTips && (
            <BulletinBoard dataSource={topTips} dataAll={cardDataSource} />
          )}
          {mainCardInfo && (
            <Card
              dataSource={{
                accountLimitExplain,
                // openAccountBankExplain,
                ...mainCardInfo,
              }}
            />
          )}
          {middleCardInfo && <TypeList dataSource={middleCardInfo} />}
          {dcpBillPendingRepayInfo && (
            <RepayStatusTips dataSource={dcpBillPendingRepayInfo} />
          )}
          {overpaymentTips && <Tips dataSource={overpayInfo} />}
        </div>
      </>
    </ContextProvider>
  );
};

export default ExposureHoc(FinancialCard);
