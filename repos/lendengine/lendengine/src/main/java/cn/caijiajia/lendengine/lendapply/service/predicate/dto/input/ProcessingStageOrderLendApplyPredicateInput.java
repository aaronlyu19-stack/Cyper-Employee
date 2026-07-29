package cn.caijiajia.lendengine.lendapply.service.predicate.dto.input;

import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateInput;
import lombok.Getter;
import lombok.Setter;

/**
 * @author handian
 * @Date 2022/4/7 16:28
 * @Description:
 */
@Getter
@Setter
public class ProcessingStageOrderLendApplyPredicateInput extends SimpleLendApplyPredicateInput {

    private LendTypeCode lendType;
}
