package cn.caijiajia.lendengine.lendapply.service.predicate.dto.input;

import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateInput;
import cn.caijiajia.loanutil.bo.CardBo;
import lombok.Getter;
import lombok.Setter;

/**
 * @author liMingLiang
 */
@Getter
@Setter
public class LendCardPredicateInput extends SimpleLendApplyPredicateInput {

    private CardBo lendCardBo;

    private CardBo repayCardBo;
}
