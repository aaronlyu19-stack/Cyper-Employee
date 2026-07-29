import React, { useState, useEffect } from 'react';
import PropTypes from 'prop-types';
import './style.less';

const preCls = 'circle-progress';

function CircleProgress({ percent }) {
  const [circumference, setCircumference] = useState();
  const [data, setData] = useState({});
  const [cls, setCls] = useState('');

  useEffect(() => {
    const ratio = document.body.clientWidth / 750;
    const r = 187 * ratio;
    const circumference = Math.PI * 2 * r;
    const strokeDashoffset = percent * circumference;
    /**
     * 750分辨率下，r=187, s=26, cx=cy=213, width=height=426
     * 屏幕宽度/750=系数,等比缩放
     */
    const data = {
      r, //半径
      s: 26 * ratio, //环宽
      cx: 213 * ratio, //圆心x,y
      w: 426 * ratio, //宽高
    };
    setData(data);
    setCircumference(strokeDashoffset);
    setTimeout(() => {
      setCls(`${preCls}-path`);
    }, 0);
  }, []);

  return (
    <div className={preCls}>
      <svg width={data.w} height={data.w}>
        <circle
          cx={data.cx}
          cy={data.cx}
          r={data.r}
          strokeWidth={data.s}
          stroke="#eaf2ff"
          fill="none"
        />
        <circle
          className={cls}
          cx={data.cx}
          cy={data.cx}
          r={data.r}
          strokeWidth={data.s}
          stroke="url(#strokecolor)"
          strokeLinecap="round"
          strokeDasharray={`${circumference} 1000000`}
          strokeDashoffset={circumference}
          fill="none"
        />
        <defs>
          <linearGradient id="strokecolor" x1="0%" y1="0%" x2="100%" y2="0%">
            <stop offset="0%" stopColor={'#17c1ff'} />
            <stop offset="100%" stopColor={'#5e63fd'} />
          </linearGradient>
        </defs>
      </svg>
    </div>
  );
}

CircleProgress.propTypes = {
  percent: PropTypes.number,
};

export default CircleProgress;
