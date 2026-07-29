import React, { useEffect, useRef, useState } from 'react';

import Portal from './portal';

interface IPortalWrapperProps {
  visible?: boolean;
  mountNode?: HTMLElement;
  wrapperClassName?: string;
  forceRender?: boolean;
  children?: React.ReactNode;
}

export default function PortalWrapper(props: IPortalWrapperProps) {
  const { visible, forceRender, children, mountNode } = props;

  // 控制子元素
  const pwRef = useRef<HTMLElement>(null);

  // 在组件生命周期内 都存在
  const domNode = useRef<HTMLElement | null>(null);

  // 强制刷新组件
  const [forceUpdate, setForceUpdate] = useState<number>(0); // eslint-disable-line

  useEffect(() => {
    setWrapperClassName();
    attachParentNode();
  }, []);

  useEffect(() => {
    forceRender && setForceUpdate((preSta) => preSta + 1);
  }, []);

  // 卸载 节点
  useEffect(
    () => () => {
      domNode.current?.parentNode?.removeChild(domNode.current);
    },
    [],
  );

  // 获取dom
  const getDomNode = () => {
    if (!domNode.current) {
      domNode.current = document.createElement('div');
      domNode.current.id = 'root-modal';
      attachParentNode();
    }
    setWrapperClassName();
    return domNode.current;
  };

  // 设置 当前dom 父节点
  const attachParentNode = () => {
    let parentNode = document.body;

    if (typeof mountNode === 'object' && mountNode instanceof HTMLElement) {
      parentNode = mountNode;
    }

    if (domNode.current && !domNode.current.parentNode) {
      parentNode.appendChild(domNode.current);
    }
  };

  // 设置dom class
  const setWrapperClassName = () => {
    const { wrapperClassName } = props;
    if (
      domNode.current &&
      wrapperClassName &&
      wrapperClassName !== domNode.current.className
    ) {
      domNode.current.className = wrapperClassName;
    }
  };

  return visible || forceRender || pwRef.current ? (
    <Portal mountNode={getDomNode} ref={pwRef}>
      {children}
    </Portal>
  ) : null;
}
