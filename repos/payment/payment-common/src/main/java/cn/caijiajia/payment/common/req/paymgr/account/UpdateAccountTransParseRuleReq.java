package cn.caijiajia.payment.common.req.paymgr.account;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 查询非CBS银行流水标准化转换规则
 */
@Data
@ApiModel(value = "查询非CBS银行流水标准化转换规则")
public class UpdateAccountTransParseRuleReq {

    /**
     * 规则列表
     */
    @ApiModelProperty(value = "规则列表")
    @NotEmpty(message = "规则列表不能为空")
    private List<AccountTransParseRuleReq> data;

    /**
     * 更新人
     */
    @ApiModelProperty(value = "更新人")
    private String updatedBy;

}
