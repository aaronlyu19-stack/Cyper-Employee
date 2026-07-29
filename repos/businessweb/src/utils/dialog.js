import React, { useState, useEffect } from 'react';
import ReactDOM from 'react-dom';

const Dialog = (props = {}) => {
  const { title, content, buttons } = props;

  return (
    <div style={{ position: 'fixed', zIndex: 101, left: 0, top: 0, width: '100%', height: '100%', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
      <div style={{ position: 'fixed', left: 0, top: 0, width: '100%', height: '100%', background: 'rgba(0,0,0,.5)' }} />
      <div style={{ position: 'relative', width: '80%', background: '#FFF', borderRadius: '6px', textAlign: 'center' }}>
        {title && <div style={{ lineHeight: '50px', fontSize: '17px', fontWeight: 'bold', color: '#333', borderBottom: '1px solid #F7F7F7' }}>{title}</div>}
        <div style={{ padding: '40px 15px', fontSize: '14px', color: '#333' }}>{content}</div>
        <div style={{ display: 'flex', justifyContent: 'space-between', borderTop: '1px solid #F7F7F7' }}>
          {buttons.map((button, index) => (
            <div key={index} style={{ flex: 1, lineHeight: '45px', textAlign: 'center', borderLeft: index === 1 ? '1px solid #F7F7F7' : '' }} onClick={button.onClick}>
              {button.text}
            </div>
          ))}
        </div>
      </div>
    </div>
  );
};

export const showDialog = (props = {}) => {
  let dialogContainer = document.getElementById('dialogContainer');

  if (!dialogContainer) {
    dialogContainer = document.createElement('div');
    dialogContainer.id = 'dialogContainer';
    document.body.appendChild(dialogContainer);
  }

  const handleConfirm = () => {
    ReactDOM.unmountComponentAtNode(dialogContainer);
    onConfirm && onConfirm();
  };

  const handleCancel = () => {
    ReactDOM.unmountComponentAtNode(dialogContainer);
    onCancel && onCancel();
  };

  const { title = '', content = '', confirmText = '确认', cancelText = '取消', showCancel = true, onConfirm, onCancel } = props;
  const buttons = [
    {
      text: confirmText,
      type: 'primary',
      onClick: handleConfirm,
    },
  ];

  if (showCancel) {
    buttons.push({
      text: cancelText,
      type: 'default',
      onClick: handleCancel,
    });
  }

  ReactDOM.unmountComponentAtNode(dialogContainer);
  ReactDOM.render(<Dialog title={title} content={content} buttons={buttons} />, dialogContainer);
};
