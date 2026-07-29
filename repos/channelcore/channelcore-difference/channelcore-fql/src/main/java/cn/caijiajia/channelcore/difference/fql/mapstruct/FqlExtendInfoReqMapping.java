package cn.caijiajia.channelcore.difference.fql.mapstruct;

import cn.caijiajia.channelcore.difference.fql.entity.notify.FqlQueryCreditNotify;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.credit.FqlQueryCreditResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.DeviceInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.extendinfo.ExtendDeviceInfoReq;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * <pre>
 * 扩展参数对象转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/24
 */
@Mapper(builder = @Builder(disableBuilder = true), mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface FqlExtendInfoReqMapping {

    FqlExtendInfoReqMapping INSTANCE = Mappers.getMapper(FqlExtendInfoReqMapping.class);

    /**
     * 转换渠道扩展设备信息
     *
     * @param deviceInfo 设备信息
     * @return 渠道扩展设备信息
     */
    ExtendDeviceInfoReq toExtendDeviceInfoReq(DeviceInfoReq deviceInfo);

    /**
     * 授信回调结果对象转换
     *
     */
    FqlQueryCreditNotify toFqlQueryCreditNotify(FqlQueryCreditResponse fqlQueryCreditResponse);


}
