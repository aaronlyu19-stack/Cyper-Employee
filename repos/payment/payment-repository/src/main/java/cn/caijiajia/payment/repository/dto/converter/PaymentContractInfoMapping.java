package cn.caijiajia.payment.repository.dto.converter;

import cn.caijiajia.payment.domain.bo.account.converter.AccountInfoConverter;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractInfoOutput;
import cn.caijiajia.payment.domain.dto.PaymentTransDo;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.dto.PaymentContractInfo;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;
import org.springframework.stereotype.Component;

import java.util.List;


/**
 * @author yude
 */
@Component
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = PaymentContractInfoMapping.class)
public interface PaymentContractInfoMapping {

    PaymentContractInfoMapping INSTANCE = Mappers.getMapper(PaymentContractInfoMapping.class);

    @Mapping(target = "channel", source = "thirdPartyChannel")
    @Mapping(target = "merchId", source = "thirdPartyMerchId")
    @Mapping(target = "extend", ignore = true)
    @Mapping(target = "id", ignore = true)
    PaymentContractInfo convertPaymentContractInfo(PaymentTransInfo paymentTransInfo);

    @Mapping(target = "thirdPartyChannel", source = "channel")
    @Mapping(target = "thirdPartyMerchId", source = "merchId")
    @Mapping(target = "extend", ignore = true)
    @Mapping(target = "id", ignore = true)
    PaymentTransInfo covertToPaymentTransInfo(PaymentContractInfo paymentContractInfo);


    @Mapping(target = "thirdPartyChannel", source = "channel")
    @Mapping(target = "thirdPartyMerchId", source = "merchId")
    @Mapping(target = "extend", ignore = true)
    @Mapping(target = "id", ignore = true)
    PaymentTrans covertToPaymentTrans(PaymentContractInfo paymentContractInfo);


    @Mapping(target = "extend", ignore = true)
    @Mapping(target = "id", ignore = true)
    PaymentTransInfo covertToPaymentTransInfo(PaymentTrans paymentTrans);

}
