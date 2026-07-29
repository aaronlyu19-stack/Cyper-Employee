package cn.caijiajia.channelcore.difference.tcfq.mapstruct;

import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.*;
import cn.caijiajia.channelcore.entity.webvo.defaults.extendinfo.*;
import org.mapstruct.*;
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
public interface ExtendInfoReqMapping {

    ExtendInfoReqMapping INSTANCE = Mappers.getMapper(ExtendInfoReqMapping.class);

    /**
     * 转换渠道扩展商户信息
     *
     * @param merchantInfo 甜橙分期商户信息
     * @return 渠道扩展商户信息
     */
    ExtendMerchantInfoReq toExtendMerchantInfoReq(TcfqMerchantInfo merchantInfo);

    /**
     * 转换渠道扩展埋点信息
     *
     * @param trackingInfo 甜橙分期埋点信息
     * @return 渠道扩展埋点信息
     */
    ExtendTrackingInfoReq toExtendTrackingInfoReq(TcfqTrackingInfo trackingInfo);

    /**
     * 转换渠道扩展埋点信息
     *
     * @param extendInfo 甜橙分期埋点信息
     * @return 渠道扩展埋点信息
     */
    ExtendOtherInfoReq toExtendOtherInfoReq(TcfqExtendInfo extendInfo);

    /**
     * 转换渠道扩展绑卡信息
     *
     * @param cardInfoInfo 甜橙分期绑卡信息
     * @return 渠道扩展绑卡信息
     */
    ExtendCardInfoReq toExtendCardInfoReq(TcfqCardInfo cardInfoInfo);

    /**
     * 转换渠道扩展设备信息
     *
     * @param deviceInfo 甜橙分期设备信息
     * @return 渠道扩展设备信息
     */
    ExtendDeviceInfoReq toExtendDeviceInfoReq(TcfqDeviceInfo deviceInfo);

    /**
     * 转换渠道扩展交互信息
     *
     * @param mutualInfo 甜橙分期交互信息
     * @return 渠道扩展交互信息
     */
    ExtendMutualInfoReq toExtendMutualInfoReq(TcfqMutualInfo mutualInfo);
}
