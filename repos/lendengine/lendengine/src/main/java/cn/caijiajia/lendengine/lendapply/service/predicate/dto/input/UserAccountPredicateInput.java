package cn.caijiajia.lendengine.lendapply.service.predicate.dto.input;

import cn.caijiajia.lendengine.bo.UserLimitAccount;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateInput;
import lombok.Getter;
import lombok.Setter;

/**
 * @author liMingLiang
 */
@Getter
@Setter
public class UserAccountPredicateInput extends SimpleLendApplyPredicateInput {

    private UserLimitAccount userLimitAccount;
}
