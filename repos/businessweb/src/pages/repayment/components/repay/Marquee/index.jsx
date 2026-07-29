import './index.less';

import React, { useEffect, useState } from 'react';

const Marquee = (props) => {
  const { text = '', timer = 5 } = props;

  const [loopStyle, setLoopStyle] = useState('loop');

  useEffect(() => {
    // 延迟获取元素宽度 保证元素先渲染出来，获取的宽度正确
    setTimeout(() => {
      const loopContent = document.querySelector('.marquee-content');
      const bodyEle = document.body;
      const needStatic = loopContent?.offsetWidth < bodyEle?.clientWidth;

      if (needStatic) {
        setLoopStyle('static');
      }
    }, 200);
  }, []);

  return text ? (
    <div className="marquee-root">
      <div
        className={`marquee-content ${loopStyle}`}
        style={{
          animationDuration: `${text?.length * 0.2 + timer}s`,
        }}
        dangerouslySetInnerHTML={{ __html: text }}
      />
    </div>
  ) : null;
};

export default Marquee;
