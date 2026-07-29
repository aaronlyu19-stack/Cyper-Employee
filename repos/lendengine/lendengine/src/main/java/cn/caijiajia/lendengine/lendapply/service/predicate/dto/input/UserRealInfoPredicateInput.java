package cn.caijiajia.lendengine.lendapply.service.predicate.dto.input;

import cn.caijiajia.card.common.resp.UserRealInfo;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateInput;
import lombok.Getter;
import lombok.Setter;

/**
 * @author liMingLiang
 */
@Getter
@Setter
public class UserRealInfoPredicateInput extends SimpleLendApplyPredicateInput {

    private UserRealInfo userRealInfo;
}
