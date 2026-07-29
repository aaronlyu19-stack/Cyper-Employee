package cn.caijiajia.lendengine.lendapply.util;

import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.service.lendrecord.LendRecord;
import cn.caijiajia.lendengine.service.lendrecord.LendStatus;
import com.google.common.collect.Sets;

import java.util.Set;

/**
 * @author limingliang
 */
public class LendStatusConditionUtils {

    /**
     * commit成功，lendStatus终态
     */
    public static final Set<LendStatus> LEND_STATUS_SET_FOR_LEND_COMMIT_STEP_SUCCESS_COMPLETED = Sets.newHashSet(LendStatus.dockingAudited);

    /**
     * 借款失败，lendStatus终态
     */
    public static final Set<LendStatus> LEND_STATUS_SET_FOR_LEND_APPLY_FAILED_COMPLETED = Sets.newHashSet(LendStatus.lendFailed);

    /**
     * 借款成功，lendStatus终态
     */
    public static final Set<LendStatus> LEND_STATUS_SET_FOR_LEND_APPLY_SUCCESS_COMPLETED = Sets.newHashSet(LendStatus.lent);

    /**
     * 借款流程结束，lendStatus全量终态
     */
    public static final Set<LendStatus> LEND_STATUS_SET_FOR_LEND_APPLY_COMPLETED = Sets.newHashSet();

    /**
     * 借款成功，lendApply终态
     */
    public static final Set<LendApplyStatus> LEND_APPLY_STATUS_SET_FOR_LEND_APPLY_SUCCESS_COMPLETED = Sets.newHashSet(LendApplyStatus.lent, LendApplyStatus.payoff);

    /**
     * 借款失败，lendApply终态
     */
    public static final Set<LendApplyStatus> LEND_APPLY_STATUS_SET_FOR_LEND_APPLY_FAILED_COMPLETED = Sets.newHashSet(LendApplyStatus.rejected, LendApplyStatus.canceled, LendApplyStatus.lendFailed);

    /**
     * 借款流程结束，lendApply全量终态
     */
    public static final Set<LendApplyStatus> LEND_APPLY_STATUS_SET_FOR_LEND_APPLY_COMPLETED = Sets.newHashSet();

    static {
        LEND_STATUS_SET_FOR_LEND_APPLY_COMPLETED.addAll(LEND_STATUS_SET_FOR_LEND_APPLY_FAILED_COMPLETED);
        LEND_STATUS_SET_FOR_LEND_APPLY_COMPLETED.addAll(LEND_STATUS_SET_FOR_LEND_APPLY_SUCCESS_COMPLETED);

        LEND_APPLY_STATUS_SET_FOR_LEND_APPLY_COMPLETED.addAll(LEND_APPLY_STATUS_SET_FOR_LEND_APPLY_SUCCESS_COMPLETED);
        LEND_APPLY_STATUS_SET_FOR_LEND_APPLY_COMPLETED.addAll(LEND_APPLY_STATUS_SET_FOR_LEND_APPLY_FAILED_COMPLETED);
    }

    private LendStatusConditionUtils() {
    }

    /**
     * 根据交易记录判断，本次借款是否完全结束
     */
    public static boolean completed(LendApply lendApply, LendRecord lendRecord) {
        if (!LEND_APPLY_STATUS_SET_FOR_LEND_APPLY_COMPLETED.contains(lendApply.getApplyStatus())) {
            return false;
        }

        if (lendRecord != null) {
            return LEND_STATUS_SET_FOR_LEND_APPLY_COMPLETED.contains(lendRecord.getLendStatus());
        }
        return true;
    }
}
