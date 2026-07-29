package cn.caijiajia.lendengine.service.lend.resolver;

import cn.caijiajia.lendengine.service.lend.bo.*;

/**
 * @Auther: houjun
 * @Date: 2018/5/17 18:29
 * @Description:
 */
public interface ILendResolver {

    UserLendData getUserLendData(UserLendDataInput userLendDataInput);

    UserCardData getUserCardData(UserCardDataInput input);

    LendApplyResult submitLendApply(LendApplyInput lendInput);

}
