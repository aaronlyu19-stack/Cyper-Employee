package cn.caijiajia.lendengine.service.lend;

import cn.caijiajia.lendengine.service.lend.bo.*;

/**
 * @Auther: houjun
 * @Date: 2018/5/17 18:28
 * @Description:
 */
public interface ILendService {

    UserLendData getUserLendData(UserLendDataInput input);

    UserCardData getUserCardData(UserCardDataInput input);

    LendApplyResult submitLendApply(LendApplyInput input);

}
