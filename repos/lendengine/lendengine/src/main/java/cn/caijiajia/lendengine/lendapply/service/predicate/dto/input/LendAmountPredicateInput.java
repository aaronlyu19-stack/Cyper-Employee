package cn.caijiajia.lendengine.lendapply.service.predicate.dto.input;

import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateInput;
import lombok.Getter;
import lombok.Setter;

/**
 * @author liMingLiang
 */
@Getter
@Setter
public class LendAmountPredicateInput extends SimpleLendApplyPredicateInput {

    /**
     * 账户类型
     */
    private Integer preAvailableLimit;

    /**
     * 借款类型
     */
    private LendTypeCode lendType;

    /**
     * 对客额度
     */
    private Integer customerAvailableLimit;
}
