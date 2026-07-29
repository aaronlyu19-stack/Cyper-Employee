package cn.caijiajia.channelcore.difference.skzx.mapstruct;

import cn.caijiajia.channelcore.difference.skzx.entity.notify.AuditNotifyReq;
import cn.caijiajia.channelcore.difference.skzx.entity.notify.SkzxChangeCreditProductNotifyReq;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.credit.SkzxQueryCreditLimitResponse;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.credit.SkzxQueryCreditResponse;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

/**
 * <pre>
 * 授信查询对象转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/12/16
 */
@Mapper(builder = @Builder(disableBuilder = true), mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface CreditQueryMapping {

    CreditQueryMapping INSTANCE = Mappers.getMapper(CreditQueryMapping.class);

    /**
     * 转换授信结果通知
     *
     * @param queryCreditResponse 授信结果查询
     * @return 授信结果通知
     */
    AuditNotifyReq toAuditNotifyReq(SkzxQueryCreditResponse queryCreditResponse);

    /**
     * 转换额度&产品变更通知
     *
     * @param queryCreditResponse 授信结果查询
     * @return 额度&产品变更通知
     */
    @Mappings({
            @Mapping(source = "statusTime", target = "changeTime")
    })
    SkzxChangeCreditProductNotifyReq toChangeCreditProductNotifyReq(SkzxQueryCreditResponse queryCreditResponse);

    /**
     * 转换额度&产品变更查询
     *
     * @param queryCreditResponse 授信结果查询
     * @return 额度&产品变更查询
     */
    @Mappings({
            @Mapping(source = "statusTime", target = "changeTime"),
            @Mapping(source = "status", target = "result")
    })
    SkzxQueryCreditLimitResponse toQueryCreditLimitResponse(SkzxQueryCreditResponse queryCreditResponse);

}
