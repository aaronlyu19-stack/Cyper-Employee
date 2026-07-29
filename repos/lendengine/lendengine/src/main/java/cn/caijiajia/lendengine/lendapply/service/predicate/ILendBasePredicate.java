package cn.caijiajia.lendengine.lendapply.service.predicate;

import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;

/**
 * 借款申请校验服务
 *
 * @author liMingLiang
 */
public interface ILendBasePredicate<T extends SimpleLendApplyPredicateInput, R extends SimpleLendApplyPredicateOutput> {

    /**
     * 借款申请校验
     *
     * @param input 借款申请校验参数
     * @return 借款申请校验响应
     */
    R verify(T input);
}
