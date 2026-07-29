package cn.caijiajia.repayfront.common.enums;

import lombok.Getter;

/**
 * <pre>
 * 置灰场景检查模式
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/3/5
 */
@Getter
public enum RepayGrayCheckMode {

    /**
     * 多期结清
     * 全部未还分期
     */
    MULTI_SETTLE,
    /**
     * 多期还款
     * 排除最后一期的剩余多期
     */
    MULTI_REPAY,
    /**
     * 单期还款
     * 未还分期首期
     */
    SINGLE_REPAY,

}
