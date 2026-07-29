package cn.caijiajia.accountingoperation.common.constants;

import com.google.common.collect.ImmutableSet;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.EnumUtils;

import java.util.Set;

@RequiredArgsConstructor
@Getter
public enum RepayReverseAuditStatusEnum {

    INIT("初始"),
    WORK_ORDER_AUDITED("发单审核"),
    ACCOUNTING_RE_CHECK("账务复核"),
    ACCOUNTING_AUDITED("账务审核"),
    ADJUST_SUCCESS("调整成功"),
    REJECTED("拒绝");

    public static final Set<RepayReverseAuditStatusEnum> FINISHED_STATUS =
            ImmutableSet.of(ADJUST_SUCCESS, REJECTED);
    private final String desc;


    public static RepayReverseAuditStatusEnum safeValueOf(String status) {
        return EnumUtils.getEnum(RepayReverseAuditStatusEnum.class, status);
    }
}
