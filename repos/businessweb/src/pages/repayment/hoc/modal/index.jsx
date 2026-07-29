/* eslint-disable react/prop-types */
import './style.less';

import { useDelayVisible } from '@shuhecomp/hooks';
import PropTypes from 'prop-types';
import React, { useEffect, useMemo } from 'react';

import ComponentTrack from '@/lib/component-track/componentTrack';
import { setStyle } from '@/utils/repaymentUtils';

const { onComponentTrack } = ComponentTrack;
let scrollTop = 0;

export default function withModal(WrappedComponent) {
  function EnhancedComponent(props) {
    const {
      bgOpacity = 0.6,
      popup = false,
      visible = false,
      unDestroy = false,
      onMaskClick,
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
          scrollTop = 0;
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
      // 如果不是冒泡事件触发的，则发送该埋点
      if (e.target === e.currentTarget) {
        onComponentTrack('click_background_mask', { bizKey: 'repayment' });
        console.log('debug-maskClick');
        onMaskClick?.();
      }
    };
    const delayVisible = useDelayVisible(visible);

    const realCom = useMemo(() => {
      if (unDestroy) {
        return <WrappedComponent {...props} />;
      } else {
        return <>{delayVisible ? <WrappedComponent {...props} /> : null}</>;
      }
    }, [unDestroy, props, delayVisible]);
    return (
      <div
        className={`modal-wrapper-hoc ${
          popup ? 'bottom-location' : 'middle-location'
        }${delayVisible ? '' : ' display-none'} ${
          visible
            ? ` businessweb_customer-fade${popup ? '-bg' : ''}-in`
            : ` businessweb_customer-fade${popup ? '-bg' : ''}-out`
        }`}
        style={{ backgroundColor: `rgba(0, 0, 0, ${bgOpacity})` }}
        onClick={onClick}
      >
        {realCom}
      </div>
    );
  }

  EnhancedComponent.propTypes = {
    bgOpacity: PropTypes.number,
    popup: PropTypes.bool,
    visible: PropTypes.bool,
    unDestroy: PropTypes.bool,
  };

  return EnhancedComponent;
}
