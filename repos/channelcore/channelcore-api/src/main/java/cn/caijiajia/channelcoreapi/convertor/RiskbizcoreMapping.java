package cn.caijiajia.channelcoreapi.convertor;

import cn.caijiajia.channelcoreapi.domain.riskbizcore.RiskRealNameBO;
import cn.caijiajia.channelcoreapi.domain.riskbizcore.RiskRealNameResultBO;
import cn.caijiajia.channelcoreapi.integration.riskbizcore.feignclient.AuditRealNameAuthentiReq;
import cn.caijiajia.channelcoreapi.integration.riskbizcore.feignclient.AuditRealNameAuthentiResp;
import cn.caijiajia.channelcoreapi.repository.po.FileRecord;
import cn.caijiajia.channelcoreapi.util.PathParserUtil;
import org.apache.commons.lang3.tuple.Pair;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

/**
 * 风险参数装换
 *
 * @author liuchenglong
 * @date 2025-08-13 16:34
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        imports = {PathParserUtil.class, Pair.class},
        uses = CommonMapping.class)
public interface RiskbizcoreMapping {

    RiskbizcoreMapping INSTANCE = Mappers.getMapper(RiskbizcoreMapping.class);

    /**
     * 转换实名认证对象
     *
     * @param riskRealNameBO 实名认证对象
     * @return 实名认证请求参数
     */
    AuditRealNameAuthentiReq convertRiskRealNameBO(RiskRealNameBO riskRealNameBO);

    /**
     * 转换成实名认证结果
     *
     * @param auditRealNameAuthentiResp 实名认证结果
     * @return 实名认证结果对象
     */
    RiskRealNameResultBO convertToRiskRealNameResultBO(AuditRealNameAuthentiResp auditRealNameAuthentiResp);

    /**
     * 转换影像件文件记录
     *
     * @param fileRecord 影像件文件记录
     * @return 实名认证影像
     */
    @Mapping(target = "bucketName", source = "fileBucketName")
    @Mapping(target = "filePath", expression = "java(PathParserUtil.parsePath(fileRecord.getFilePath()).getLeft())")
    @Mapping(target = "fileName", expression = "java(PathParserUtil.parsePath(fileRecord.getFilePath()).getRight())")
    AuditRealNameAuthentiReq.ImageInfoReq convertToImageInfoReq(FileRecord fileRecord);
}
