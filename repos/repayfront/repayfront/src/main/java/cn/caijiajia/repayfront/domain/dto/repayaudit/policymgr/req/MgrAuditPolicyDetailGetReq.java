package cn.caijiajia.repayfront.domain.dto.repayaudit.policymgr.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author liMingLiang
 * @date 2020/2/25
 */
@Data
public class MgrAuditPolicyDetailGetReq {

    @NotBlank(message = "policyCode「策略编码」不能为空")
    @ApiModelProperty("策略编码")
    private String policyCode;
}
