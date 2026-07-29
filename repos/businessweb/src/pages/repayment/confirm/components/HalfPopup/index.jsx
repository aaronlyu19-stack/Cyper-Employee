import './style.less';

import PropTypes from 'prop-types';
import React from 'react';

import { withModal } from '../../../hoc';
import { CLOSE_ICON } from '../../../img';

const prefixCls = 'half-modal';

/**
 * 半屏弹窗内容 使用该组件时 肯定是传入了popup={true}表明是弹出框类型的
 * 在此为内容的容器添加出入场动画(滑入滑出)
 */
const HalfDialog = (props) => {
  const { title, content = null, onCancel, visible } = props;

  return (
    <div
      className={`${prefixCls} ${
        visible
          ? `businessweb_customer-slide-in`
          : `businessweb_customer-slide-out`
      }`}
    >
      <div className={`${prefixCls}-title`}>
        {title}
        <div className={`${prefixCls}-title-img-wrapper`} onClick={onCancel}>
          <img src={CLOSE_ICON} alt="" />
        </div>
      </div>
      <div className={`${prefixCls}-content`}>{content}</div>
      <div className={`${prefixCls}-bottom-tag`} />
    </div>
  );
};

HalfDialog.propTypes = {
  title: PropTypes.string,
  content: PropTypes.any,
  onCancel: PropTypes.func,
};

const HalfPopup = withModal(HalfDialog);

export default HalfPopup;
