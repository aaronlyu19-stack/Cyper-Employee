import { useEffect, useState } from 'react';

import confplus from '@/services/confplus';

export const useMemberGray = (grayControlKey: string) => {
  const [isShowMember, setIsShowMember] = useState(false);

  useEffect(() => {
    const grayControl = (key: string) => {
      confplus.get(key).then((res: any) => {
        console.log(`${key} config: `, res);
        const { data } = res || {};
        const { allowShowMemberBanner = false } = data || {};
        setIsShowMember(Boolean(allowShowMemberBanner));
      });
    };

    if (grayControlKey) {
      grayControl(grayControlKey);
    }
  }, [grayControlKey]);

  return isShowMember;
};
