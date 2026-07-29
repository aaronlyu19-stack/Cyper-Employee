package cn.caijiajia.channelcore.difference.aqy.mapstruct;

import cn.caijiajia.channelcore.difference.aqy.entity.webvo.AqyDeviceInfo;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.AqyFeeRateInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.extendinfo.ExtendDeviceInfoReq;
import cn.caijiajia.channelcore.service.bo.account.FeeRateOutBo;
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
public interface AqyExtendInfoReqMapping {

    AqyExtendInfoReqMapping INSTANCE = Mappers.getMapper(AqyExtendInfoReqMapping.class);

    AqyFeeRateInfo convertAqyFeeRateInfo(FeeRateOutBo feeRateOutBo);

    /**
     * 转换渠道扩展设备信息
     *
     * @param deviceInfo 甜橙分期设备信息
     * @return 渠道扩展设备信息
     */
    ExtendDeviceInfoReq toExtendDeviceInfoReq(AqyDeviceInfo deviceInfo);


}
