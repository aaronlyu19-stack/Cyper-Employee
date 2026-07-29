package cn.caijiajia.lendengine.lendapply.bizflow.dto.context;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 通过loancore获取的借款结果数据bo
 *
 * @author fuxiaofei
 * at 2022/9/5 4:46 下午
 */
@Data
public class LendResultDataByLoanCoreBo {

    /**
     * 罚息利率
     */
    private BigDecimal penRate;

    /**
     * 优惠券类型
     */
    private String couponEffectiveType;

    /**
     * 优惠金额
     */
    private Integer couponAmount;

}
