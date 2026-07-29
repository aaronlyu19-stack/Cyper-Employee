import { NavigationBar } from '@/components';
import { jump, back } from '@/utils/index';

import { onTrack, EVENT_KEY } from '@/pages/dcp/identification/lib/track';

interface INavBarProps {
  onBackClick?: () => void;
}

const NavBar = (props: INavBarProps) => {
  const handleBackClick = () => {
    if (props.onBackClick) {
      props.onBackClick();
      return;
    }
    onTrack({
      eventKey: EVENT_KEY.BACK_CLICK,
      eventName: '退出',
    });
    back();
  };

  return (
    <NavigationBar
      showBackIcon
      title="身份证验证"
      menus={[
        {
          label: '在线客服',
          onClick: () => {
            onTrack({
              eventKey: EVENT_KEY.CONSULT_CLICK,
              eventName: '在线客服',
            });
            jump('huanbei://onlineConsult');
          },
        },
      ]}
      onBackClick={handleBackClick}
    />
  );
};

export default NavBar;
