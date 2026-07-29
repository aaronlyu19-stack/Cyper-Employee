package cn.caijiajia.channelcoreapi.convertor;

import cn.caijiajia.bankgateway.common.req.OrderSettleCertApplyReq;
import cn.caijiajia.bankgateway.common.resp.OrderSettleCertApplyResp;
import cn.caijiajia.channelcoreapi.domain.fundcore.OrderSettleCertApplyBO;
import cn.caijiajia.channelcoreapi.domain.fundcore.OrderSettleCertApplyResultBO;
import com.alibaba.fastjson.JSON;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

/**
 * 资金业务对象映射
 *
 * @author liuchenglong
 * @date 2025-09-01 11:10
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        imports = {JSON.class},
        uses = CommonMapping.class)
public interface FundCoreMapping {

    FundCoreMapping INSTANCE = Mappers.getMapper(FundCoreMapping.class);

    /**
     * 结清证明请求参数映射转换
     *
     * @param orderSettleCertApplyBO 订单结清证明申请业务对象
     * @return 结清证明请求参数
     */
    @Mapping(target = "orderNo", source = "queryOrderNo")
    @Mapping(target = "orderNoList", source = "applyOrderNoList")
    OrderSettleCertApplyReq convertToSettleCertReq(OrderSettleCertApplyBO orderSettleCertApplyBO);

    /**
     * 结清证明结果映射转换
     *
     * @param orderSettleCertApplyResp 结清证明结果
     * @return 结清证明结果业务对象
     */
    OrderSettleCertApplyResultBO convertToSettleCertResultBO(OrderSettleCertApplyResp orderSettleCertApplyResp);
}
