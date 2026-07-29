/* eslint-disable react/prop-types */
import './styles.less';

import { setStyle } from '@shuhejs/utils';
import React, { useEffect } from 'react';

let scrollTop = 0;

const prefixCls = 'dcp-modal-wrapper';

export default function WithModal(WrappedComponent) {
  function EnhancedComponent(props) {
    const {
      bgOpacity = 0.6,
      popup = false,
      visible = false,
      maskClick = () => {},
    } = props;

    useEffect(() => {
      const allowBodyScrolling = () => {
        setStyle(document.body, { top: '0px' });
        document.body.classList.remove('page-hidden');
        if (scrollTop) {
          if (document.scrollingElement) {
            document.scrollingElement.scrollTop = scrollTop;
          } else {
            document.body.scrollTop = scrollTop;
            document.documentElement.scrollTop = scrollTop;
          }
        }
      };

      const forbidBodyScrolling = () => {
        if (document.scrollingElement) {
          scrollTop = document.scrollingElement.scrollTop;
        } else {
          scrollTop = Math.max(
            window.pageYOffset,
            document.documentElement.scrollTop,
            document.body.scrollTop,
          );
        }

        setStyle(document.body, { top: `${-scrollTop}px` });
        document.body.classList.add('page-hidden');
      };

      visible ? forbidBodyScrolling() : allowBodyScrolling();
    }, [visible]);

    const onClick = (e) => {
      maskClick && maskClick(e);
    };

    const modalPosition = popup ? `${prefixCls}-bottom` : `${prefixCls}-center`;

    const maskVisible = visible ? '' : `${prefixCls}-hidden`;

    return (
      <div
        className={`${prefixCls} ${modalPosition} ${maskVisible}`}
        style={{
          backgroundColor: `rgba(0, 0, 0, ${bgOpacity})`,
          display: visible ? undefined : 'none',
        }}
        onClick={onClick}
      >
        {visible ? <WrappedComponent {...props} /> : null}
      </div>
    );
  }

  return EnhancedComponent;
}
