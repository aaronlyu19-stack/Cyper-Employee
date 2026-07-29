import './style.less';

import PropTypes from 'prop-types';

import { Dialog2 } from '@/components';
import InfoIcon from '@/images/common/info.svg';

/**
 * 信息提示对话框组件
 * 点击图标后弹出提示对话框
 * @param {Object} props - 组件属性
 * @param {string} props.content - 对话框显示的内容
 * @returns {JSX.Element} 信息图标组件
 */
function InfoDialog({ content }) {
  /**
   * 处理图标点击事件
   * 显示信息提示对话框
   */
  const handleClick = () => {
    Dialog2.show({
      content,
      confirmText: '我知道了',
      showCancelButton: false,
    });
  };

  return (
    <img
      className="info-dialog__info-icon"
      onClick={handleClick}
      src={InfoIcon}
      alt="信息提示"
    />
  );
}

InfoDialog.propTypes = {
  /** 对话框显示的内容 */
  content: PropTypes.string.isRequired,
};

export default InfoDialog;
