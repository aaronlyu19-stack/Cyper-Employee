/* eslint-disable react/prop-types */
import './style.less';

import PropTypes from 'prop-types';
import React, { useEffect } from 'react';

import { setStyle } from '@/utils/repaymentUtils';

let scrollTop = 0;
const widthRatio = (document.body.clientWidth || 375) / 100;

export default function withModal(WrappedComponent) {
  function EnhancedComponent(props) {
    const { bgOpacity = 0.5, popup = false, visible = false } = props;

    useEffect(() => {
      const allowBodyScrolling = () => {
        setStyle(document.body, { top: 0 });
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

        setStyle(document.body, { top: `${-scrollTop / widthRatio}vw` });
        document.body.classList.add('page-hidden');
      };

      visible ? forbidBodyScrolling() : allowBodyScrolling();
    }, [visible]);

    return (
      <div
        className={`modal-wrapper-hoc ${
          popup ? 'bottom-location' : 'middle-location'
        }${visible ? '' : ' dcpBill-display-none'}`}
        style={{ backgroundColor: `rgba(0, 0, 0, ${bgOpacity})` }}
      >
        <WrappedComponent {...props} />
      </div>
    );
  }

  EnhancedComponent.propTypes = {
    bgOpacity: PropTypes.number,
    popup: PropTypes.bool,
    visible: PropTypes.bool,
  };

  return EnhancedComponent;
}
