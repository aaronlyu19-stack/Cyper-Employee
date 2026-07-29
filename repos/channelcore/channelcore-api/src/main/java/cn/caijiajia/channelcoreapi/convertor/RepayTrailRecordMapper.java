package cn.caijiajia.channelcoreapi.convertor;

import cn.caijiajia.channelcore.dal.mybatis.model.RepayTrailLog;
import cn.caijiajia.channelcoreapi.repository.po.RepayTrialRecord;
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
public interface RepayTrailRecordMapper {
    RepayTrailRecordMapper INSTANCE = Mappers.getMapper(RepayTrailRecordMapper.class);

    /**
     * repayTrialRecord 转换 repayTrailLog
     * id不转换
     *
     * @param repayTrialRecord repayTrialRecord
     * @return repayTrailLog
     */
    @Mappings({
            @Mapping(target = "serial", source = "channelRepayTrialSerial"),
            @Mapping(target = "channel", source = "channel"),
            @Mapping(target = "cuid", source = "cuid"),
            @Mapping(target = "uid", source = "uid"),
            @Mapping(target = "orderNo", source = "orderNo"),
            @Mapping(target = "stages", source = "stages"),
            @Mapping(target = "repayType", constant = "SINGLE"),
            @Mapping(target = "bank", source = "bank"),
            @Mapping(target = "assetId", source = "assetId"),
            @Mapping(target = "message", source = "message"),
            @Mapping(target = "createdAt", source = "createdAt"),
            @Mapping(target = "updatedAt", source = "updatedAt"),
            @Mapping(target = "status", source = "repayTrialStatus"),
    })
    @BeanMapping(ignoreByDefault = true)
    RepayTrailLog repayTrialRecordToRepayTrailLog(RepayTrialRecord repayTrialRecord);

    /**
     * repayTrialRecord 转换 repayTrailLog
     *
     * @param repayTrialRecord repayTrialRecord
     * @param repayTrailLog    repayTrailLog
     */
    @InheritConfiguration(name = "repayTrialRecordToRepayTrailLog")
    void updateRepayTrailLog(@MappingTarget RepayTrailLog repayTrailLog, RepayTrialRecord repayTrialRecord);

}