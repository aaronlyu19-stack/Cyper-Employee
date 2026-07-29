package cn.caijiajia.channelcoreapi.convertor;

import cn.caijiajia.channelcore.dal.mybatis.model.AccessLog;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.access.AccessScene;
import cn.caijiajia.channelcoreapi.constants.access.AccessStatus;
import cn.caijiajia.channelcoreapi.constants.access.AccessType;
import cn.caijiajia.channelcoreapi.constants.access.AccessWay;
import cn.caijiajia.channelcoreapi.repository.po.AccessRecord;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.Collections;
import java.util.Optional;

/**
 * 撞库记录转换器
 *
 * @author wangtaotao
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = CommonMapping.class)
public interface AccessRecordMapper {
    AccessRecordMapper INSTANCE = Mappers.getMapper(AccessRecordMapper.class);

    /**
     * accessRecord 转换 accessLog
     * id不转换
     *
     * @param accessRecord accessRecord
     * @return AccessLog
     */
    @Mappings({
            @Mapping(target = "serial", source = "requestSerial"),
            @Mapping(target = "bizSerialNo", source = "bizSerialNo"),
            @Mapping(target = "channel", source = "channel"),
            @Mapping(target = "mobile", source = "mobile"),
            @Mapping(target = "idNo", source = "idNo"),
            @Mapping(target = "message", expression = "java(org.apache.commons.lang3.StringUtils.substring(accessRecord.getMessage(), 0, 255))"),
            @Mapping(target = "createdAt", source = "createdAt"),
            @Mapping(target = "updatedAt", source = "updatedAt"),
            @Mapping(target = "type", expression = "java(mapAccessType(accessRecord.getAccessType()))"),
            @Mapping(target = "productId", expression = "java(mapAccessScene(accessRecord.getAccessScene()))"),
            @Mapping(target = "md5", expression = "java(org.apache.commons.lang3.StringUtils.defaultIfBlank(accessRecord.getIdNoMd5(), accessRecord.getMobileMd5()))"),
            @Mapping(target = "accessWay", expression = "java(mapAccessWay(accessRecord.getAccessWay()))"),
            @Mapping(target = "status", expression = "java(mapAccessStatus(accessRecord.getAccessStatus()))"),
            @Mapping(target = "extInfo", expression = "java(mapAccessExtInfo(accessRecord))"),
    })
    @BeanMapping(ignoreByDefault = true)
    AccessLog accessRecordToAccessLog(AccessRecord accessRecord);

    /**
     * accessRecord 转换 accessLog
     *
     * @param accessLog    accessLog
     * @param accessRecord accessRecord
     */
    @InheritConfiguration(name = "accessRecordToAccessLog")
    void updateAccessLog(@MappingTarget AccessLog accessLog, AccessRecord accessRecord);

    /**
     * 转换撞库扩展字段
     *
     * @param accessRecord
     * @return String
     */
    default String mapAccessExtInfo(AccessRecord accessRecord) {
        if (accessRecord != null) {
            JSONObject extInfo;
            if (accessRecord.getAccessInfo() != null) {
                extInfo = JSON.parseObject(accessRecord.getAccessInfo());
            } else {
                extInfo = new JSONObject();
            }
            extInfo.put("accessStep", Optional.ofNullable(accessRecord.getAccessScene()).map(AccessScene::name).orElse(null));
            extInfo.put("idNoMd5", accessRecord.getIdNoMd5());
            extInfo.put("mobileMd5", accessRecord.getMobileMd5());
            extInfo.put("uid", accessRecord.getUid());
            JSONObject extInput = new JSONObject();
            extInput.put("channel", accessRecord.getChannel());
            extInput.put("scene", Optional.ofNullable(accessRecord.getAccessScene()).map(AccessScene::getInputStep).orElse(null));
            extInfo.put("inputdata", extInput);
            JSONObject extOutput = new JSONObject();
            extOutput.put("if_ent_flg", Indicator.isTrue(accessRecord.getRiskAccessResult()) ? "1" : "0");
            extOutput.put("if_lgt_ent_flg", Indicator.isTrue(accessRecord.getLightAccessResult()) ? "1" : "0");
            extInfo.put("outputdata", extOutput);
            return extInfo.toJSONString();
        }
        return null;
    }

    /**
     * accessType 转换为 string
     *
     * @param accessType accessType
     * @return String
     */
    default String mapAccessType(AccessType accessType) {
        if (accessType != null) {
            return JSON.toJSONString(Collections.singletonList(accessType.name()));
        }
        return null;
    }

    /**
     * accessScene 转换为 string
     *
     * @param accessScene accessScene
     * @return String
     */
    default String mapAccessScene(AccessScene accessScene) {
        if (accessScene != null) {
            return accessScene.name();
        }
        return null;
    }

    /**
     * accessWay 转换为 string
     *
     * @param accessWay accessWay
     * @return String
     */
    default String mapAccessWay(AccessWay accessWay) {
        if (accessWay != null) {
            return accessWay.name();
        }
        return AccessWay.ONLINE.name();
    }

    /**
     * accessStatus 转换为 string
     *
     * @param accessStatus accessStatus
     * @return String
     */
    default String mapAccessStatus(AccessStatus accessStatus) {
        if (accessStatus != null && !AccessStatus.INIT.equals(accessStatus)) {
            return accessStatus.name();
        }
        return null;
    }
}