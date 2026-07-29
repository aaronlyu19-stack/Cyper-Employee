package cn.caijiajia.channelcoreapi.convertor;

import cn.caijiajia.channelcore.dal.mybatis.model.LendTrailLog;
import cn.caijiajia.channelcoreapi.constants.lend.LendTrialStatus;
import cn.caijiajia.channelcoreapi.repository.po.LendTrialRecord;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

/**
 * 借款试算记录转换器
 *
 * @author wangtaotao
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = CommonMapping.class)
public interface LendTrailRecordMapper {
    LendTrailRecordMapper INSTANCE = Mappers.getMapper(LendTrailRecordMapper.class);

    /**
     * lendTrialRecord 转换 LendTrailLog
     * id不转换
     *
     * @param lendTrialRecord lendTrialRecord
     * @return LendTrailLog
     */
    @Mappings({
            @Mapping(target = "serial", source = "channelLendTrialSerial"),
            @Mapping(target = "channel", source = "channel"),
            @Mapping(target = "cuid", source = "cuid"),
            @Mapping(target = "uid", source = "uid"),
            @Mapping(target = "amount", source = "lendAmount"),
            @Mapping(target = "stage", source = "stage"),
            @Mapping(target = "bank", source = "bank"),
            @Mapping(target = "assetId", source = "assetId"),
            @Mapping(target = "message", source = "message"),
            @Mapping(target = "lendRoute", source = "lendRouteInfo"),
            @Mapping(target = "createdAt", source = "createdAt"),
            @Mapping(target = "updatedAt", source = "updatedAt"),
            @Mapping(target = "lendScene", source = "lendScene"),
            @Mapping(target = "status", expression = "java(mapLendTrialStatus(lendTrialRecord.getLendTrialStatus()))")
    })
    @BeanMapping(ignoreByDefault = true)
    LendTrailLog lendTrialRecordToLendTrailLog(LendTrialRecord lendTrialRecord);

    /**
     * lendTrialRecord 转换 lendTrailLog
     *
     * @param lendTrialRecord lendTrialRecord
     * @param lendTrailLog    lendTrailLog
     */
    @InheritConfiguration(name = "lendTrialRecordToLendTrailLog")
    void updateLendTrailLog(@MappingTarget LendTrailLog lendTrailLog, LendTrialRecord lendTrialRecord);

    /**
     * lendTrialStatus 转换为 string
     *
     * @param lendTrialStatus lendTrialStatus
     * @return String
     */
    default String mapLendTrialStatus(LendTrialStatus lendTrialStatus) {
        if (lendTrialStatus != null) {
            return lendTrialStatus.name();
        }
        return null;
    }
}