package cn.caijiajia.payment.common.resp.paymgr.account;

import cn.caijiajia.payment.common.bo.mgr.account.AccountTransInfoImportRuleConfigDo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 非CBS银行流水标准化转换规则列表
 */
@Data
@ApiModel(value = "非CBS银行流水标准化转换规则列表")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class QueryAccountTransParseRuleResp {

    /**
     * 总记录数
     */
    @ApiModelProperty(value = "总记录数")
    private long total;

    /**
     * 解析规则明细
     */
    @ApiModelProperty(value = "解析规则明细")
    private List<AccountTransInfoImportRuleConfigDo> data;

}
