package cn.caijiajia.lendengine.lendapply.service.predicate.dto.input;

import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateInput;
import lombok.Getter;
import lombok.Setter;

/**
 * @author liMingLiang
 */
@Getter
@Setter
public class RepayAnyPredicateInput extends SimpleLendApplyPredicateInput {

    /**
     * 业务类型标签
     */
    private String bizTypeTag;

}
