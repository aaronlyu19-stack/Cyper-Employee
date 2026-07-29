package cn.caijiajia.lendengine.service.lendapply.utils;

import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import org.apache.commons.collections.CollectionUtils;
import org.assertj.core.util.Lists;

import java.util.List;

/**
 * @author handian
 * @Date 2021/12/6 11:27
 * @Description:
 */
public class LendApplyStatusUtils {

    public static List<String> convertStatus(List<String> statues) {
        List<String> convertStatus = Lists.newArrayList();
        if (CollectionUtils.isEmpty(statues)) {
            return Lists.newArrayList(LendApplyStatus.lent.name(),
                    LendApplyStatus.lendFailed.name(),
                    LendApplyStatus.rejected.name(),
                    LendApplyStatus.audited.name(),
                    LendApplyStatus.lending.name(),
                    LendApplyStatus.auditing.name(),
                    LendApplyStatus.confirmed.name(),
                    LendApplyStatus.payoff.name(),
                    LendApplyStatus.pushHold.name(),
                    LendApplyStatus.crediting.name(),
                    LendApplyStatus.equityHold.name()
            );
        }
        for (String status : statues) {
            if (LendApplyStatus.lending.name().equals(status)) {
                convertStatus.addAll(lendingIncludeApplyStatus());
            } else {
                convertStatus.add(status);
            }
        }
        return convertStatus;
    }

    public static String convertToLoanStatus(String lendApplyStatus) {
        if (lendingIncludeApplyStatus().contains(lendApplyStatus)) {
            return LendApplyStatus.lending.name();
        } else {
            return lendApplyStatus;
        }
    }

    /**
     * lending状态统一映射，防止以后增加遗漏
     *
     * @return
     */
    public static List<String> lendingIncludeApplyStatus() {
        return Lists.newArrayList(LendApplyStatus.audited.name(),
                LendApplyStatus.lending.name(),
                LendApplyStatus.auditing.name(),
                LendApplyStatus.confirmed.name(),
                LendApplyStatus.pushHold.name(),
                LendApplyStatus.crediting.name(),
                LendApplyStatus.equityHold.name()
        );
    }
}
