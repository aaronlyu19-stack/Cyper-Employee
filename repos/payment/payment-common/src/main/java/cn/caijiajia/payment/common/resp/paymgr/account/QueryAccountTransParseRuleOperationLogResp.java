package cn.caijiajia.payment.common.resp.paymgr.account;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 查询非CBS银行流水标准化转换规则操作日志
 */
@Data
@ApiModel(value = "查询非CBS银行流水标准化转换规则操作日志")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class QueryAccountTransParseRuleOperationLogResp {

    /**
     * 总条数
     */
    @ApiModelProperty(value = "总条数")
    private int total;

    /**
     * 操作日志明细
     */
    @ApiModelProperty(value = "操作日志明细")
    private List<AccountTransParseRuleOperationLogResp> data;

}
