package cn.caijiajia.channelcore.difference.tckj.constants.access;

import cn.caijiajia.channelcore.service.consts.StrategyRefused;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * <pre>
 * 撞库拒绝时原因
 * C001: 已经在对方有进行中的贷款
 * C002: 在对方有严重逾期订单记录
 * C003: 30天内被机构审批拒绝过
 * C004: 在机构的额度为 0
 * C005: 用户已授信获得额度且未发起借款成功或者借款已结清
 * C006:用户其他资质问题
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Getter
@AllArgsConstructor
public enum AccessRejectReason {
    /**
     * 已经在对方有进行中的贷款
     */
    C001(null),
    /**
     * 在对方有严重逾期订单记录
     */
    C002(null),
    /**
     * 30天内被机构审批拒绝过
     */
    C003(StrategyRefused.REPEATED_SUBMISSION),
    /**
     * 在机构的额度为 0
     */
    C004(null),
    /**
     * 用户已授信获得额度且未发起借款成功或者借款已结清
     */
    C005(null),
    /**
     * 用户其他资质问题
     */
    C006(StrategyRefused.DISQUALIFICATION),

    ;

    private final StrategyRefused strategyRefused;

    public static AccessRejectReason valueFrom(String strategyRefused) {
        return Arrays.stream(AccessRejectReason.values())
                .filter(accessRejectReason -> accessRejectReason.getStrategyRefused() != null)
                .filter(accessRejectReason -> accessRejectReason.getStrategyRefused().name().equals(strategyRefused))
                .findFirst()
                .orElse(C006);
    }

}
