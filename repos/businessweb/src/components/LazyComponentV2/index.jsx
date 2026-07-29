/**
 * @title: LazyComponent
 * @description: 用于动态渲染组件，支持懒加载
 *
 */
import loadable from '@loadable/component';
import React, {
  forwardRef,
  useCallback,
  useEffect,
  useImperativeHandle,
  useMemo,
  useRef,
  useState,
} from 'react';

import { splitArray } from '@/utils';
import './styles.less';

const RenderComponentByType = loadable(() =>
  import('../RenderComponentByTypeV2/index'),
);

const LazyComponentV2 = (
  { dataSource, resetSettings, updateCacheData },
  ref,
) => {
  const flagDomCls = 'frag-dom--transparent-V2';

  const clientHeight =
    document.documentElement.clientHeight || document.body.clientHeight; // 视窗高

  const [groupIdx, setGroupIdx] = useState(0);

  const [componentList, setComponentList] = useState([]); // 当前视窗，页面组件数据

  const bottomDomRef = useRef(null);

  const componentGroups = useMemo(
    () => splitArray(dataSource, 5),
    [dataSource],
  ); // 分割数组

  const groupLen = componentGroups.length;

  const unique = (arr) => {
    return arr.filter(function (item, index, orgin) {
      //当前元素，在原始数组中的第一个索引==当前索引值，否则返回当前元素
      return orgin.indexOf(item, 0) === index;
    });
  };

  const updateComponentList = useCallback(() => {
    const { top } = bottomDomRef?.current?.getBoundingClientRect() || {};
    if (top < clientHeight && groupIdx < groupLen) {
      setComponentList(unique(componentList.concat(componentGroups[groupIdx])));
      setGroupIdx(groupIdx + 1);
    }
  }, [clientHeight, componentGroups, componentList, groupIdx, groupLen]);

  useEffect(() => {
    if (resetSettings) {
      setGroupIdx(0);
      setComponentList(componentGroups[0]);
    }
  }, [resetSettings, componentGroups]);

  useEffect(() => {
    const timer = setTimeout(() => {
      updateComponentList();
    }, 300);
    return () => {
      clearTimeout(timer);
    };
  }, [updateComponentList]);

  useEffect(() => {
    window.addEventListener('scroll', updateComponentList);
    return () => {
      window.removeEventListener('scroll', updateComponentList);
    };
  }, [updateComponentList]);

  useImperativeHandle(ref, () => ({
    getComponentList: () => {
      return componentList;
    },
  }));

  return (
    <>
      {componentList.map((itm, idx) => (
        <RenderComponentByType
          key={itm.componentOrder}
          dataSource={itm}
          componentIdx={idx}
          updateCacheData={updateCacheData}
        />
      ))}
      <div id="flagDom" ref={bottomDomRef} className={flagDomCls} />
    </>
  );
};

export default forwardRef(LazyComponentV2);
