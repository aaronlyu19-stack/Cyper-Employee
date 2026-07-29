import './tabs.less';

import PropTypes from 'prop-types';
import React, { useCallback, useEffect, useState } from 'react';

import ComponentTrack from '@/lib/component-track/componentTrack';

const { onComponentTrack } = ComponentTrack;
const prefixCls = 'cus-tab-list';

function Tabs(props) {
  const { defaultActiveKey, onChange, style } = props;

  const [activeKey, setActiveKey] = useState(defaultActiveKey);
  const [tabUnderline, setTabUnderline] = useState({
    left: 0, // 下划线 高亮的位置（始于 cus-tab-list 容器宽度最左边）
    // width: 0, // 下划线 宽度
  });

  useEffect(() => {
    setActiveKey(defaultActiveKey);
  }, [defaultActiveKey]);

  const tabRef = useCallback(
    (node) => {
      if (node === null) return;

      let tabUnderlineOffset = 0; // 下划线 偏移量
      const tabCount = props.children.length;
      // 遍历子tab 取出当前选中的tab宽度
      // for的兼容性良好 不能用forEach
      for (let idx = 0; idx < tabCount; idx += 1) {
        const tabEle = node.childNodes[idx] || null;
        // 节点 为空
        if (tabEle === null) return;

        // 获取 元素的 margin值 便于计算下划线 偏移量
        if (idx > 0) {
          const marginLeftStr = window
            .getComputedStyle(tabEle)
            .getPropertyValue('margin-left');
          tabUnderlineOffset += parseFloat(marginLeftStr.replace('px', ''));
        }

        // 选中的tab 会存在tab-active 类
        if (tabEle.className.indexOf('tab-active') !== -1) {
          setTabUnderline({
            ...tabUnderline,
            // 下划线 理论上随文本宽度动态保持一致，但与ui设计冲突，因此定死宽度
            // width: tabEle.clientWidth,
            left: tabUnderlineOffset,
          });
          return;
        }
        tabUnderlineOffset += tabEle.clientWidth;
      }
    },
    [activeKey],
  );

  const tabClick = (key, tabName, index) => {
    onComponentTrack('click_tabs_change', { contentText: tabName, index });
    if (activeKey === key) return;
    setActiveKey(key);
    onChange(key);
  };

  return (
    <div className={`${prefixCls}`} ref={tabRef} style={style}>
      {React.Children.map(props.children, (element, idx) => {
        const { tab } = element.props;
        const activeClass = activeKey === element.key ? 'tab-active' : '';

        return (
          <div
            className={`${prefixCls}-tab ${activeClass}`}
            onClick={() => tabClick(element.key, tab, idx)}
          >
            {tab}
          </div>
        );
      })}
      <div className="tab-underline" style={tabUnderline} />
    </div>
  );
}

// 参照antd设计 因此这一块 跟随tab切换显示不同文本的功能未实现 待扩展
function TabPane(props) {
  const { children } = props;
  return <div>{children}</div>;
}

// TabPane.propTypes = {
//   key: PropTypes.string,
//   tab: PropTypes.string,
// };

// TabPane.defaultProps = {
//   key: '',
//   tab: '',
// };

Tabs.propTypes = {
  defaultActiveKey: PropTypes.string,
  style: PropTypes.object, // eslint-disable-line react/forbid-prop-types
  onChange: PropTypes.func,
};

Tabs.defaultProps = {
  defaultActiveKey: '',
  style: {},
  onChange: () => {},
};

export { TabPane, Tabs };
