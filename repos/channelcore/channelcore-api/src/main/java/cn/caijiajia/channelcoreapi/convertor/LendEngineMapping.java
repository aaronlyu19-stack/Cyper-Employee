package cn.caijiajia.channelcoreapi.convertor;

import cn.caijiajia.channelcoreapi.domain.lend.*;
import cn.caijiajia.lendengine.common.bo.OrderInfoBo;
import cn.caijiajia.lendengine.common.req.LendConfirmReq;
import cn.caijiajia.lendengine.common.req.LendSubmitReq;
import cn.caijiajia.lendengine.common.req.QueryOrderInfoReq;
import cn.caijiajia.lendengine.common.resp.*;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * lendengine映射转换
 *
 * @author liuchenglong
 * @date 2025-02-25 16:11
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        imports = {String.class},
        uses = CommonMapping.class)
public interface LendEngineMapping {

    LendEngineMapping INSTANCE = Mappers.getMapper(LendEngineMapping.class);


    @Mapping(target = "bizType", expression = "java(lendRouteBO.getBusinessType().name())")
    @Mapping(target = "lendAmount", expression = "java(lendRouteBO.getAmount() == null ? null : String.valueOf(lendRouteBO.getAmount()))")
    @Mapping(target = "stage", expression = "java(lendRouteBO.getStage() == null ? null : String.valueOf(lendRouteBO.getStage()))")
    @Mapping(target = "productCd", source = "productCode")
    @Mapping(target = "repayType", constant = "PLAN_REPAY")
    @Mapping(target = "assetType", constant = "HEAVY")
    LendRouteReqBO convertToLendRouteReq(LendRouteBO lendRouteBO);

    /**
     * LE借款路由响应转换为借款路由结果
     *
     * @param lendRouteV3Resp LE借款路由响应
     * @return 借款路由结果
     */
    LendRouteInfoBO convertToLendRouteInfo(LendRouteV3Resp lendRouteV3Resp);

    /**
     * LE借款试算响应转换为借款试算结果参数
     *
     * @param lendSchemeTrailResp LE借款试算响应
     * @return 借款试算结果参数
     */
    LeLendSchemeTrailResultBO convertToLeLendSchemeTrailResultBO(LendSchemeTrailResp lendSchemeTrailResp);

    LendSubmitReq convertToLendSubmitReq(LeLendSubmitBO leLendSubmitBO);

    LeLendSubmitResultBO convertToLeLendSubmitResultBO(LendSubmitResp lendSubmitResp);

    LendConfirmReq convertToLendConfirmReq(LeLendConfirmBO leLendConfirmBO);

    LeLendConfirmResultBO convertToLeLendConfirmResultBO(LendConfirmResp lendConfirmResp);

    QueryOrderInfoReq convertToQueryOrderInfoReq(LeQueryOrderInfoBO leQueryOrderInfoBO);

    LeQueryOrderInfoResultBO convertToLeQueryOrderInfoResultBO(QueryOrderInfoResp queryOrderInfoResp);

    List<LeQueryOrderInfoResultBO.OrderInfoBo> convertToOrderInfoBo(List<OrderInfoBo> orderInfoBoList);

    LeLendResultBO convertToLeLendResultBO(GetLendResultV2Resp getLendResultV2Resp);
}
