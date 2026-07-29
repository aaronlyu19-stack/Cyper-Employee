package cn.caijiajia.repayengine.common.resp;

import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2020/5/14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayComponentInfo {

    /**
     * 还款成分
     */
    private ComponentsEnum componentsEnum;

    /**
     * 本次还款金额
     */
    private Integer repayAmount;

    /**
     * 分期计划总金额
     */
    private Integer totalAmount;

    /**
     * 分期计划剩余未还金额
     */
    @Deprecated
    private Integer leftAmount;
    /**
     * 本次还款调整金额
     */
    private Integer changeAmount;

}
