import React, { useRef, useEffect, forwardRef, useImperativeHandle } from 'react';
import ReactDom from 'react-dom';

export interface IPortalRef {}

export interface IPortalProps {
  mountNode: () => HTMLElement;
  children?: React.ReactNode;
}

const Portal = forwardRef<IPortalRef, IPortalProps>((props, ref) => {
  const { mountNode, children } = props;

  // dom 挂载点
  const portalRef = useRef<HTMLElement>();

  // 仅用来表示是否为首次渲染
  // https://zh-hans.reactjs.org/docs/hooks-faq.html#is-there-something-like-instance-variables
  const initRef = useRef<boolean>(false);
  if (!initRef.current) {
    portalRef.current = mountNode();
    initRef.current = true;
  }

  // 定义为父组件提供额外的dom操作
  // https://zh-hans.reactjs.org/docs/hooks-reference.html#useimperativehandle
  useImperativeHandle(ref, () => ({}));

  return portalRef.current ? ReactDom.createPortal(children, portalRef.current) : null;
});

export default Portal;
