package cn.caijiajia.lendengine.lendapply.service.predicate.dto.base;

import cn.caijiajia.lendengine.constant.LendStepEnum;
import lombok.Getter;
import lombok.Setter;

/**
 * @author liMingLiang
 */
@Getter
@Setter
public class SimpleLendApplyPredicateInput {

    /**
     * 公共校验参数
     */
    private CommonLendApplyPredicateInput commonInput;

    /**
     * 借款步骤枚举
     */
    private LendStepEnum lendStepEnum;
}
