package cn.caijiajia.lendengine.lendapply.service.predicate.dto.base;

import cn.caijiajia.lendengine.lendapply.service.predicate.ILendBasePredicate;
import lombok.Data;

/**
 * @author limingliang
 */
@Data
public class SimpleLendApplyPredicateOutputWithTrace extends SimpleLendApplyPredicateOutput {

    private ILendBasePredicate<?, ?> lendBasePredicate;

    public static SimpleLendApplyPredicateOutputWithTrace of(SimpleLendApplyPredicateOutput predicateOutput, ILendBasePredicate<?, ?> lendBasePredicate) {
        return of(predicateOutput.isValid(), predicateOutput.getBlockScenePayload(), lendBasePredicate);
    }

    public static SimpleLendApplyPredicateOutputWithTrace ofBlocked(BlockScenePayload blockScenePayload, ILendBasePredicate<?, ?> lendBasePredicate) {
        return of(false, blockScenePayload, lendBasePredicate);
    }

    public static SimpleLendApplyPredicateOutputWithTrace of(boolean valid, BlockScenePayload blockScenePayload, ILendBasePredicate<?, ?> lendBasePredicate) {
        SimpleLendApplyPredicateOutputWithTrace outputWithTrace = new SimpleLendApplyPredicateOutputWithTrace();
        outputWithTrace.setValid(valid);
        outputWithTrace.setBlockScenePayload(blockScenePayload);
        outputWithTrace.setLendBasePredicate(lendBasePredicate);
        return outputWithTrace;
    }
}
