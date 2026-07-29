package cn.caijiajia.payment.common.req.paymgr.account;

import cn.caijiajia.payment.common.enums.mgr.account.AccountTransInfoImportRuleStatusEnum;
import cn.caijiajia.payment.common.enums.mgr.account.AccountTransInfoImportRuleTypeEnum;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 查询支持银行流水标准化转换银行信息
 */
@Data
@ApiModel(value = "查询支持银行流水标准化转换银行信息")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class QueryAccountTransParseRuleBankInfoReq {

    private AccountTransInfoImportRuleTypeEnum ruleTypeEnum = AccountTransInfoImportRuleTypeEnum.BANK;

    private AccountTransInfoImportRuleStatusEnum statusEnum;

}
