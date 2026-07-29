package cn.caijiajia.payment.repository.dto.converter;

import cn.caijiajia.payment.common.bo.mgr.account.AccountTransInfoImportRuleConfigBo;
import cn.caijiajia.payment.common.bo.mgr.account.AccountTransInfoImportRuleConfigDo;
import cn.caijiajia.payment.common.req.paymgr.account.AccountTransParseRuleReq;
import cn.caijiajia.payment.domain.bo.account.converter.AccountInfoConverter;
import cn.caijiajia.payment.repository.dto.AccountTransInfoImportRuleConfig;
import org.mapstruct.Mapper;
import org.springframework.stereotype.Component;

@Component
@Mapper(componentModel = "spring", uses = {AccountInfoConverter.class})
public interface AccountTransInfoImportRuleConfigConverter {

    AccountTransInfoImportRuleConfig mappingAccountTransInfoImportRuleConfigDo2AccountTransInfoImportRuleConfig(AccountTransInfoImportRuleConfigDo accountTransInfoImportRuleConfigDo);

    AccountTransInfoImportRuleConfigDo mappingAccountTransInfoImportRuleConfig2AccountTransInfoImportRuleConfigDo(AccountTransInfoImportRuleConfig accountTransInfoImportRuleConfig);

    AccountTransInfoImportRuleConfigDo mappingAccountTransParseRuleReq2AccountTransInfoImportRuleConfigDo(AccountTransParseRuleReq accountTransParseRuleReq);
}
