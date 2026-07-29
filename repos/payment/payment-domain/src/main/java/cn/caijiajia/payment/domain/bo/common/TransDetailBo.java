package cn.caijiajia.payment.domain.bo.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author LiLinZhi
 * @date 2018-03-02 下午1:12
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TransDetailBo {

    /**
     * 分期计划号
     */
    @NotBlank(message = "transDetails.stagePlanNo 不能为空")
    private String stagePlanNo;

    /**
     * 资金方
     */
    @NotBlank(message = "transDetails.bizCode 不能为空")
    private String bizCode;

    /**
     * 资金方金额
     */
    @NotNull(message = "transDetails.amount 不能为空")
    private Integer amount;

    /**
     * 是否是打包还款
     */
    @NotNull(message = "transDetails.packed 不能为空")
    private Boolean packed;

}
