import './index.less';

import { classNames } from '../../utils';

interface SwiperItemProps extends React.HTMLAttributes<HTMLDivElement> {}

const SwiperItem: React.FC<SwiperItemProps> = (props: SwiperItemProps) => {
  const { className, style, children, ...restProps } = props;
  const cls = classNames('swiper-slide', className);
  return (
    <div className={cls} style={style} {...restProps}>
      {children}
    </div>
  );
};

export default SwiperItem;
