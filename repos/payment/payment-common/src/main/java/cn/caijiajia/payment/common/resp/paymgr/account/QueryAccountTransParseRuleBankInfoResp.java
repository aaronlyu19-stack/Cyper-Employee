package cn.caijiajia.payment.common.resp.paymgr.account;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 查询支持银行流水标准化转换银行信息
 */
@Data
@ApiModel(value = "查询支持银行流水标准化转换银行信息")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class QueryAccountTransParseRuleBankInfoResp {

    /**
     * 支持银行流水标准化转换银行信息
     */
    @ApiModelProperty(value = "支持银行流水标准化转换银行信息")
    private List<AccountTransParseRuleBankInfoResp> data;

}
