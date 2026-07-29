/**
 * @title: Button
 * @description: 通用按钮
 */
import React from 'react';
import './style.less';

const Button = ({ children, type, size, style, onClick, disabled }) => {
  const preCls = `hb-button button-${type || 'default'} button-${size || 'small'} ${disabled ? 'button-disabled' : ''}`;

  const onFun = () => {
    if (disabled) return false;
    onClick();
  };

  return (
    <div className={preCls} style={style} onClick={onFun}>
      {children}
    </div>
  );
};

export default Button;
