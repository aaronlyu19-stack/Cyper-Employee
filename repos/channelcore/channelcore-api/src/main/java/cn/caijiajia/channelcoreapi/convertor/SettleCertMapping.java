package cn.caijiajia.channelcoreapi.convertor;

import cn.caijiajia.channelcoreapi.api.handler.bean.settlecert.SettleCertApplyReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.settlecert.SettleCertApplyResp;
import cn.caijiajia.channelcoreapi.api.handler.bean.settlecert.SettleCertQueryReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.settlecert.SettleCertQueryResp;
import cn.caijiajia.channelcoreapi.domain.settlecert.SettleCertApplyBO;
import cn.caijiajia.channelcoreapi.domain.settlecert.SettleCertExtendInfoBO;
import cn.caijiajia.channelcoreapi.domain.settlecert.SettleCertQueryBO;
import cn.caijiajia.channelcoreapi.domain.settlecert.SettleCertResultBO;
import cn.caijiajia.channelcoreapi.repository.po.SettleCertRecord;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

/**
 * 结清证明转换
 *
 * @author liuchenglong
 * @date 2025-09-01 15:41
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        imports = {JSON.class, StringUtils.class},
        uses = CommonMapping.class)
public interface SettleCertMapping {
    SettleCertMapping INSTANCE = Mappers.getMapper(SettleCertMapping.class);

    /**
     * 结清证明申请参数转换
     *
     * @param settleCertApplyReq 结清证明申请参数
     * @return 结清证明申请对象
     */
    SettleCertApplyBO convertToSettleCertApplyBO(SettleCertApplyReq settleCertApplyReq);

    /**
     * 结清证明申请结果转换
     *
     * @param settleCertResultBO 结清证明申请结果对象
     * @return 结清证明申请结果参数
     */
    SettleCertApplyResp convertToSettleCertApplyResp(SettleCertResultBO settleCertResultBO);

    /**
     * 结清证明查询参数转换
     *
     * @param settleCertQueryReq 结清证明查询参数
     * @return 结清证明查询对象
     */
    SettleCertQueryBO convertToSettleCertQueryBO(SettleCertQueryReq settleCertQueryReq);

    /**
     * 结清证明查询结果转换
     *
     * @param settleCertResultBO 结清证明结果对象
     * @return 结清证明查询结果参数
     */
    SettleCertQueryResp convertToSettleCertQueryResp(SettleCertResultBO settleCertResultBO);

    /**
     * 结清证明申请对象转换
     *
     * @param settleCertApplyBO 结清证明申请对象
     * @return 结清证明申请记录
     */
    @Mapping(target = "requestSerial", source = "applySerial")
    @Mapping(target = "settleCertInfo", source = "extendInfo", qualifiedByName = "mapExtendInfo")
    SettleCertRecord convertToSettleCertRecord(SettleCertApplyBO settleCertApplyBO);

    /**
     * 结清证明申请记录转换
     *
     * @param settleCertRecord 结清证明申请记录
     * @return 结清证明申请对象
     */
    @Mapping(target = "applySerial", source = "requestSerial")
    @Mapping(target = "extendInfo", source = "settleCertInfo", qualifiedByName = "mapExtendInfoBO")
    SettleCertApplyBO convertToSettleCertApplyBO(SettleCertRecord settleCertRecord);

    /**
     * 使用SettleCertRecord更新SettleCertApplyBO
     *
     * @param settleCertApplyBO 结清证明申请对象
     * @param settleCertRecord  结清证明申请记录
     */
    @InheritConfiguration(name = "convertToSettleCertApplyBO")
    void updateSettleCertApplyBO(@MappingTarget SettleCertApplyBO settleCertApplyBO, SettleCertRecord settleCertRecord);

    /**
     * 结算证明申请业务对象 转换为 结清证明申请结果对象
     *
     * @param settleCertApplyBO 结算证明申请业务对象
     * @return 结清证明申请结果对象
     */
    @Mapping(target = "uploadChannelPath", source = "extendInfo", qualifiedByName = "mapUploadChannelPath")
    SettleCertResultBO convertToSettleCertResultBO(SettleCertApplyBO settleCertApplyBO);

    /**
     * 结清证明扩展信息转换
     *
     * @param extendInfo 结清证明扩展信息
     * @return 结清证明扩展信息JSON字符串
     */
    @Named("mapExtendInfo")
    default String mapExtendInfo(SettleCertExtendInfoBO extendInfo) {
        if (extendInfo == null) {
            return null;
        }
        return JSON.toJSONString(extendInfo);
    }

    /**
     * 结清证明扩展信息转换
     *
     * @param extendInfo 结清证明扩展信息
     * @return 结清证明扩展信息BO
     */
    @Named("mapExtendInfoBO")
    default SettleCertExtendInfoBO mapExtendInfoBO(String extendInfo) {
        if (extendInfo == null) {
            return null;
        }
        return JSON.parseObject(extendInfo, SettleCertExtendInfoBO.class);
    }

    /**
     * 结清证明扩展信息BO转换上传路径
     *
     * @param extendInfo 结清证明扩展信息BO
     * @return 结清证明上传渠道路径
     */
    @Named("mapUploadChannelPath")
    default String mapUploadChannelPath(SettleCertExtendInfoBO extendInfo) {
        if (extendInfo != null && StringUtils.isNotBlank(extendInfo.getUploadChannelPath())) {
            return extendInfo.getUploadChannelPath();
        }
        return null;
    }
}
