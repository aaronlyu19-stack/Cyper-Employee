package cn.caijiajia.channelcoreapi.convertor;

import cn.caijiajia.channelcoreapi.domain.contract.ContractInfoBO;
import cn.caijiajia.channelcoreapi.domain.equity.EquityInfoBO;
import cn.caijiajia.channelcoreapi.domain.equity.EquityOrderInfoBO;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import cn.caijiajia.vipship.common.bo.EquityInfoBo;
import cn.caijiajia.vipship.common.bo.EquityProductInfoBo;
import cn.caijiajia.vipship.common.bo.EquityTyingSchemeBo;
import cn.caijiajia.vipship.common.operate.product.ProductProtocolInfo;
import cn.caijiajia.vipship.common.req.ApiTyingEntryReq;
import cn.caijiajia.vipship.common.req.VipTyingEntryReq;
import cn.caijiajia.vipship.common.resp.EquityOrderQueryResp;
import org.dozer.util.CollectionUtils;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 权益相关业务对象映射
 *
 * @author wangtaotao
 * @date 2025/01/21
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = CommonMapping.class)
public interface EquityMapping {

    EquityMapping INSTANCE = Mappers.getMapper(EquityMapping.class);


    /**
     *
     *
     * @param channel 渠道名
     * @param uid 用户id
     * @param amount 金额
     * @return vipTyingEntryReq
     */
    @Mapping(target = "channel", source = "channel")
    @Mapping(target = "loanAmount", source = "amount")
    @Mapping(target = "uid", source = "uid")
    ApiTyingEntryReq toVipTyingEntryReq(String channel, String uid, Integer amount);


    /**
     *  转换权益信息
     * @param tyingEntry tyingEntry
     * @return EquityInfoBO
     */
    default EquityInfoBO convertEquityInfoBO(EquityTyingSchemeBo tyingEntry) {
        if (tyingEntry == null || tyingEntry.getProductInfo() == null) {
            return null;
        }
        EquityProductInfoBo productInfo = tyingEntry.getProductInfo();
        EquityInfoBO equityInfoBO = getEquityInfoBO(productInfo);
        if (equityInfoBO != null) {
            equityInfoBO.setEquityToken(tyingEntry.getToken());
        }
        return equityInfoBO;
    }

    /**
     * 转换成权益信息
     * @param productInfo 产品 信息
     * @return EquityInfoBO
     */
    @Mapping(target = "equityUrlList", source = "equityDetailUrl")
    @Mapping(target = "equityValidDays", source = "expiryDate")
    @Mapping(target = "amount", source = "productPrice")
    @Mapping(target = "originalAmount", source = "productOriginalPrice")
    @Mapping(target = "productAmount", source = "productValue")
    @Mapping(target = "equitySubItemList", source = "equities")
    @Mapping(target = "contractList", source = "protocols")
    @Mapping(target = "equityProvider", source = "productSubject")
    @Mapping(target = "equityProviderContact", source = "productSubjectContact")
    EquityInfoBO getEquityInfoBO(EquityProductInfoBo productInfo);


    /**
     *  转换成权益订单信息
     * @param equityOrderInfo 权益订单信息
     * @return EquityOrderInfoBO
     */
    @Mapping(target = "equityStatus", source = "status")
    @Mapping(target = "expireDate", source = "expireAt")
    @Mapping(target = "changeType", source = "changeType")
    @Mapping(target = "equityInfo", expression = "java(getEquityInfoBO(equityOrderInfo.getProductInfo()))")
    EquityOrderInfoBO convertEquityOrderInfo(EquityOrderQueryResp equityOrderInfo);

    /**
     * 转换成合同信息
     * @param productProtocolInfo 产品协议信息
     * @return ContractInfoBO
     */
    @Mapping(target = "title", source = "protocolName")
    @Mapping(target = "url", source = "protocolUrl")
    ContractInfoBO convertContractInfoBO(ProductProtocolInfo productProtocolInfo);
}