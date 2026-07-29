import './style.less';

import PropTypes from 'prop-types';
import React, { useEffect } from 'react';

import { bizTrack } from '../../../util';

const PlanListV2 = (props) => {
  const { dataSource = [], repayPlanDesc = '' } = props;
  const prefixCls = 'repayment-confirm-plan-v2';
  const titleCls = 'repayment-confirm-plan-title-v2';

  const styles = { marginBottom: '0px' };

  useEffect(() => {
    bizTrack('输入还款金额页_变更后还款计划展示_元素曝光', {
      eventType: '$show',
      eventKey: '83acdfd2-af38-4d8d-849f-70199fdad2f2',
    });
  }, []);

  useEffect(() => {
    if (repayPlanDesc) {
      bizTrack('输入还款金额页_变更后还款计划展示话术_元素曝光', {
        eventType: '$show',
        eventKey: '446c626f-cb1c-41d3-af32-bbb7570ddc84',
      });
    }
  }, [repayPlanDesc]);

  return (
    <>
      <div className={titleCls}>还款成功后，还款计划将变更为：</div>
      <div className={prefixCls}>
        {dataSource.map((item, index) => (
          <div
            key={index}
            className={`${prefixCls}-item`}
            style={index === dataSource.length - 1 ? styles : {}}
          >
            <div className={`${prefixCls}-left`}>
              <div className={`${prefixCls}-stage`}>
                <div
                  className={`${prefixCls}-stage-name`}
                >{`第${item.stageNo}期`}</div>
                <div className={`${prefixCls}-stage-date`}>
                  {item.pendingRepayDate}
                </div>
              </div>
              <div className={`${prefixCls}-separator`}>
                <div className={`${prefixCls}-circle`} />
                {index !== dataSource.length - 1 && (
                  <div className={`${prefixCls}-line`} />
                )}
              </div>
            </div>
            <div className={`${prefixCls}-right`}>
              <div className={`${prefixCls}-amount`}>{item.leftAmountStr}</div>
              <div className={`${prefixCls}-particulars`}>
                {item.repayDescription}
              </div>
            </div>
          </div>
        ))}
        {repayPlanDesc && (
          <div className={`${prefixCls}-desc`}>{repayPlanDesc}</div>
        )}
      </div>
    </>
  );
};

PlanListV2.propTypes = {
  dataSource: PropTypes.arrayOf(PropTypes.any),
  repayPlanDesc: PropTypes.string,
};

export default PlanListV2;
