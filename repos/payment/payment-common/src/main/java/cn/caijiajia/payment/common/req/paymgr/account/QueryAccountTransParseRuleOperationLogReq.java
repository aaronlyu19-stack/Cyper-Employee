package cn.caijiajia.payment.common.req.paymgr.account;

import cn.caijiajia.payment.common.enums.mgr.account.AccountTransInfoImportRuleTypeEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 查询非CBS银行流水标准化转换规则操作日志
 */
@Data
@ApiModel(value = "查询非CBS银行流水标准化转换规则操作日志")
public class QueryAccountTransParseRuleOperationLogReq {

    /**
     * 页码
     */
    @ApiModelProperty(value = "页码")
    private int pageNo;

    /**
     * 每页条数
     */
    @ApiModelProperty(value = "每页条数")
    private int pageSize;

    /**
     * 导入规则类型
     */
    private AccountTransInfoImportRuleTypeEnum ruleTypeEnum = AccountTransInfoImportRuleTypeEnum.BANK;

    /**
     * 规则id
     */
    @ApiModelProperty(value = "规则id")
    private String bankCode;

}
