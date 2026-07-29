package cn.caijiajia.payment.common.req.paymgr.account;

import cn.caijiajia.payment.common.enums.mgr.account.AccountTransInfoImportRuleStatusEnum;
import cn.caijiajia.payment.common.enums.mgr.account.AccountTransInfoImportRuleTypeEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 查询非CBS银行流水标准化转换规则
 */
@Data
@ApiModel(value = "查询非CBS银行流水标准化转换规则")
public class QueryAccountTransParseRuleReq {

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
     * 规则类型
     */
    @ApiModelProperty(value = "规则类型")
    private AccountTransInfoImportRuleTypeEnum ruleTypeEnum = AccountTransInfoImportRuleTypeEnum.BANK;

    /**
     * 银行编号
     */
    @ApiModelProperty(value = "银行编号")
    private List<String> bankCodeList;

    /**
     * 状态
     */
    @ApiModelProperty(value = "状态")
    private AccountTransInfoImportRuleStatusEnum statusEnum;

    /**
     * 规则明细id
     */
    @ApiModelProperty(value = "规则明细id")
    private List<String> ruleIdList;

}
