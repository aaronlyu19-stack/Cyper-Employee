import './style.less';

import PropTypes from 'prop-types';

import { formatNumber } from '@/utils/repaymentUtils';

import InfoDialog from '../info-dialog';

/**
 * 附加金额展示组件
 * 用于显示额外的金额信息（如手续费、服务费等）
 * @param {Object} props - 组件属性
 * @param {number} props.amount - 金额数值，单位：分
 * @param {string} props.infoContent - 信息提示内容，用于解释该金额的含义
 * @returns {JSX.Element} 附加金额显示组件
 */
function SubMoney({ amount, infoContent }) {
  return (
    <div className="sub-money">
      <span>+</span>
      <span>{formatNumber(amount / 100, 2, ',')}</span>
      {infoContent && <InfoDialog content={infoContent} />}
    </div>
  );
}

SubMoney.propTypes = {
  /** 金额数值，单位：分） */
  amount: PropTypes.number.isRequired,
  /** 信息提示内容，用于解释该金额的含义 */
  infoContent: PropTypes.string,
};

SubMoney.defaultProps = {
  infoContent: '',
};

export default SubMoney;
