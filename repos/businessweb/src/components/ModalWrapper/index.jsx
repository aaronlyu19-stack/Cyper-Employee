/* eslint react/prop-types: 0 */
import React, { useState, useEffect } from 'react';
import { setStyle } from '@shuhejs/utils';
import './styles.less';

const ModalWrapper = (WrappedComponent) => {
  const hoc = (props) => {
    const [scrollTop, setScrollTop] = useState(0);

    const allowBodyScrolling = () => {
      setStyle(document.body, { top: '0px' });
      document.body.classList.remove('page-hidden');
      if (document.body.children[0]) {
        document.body.children[0].classList.remove('page-hidden'); // 对蒙层背景 body的主元素，禁止滑动
      }
      /**
       * 弹窗关闭时，背景页面滑动到之前的位置
       * */
      if (scrollTop > 0) {
        document.body.scrollTop = scrollTop;
        document.documentElement.scrollTop = scrollTop;
        document.scrollingElement.scrollTop = scrollTop;
      }
    };

    const forbidBodyScrolling = () => {
      let top = document.scrollingElement ? document.scrollingElement.scrollTop : Math.max(window.pageYOffset, document.documentElement.scrollTop, document.body.scrollTop);
      setScrollTop(top);
      setStyle(document.body, { top: `${-top}px` });
      /**
       * 弹窗关闭时，背景页面滑动到之前的位置
       *
       * 对body添加样式，禁止滑动，使用fixed，在ios上，当input被focus时，容易整个弹窗会向下降，无法正确定位
       *
       * 对body包含的主元素（有长文会导致滑动），添加样式，禁止滑动，统一使用absolute
       *
       * */
      document.body.classList.add('page-hidden'); // 对蒙层背景 body，禁止滑动
      if (document.body.children[0]) {
        document.body.children[0].classList.add('page-hidden'); // 对蒙层背景 body的主元素，禁止滑动
      }
    };

    useEffect(() => {
      forbidBodyScrolling();

      return () => {
        allowBodyScrolling();
      };
    }, []);

    const onMaskClose = (e) => {
      e.preventDefault();
      e.stopPropagation();
      props.onMaskClose && props.onMaskClose(); // eslint-disable-line
    };

    return (
      <div className={`modal-wrapper${props.position ? ` modal-wrapper--${props.position}` : ''}`} onClick={onMaskClose}>
        <WrappedComponent {...props} />
      </div>
    );
  };

  return hoc;
};

export default ModalWrapper;
