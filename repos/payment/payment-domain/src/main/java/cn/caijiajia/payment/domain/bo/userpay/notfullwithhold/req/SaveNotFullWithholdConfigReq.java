package cn.caijiajia.payment.domain.bo.userpay.notfullwithhold.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author zengxiaojie
 * @date 2019/07/17
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SaveNotFullWithholdConfigReq {

    /**
     * 逾期状态
     */
    @NotBlank(message = "逾期状态不能为空")
    private String overdueStatus;

    /**
     * 支持银行
     */
    @NotBlank(message = "支持银行不能为空")
    private String supportBanks;

    /**
     * 最低扣款金额
     */
    @NotBlank(message = "最低扣款金额不能为空")
    private String minDeductionAmount;

    /**
     * 笔数限制
     */
    @Min(0)
    @NotNull(message = "笔数限制设置有误")
    private Integer countLimit;

    /**
     * 是否生效
     */
    @NotNull(message = "是否生效不能为空")
    private Boolean effectiveFlag;

    /**
     * 操作人
     */
    private String operator;
}
