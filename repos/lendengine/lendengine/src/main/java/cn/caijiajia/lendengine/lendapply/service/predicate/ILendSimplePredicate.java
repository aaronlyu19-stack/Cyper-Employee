package cn.caijiajia.lendengine.lendapply.service.predicate;

import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;

/**
 * 借款申请校验服务
 *
 * @author liMingLiang
 */
public interface ILendSimplePredicate<T extends SimpleLendApplyPredicateInput, R extends SimpleLendApplyPredicateOutput> extends ILendBasePredicate<T, R> {

    /**
     * 借款申请校验参数组装
     *
     * @param simpleLendApplyPredicateInput 借款校验请求
     * @return 借款申请校验参数组装结果
     */
    T assemblePredicateInput(SimpleLendApplyPredicateInput simpleLendApplyPredicateInput);

}
