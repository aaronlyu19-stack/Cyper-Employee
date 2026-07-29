import React, { useContext } from 'react';
import BulletinBoard from '@/pages/dcp/dcphome/container/FinancialCard/components/BulletinBoard/index';
import { ExposureHoc } from '@/components';
import { Card, TypeList, FixedBottomButton } from './components';
import Context from '@/pages/dcp/lib/Context';
import { ContextProvider } from '@/pages/dcp/lib/Context';
import './styles.less';

const FinancialCard = ({ dataSource = {}, jumpAndTrack }) => {
  const { LAYOUTS, cardDataSource, popList, updatePopList } = useContext(Context);
  const { topTips, mainCardInfo, middleCardInfo, jumpThirdButton = {} } = cardDataSource || {};
  const { componentOrder } = dataSource;

  const jumpThirdButtonArr = [];
  const { leftButton, rightButton } = jumpThirdButton;
  leftButton && jumpThirdButtonArr.push(leftButton);
  rightButton && jumpThirdButtonArr.push(rightButton);

  return (
    <ContextProvider value={{ LAYOUTS, jumpAndTrack, popList, updatePopList }}>
      <>
        <div id={`financial-card-component-${componentOrder}`} className="financial-card-wrapper" data-exposure-id={componentOrder}>
          {topTips && <BulletinBoard dataSource={topTips} dataAll={cardDataSource} />}
          {mainCardInfo && <Card dataSource={mainCardInfo} />}
          {middleCardInfo && <TypeList dataSource={middleCardInfo} />}
        </div>
        {/* {jumpThirdButtonArr.length > 0 && <FixedBottomButton dataSource={jumpThirdButtonArr} />} */}
      </>
    </ContextProvider>
  );
};

export default ExposureHoc(FinancialCard);
