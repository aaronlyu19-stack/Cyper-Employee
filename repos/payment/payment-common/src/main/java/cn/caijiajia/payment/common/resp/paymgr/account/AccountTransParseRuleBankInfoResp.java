package cn.caijiajia.payment.common.resp.paymgr.account;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 非CBS银行流水标准化转换规则银行信息
 */
@Data
@ApiModel(value = "非CBS银行流水标准化转换规则银行信息")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AccountTransParseRuleBankInfoResp {

    /**
     * 银行编号
     */
    @ApiModelProperty(value = "银行编号")
    private String bankCode;

    /**
     * 银行名称
     */
    @ApiModelProperty(value = "银行名称")
    private String bankName;

}
