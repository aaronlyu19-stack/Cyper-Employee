import './index.less';

import React, { useEffect, useState } from 'react';

const Marquee = (props) => {
  const prefixCls = 'dcpMarquee';
  const { text = '', timer = 5 } = props;

  const [loopStyle, setLoopStyle] = useState('dcpMarqueeLoop');

  useEffect(() => {
    // 延迟获取元素宽度 保证元素先渲染出来，获取的宽度正确
    setTimeout(() => {
      const loopContentBox = document.querySelector(`.${prefixCls}`);
      const contentEle = document.querySelector(`#dcpMarqueeContent`);
      const needStatic = loopContentBox?.offsetWidth > contentEle?.clientWidth;

      if (needStatic) {
        setLoopStyle('dcpMarqueeStatic');
      }
    }, 200);
  }, []);

  return text ? (
    <div className={prefixCls}>
      <div
        id="dcpMarqueeContent"
        className={`${prefixCls}-content ${loopStyle}`}
        style={{
          animationDuration: `${text?.length * 0.2 + timer}s`,
        }}
        dangerouslySetInnerHTML={{ __html: text }}
      />
    </div>
  ) : null;
};

export default Marquee;
