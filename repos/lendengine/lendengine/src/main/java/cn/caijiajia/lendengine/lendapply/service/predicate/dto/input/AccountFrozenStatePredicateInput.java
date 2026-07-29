package cn.caijiajia.lendengine.lendapply.service.predicate.dto.input;

import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateInput;
import lombok.Getter;
import lombok.Setter;


/**
 * @author: handian
 * @Date: 2021/11/4 11:22 上午
 * @Description:
 */
@Getter
@Setter
public class AccountFrozenStatePredicateInput extends SimpleLendApplyPredicateInput {

    /**
     * 是否冻结
     */
    private Boolean frozen;
}
