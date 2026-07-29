package cn.caijiajia.channelcoreapi.convertor;

import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcoreapi.constants.ApiBusinessTypeEnum;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.applycenter.CreditAuditStatus;
import cn.caijiajia.channelcoreapi.constants.credit.CreditApplyStatus;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyExtendFacts;
import cn.caijiajia.channelcoreapi.repository.po.CreditApplyRecord;
import cn.caijiajia.channelcoreapi.util.DateUtil;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.Date;
import java.util.Objects;
import java.util.Optional;

/**
 * 撞库记录转换器
 *
 * @author wangtaotao
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        imports = {Optional.class, StringUtils.class},
        uses = CommonMapping.class)
public interface CreditApplyRecordMapper {
    CreditApplyRecordMapper INSTANCE = Mappers.getMapper(CreditApplyRecordMapper.class);

    /**
     * creditApplyRecord 转换 UserApplyLog
     * id不转换
     *
     * @param creditApplyRecord creditApplyRecord
     * @return UserApplyLog
     */
    @Mappings({
            @Mapping(target = "serial", source = "requestSerial"),
            @Mapping(target = "cuid", source = "cuid"),
            @Mapping(target = "uid", source = "uid"),
            @Mapping(target = "channel", source = "channel"),
            @Mapping(target = "lawId", source = "lawId"),
            @Mapping(target = "message", expression = "java(org.apache.commons.lang3.StringUtils.substring(creditApplyRecord.getMessage(), 0, 45))"),
            @Mapping(target = "createdAt", source = "createdAt"),
            @Mapping(target = "updatedAt", source = "updatedAt"),
            @Mapping(target = "status", expression = "java(mapUserApplyLogStatus(creditApplyRecord.getCreditStatus()))"),
            @Mapping(target = "applyInfo", source = "creditApplyInfo", qualifiedByName = "mapApplyInfo"),
    })
    @BeanMapping(ignoreByDefault = true)
    UserApplyLog creditApplyRecordToUserApplyLog(CreditApplyRecord creditApplyRecord);

    /**
     * creditApplyRecord 转换 UserApplyLog
     *
     * @param userApplyLog      userApplyLog
     * @param creditApplyRecord creditApplyRecord
     */
    @InheritConfiguration(name = "creditApplyRecordToUserApplyLog")
    void updateUserApplyLog(@MappingTarget UserApplyLog userApplyLog, CreditApplyRecord creditApplyRecord);

    /**
     * creditApplyRecord 转换 userApply
     * id不转换
     *
     * @param creditApplyRecord creditApplyRecord
     * @return userApply
     */
    @Mappings({
            @Mapping(target = "serial", source = "requestSerial"),
            @Mapping(target = "cuid", source = "cuid"),
            @Mapping(target = "uid", source = "uid"),
            @Mapping(target = "channel", source = "channel"),
            @Mapping(target = "lawid", source = "lawId"),
            @Mapping(target = "message", expression = "java(org.apache.commons.lang3.StringUtils.substring(creditApplyRecord.getMessage(), 0, 255))"),
            @Mapping(target = "createdAt", source = "createdAt"),
            @Mapping(target = "updatedAt", source = "updatedAt"),
            @Mapping(target = "outerRiskCode", source = "outerRiskCode"),
            @Mapping(target = "status", expression = "java(mapUserApplyStatus(creditApplyRecord.getCreditStatus()))"),
            @Mapping(target = "assetAuditStatus", expression = "java(mapUserApplyStatus(creditApplyRecord.getAssetAuditStatus()))"),
            @Mapping(target = "lightAuditStatus", expression = "java(mapUserApplyStatus(creditApplyRecord.getLightAuditStatus()))"),
            @Mapping(target = "firstBusType", source = "creditApplyInfo", qualifiedByName = "mapBusinessType"),
            @Mapping(target = "creditLimit", source = "creditApplyInfo", qualifiedByName = "mapCreditLimit"),
            @Mapping(target = "assetLimit", source = "creditApplyInfo", qualifiedByName = "mapAssetLimit"),
            @Mapping(target = "lightLimit", source = "creditApplyInfo", qualifiedByName = "mapLightLimit"),
            @Mapping(target = "assetAccountExpireDate", source = "creditApplyInfo", qualifiedByName = "mapAccountExpireDate"),
    })
    @BeanMapping(ignoreByDefault = true)
    UserApply creditApplyRecordToUserApply(CreditApplyRecord creditApplyRecord);

    /**
     * creditApplyRecord 转换 userApply
     *
     * @param userApply         userApply
     * @param creditApplyRecord creditApplyRecord
     */
    @InheritConfiguration(name = "creditApplyRecordToUserApply")
    void updateUserApply(@MappingTarget UserApply userApply, CreditApplyRecord creditApplyRecord);

    /**
     * userApplyLog,userApply 转换 creditApplyRecord
     *
     * @param userApply    授信申请
     * @param userApplyLog 授信申请日志
     * @return creditApplyRecord授信申请记录
     */
    default CreditApplyRecord userApplyToCreditApplyRecord(UserApply userApply, UserApplyLog userApplyLog) {
        if (userApply == null && userApplyLog == null) {
            return null;
        }
        CommonMapping commonMapping = new CommonMapping();

        CreditApplyRecord creditApplyRecord = new CreditApplyRecord();
        creditApplyRecord.setRequestSerial(userApply != null ? userApply.getSerial() : userApplyLog.getSerial());
        creditApplyRecord.setCuid(userApply != null ? userApply.getCuid() : userApplyLog.getCuid());
        creditApplyRecord.setUid((userApply != null ? userApply.getUid() : userApplyLog.getUid()));
        creditApplyRecord.setChannel(userApply != null ? userApply.getChannel() : userApplyLog.getChannel());
        creditApplyRecord.setLawId(userApply != null ? userApply.getLawid() : userApplyLog.getLawId());
        creditApplyRecord.setCreditStatus(userApply != null ? mapCreditApplyStatus(userApply.getStatus()) : mapCreditApplyStatus(userApplyLog.getStatus()));
        creditApplyRecord.setAssetAuditStatus(userApply != null ? mapCreditApplyStatus(userApply.getAssetAuditStatus()) : null);
        creditApplyRecord.setLightAuditStatus(userApply != null ? mapCreditApplyStatus(userApply.getLightAuditStatus()) : null);
        creditApplyRecord.setCode(userApply != null ? mapCreditCode(userApply.getStatus(), userApply.getMessage()) : mapCreditCode(userApplyLog.getStatus(), userApplyLog.getMessage()));
        creditApplyRecord.setMessage(userApply != null ? userApply.getMessage() : userApplyLog.getMessage());
        creditApplyRecord.setOuterRiskCode(userApply != null ? userApply.getOuterRiskCode() : null);
        creditApplyRecord.setCreatedAt(userApplyLog != null ? commonMapping.toLocalDateTime(userApplyLog.getCreatedAt()) : commonMapping.toLocalDateTime(userApply.getCreatedAt()));
        creditApplyRecord.setUpdatedAt(userApply != null ? commonMapping.toLocalDateTime(userApply.getUpdatedAt()) : commonMapping.toLocalDateTime(userApplyLog.getUpdatedAt()));

        CreditApplyExtendFacts creditApplyExtendFacts = null;
        if (userApplyLog != null && StringUtils.isNotBlank(userApplyLog.getApplyInfo())) {
            CreditApplyRequest creditApplyRequest = JSON.parseObject(userApplyLog.getApplyInfo(), CreditApplyRequest.class);
            if (creditApplyRequest != null && creditApplyRequest.getChannelParams() != null) {
                creditApplyExtendFacts = JSON.parseObject(JSON.toJSONString(creditApplyRequest.getChannelParams()), CreditApplyExtendFacts.class);
            }
        }
        if (creditApplyExtendFacts == null) {
            creditApplyExtendFacts = new CreditApplyExtendFacts();
        }
        if (userApply != null) {
            creditApplyExtendFacts.setCreditLimit(userApply.getCreditLimit());
            if (StringUtils.isNotBlank(userApply.getFirstBusType())) {
                creditApplyExtendFacts.setBusinessTypeEnum(mapApiBusinessTypeEnum(userApply.getFirstBusType()));
            }
            if (userApply.getAssetAccountExpireDate() != null) {
                creditApplyExtendFacts.setRiskAccountExpireDate(commonMapping.toLocalDateTime(userApply.getAssetAccountExpireDate()));
            }
        }
        CreditApplyBO creditApplyBO = new CreditApplyBO();
        creditApplyBO.setChannel(creditApplyRecord.getChannel());
        creditApplyBO.setCuid(creditApplyRecord.getCuid());
        creditApplyBO.setUid(creditApplyRecord.getUid());
        creditApplyBO.setApplySerial(creditApplyRecord.getRequestSerial());
        creditApplyBO.setLawId(creditApplyRecord.getLawId());
        creditApplyBO.setCreditApplyExtendFacts(creditApplyExtendFacts);
        creditApplyBO.setCode(creditApplyRecord.getCode());
        creditApplyBO.setMsg(creditApplyRecord.getMessage());
        creditApplyRecord.setCreditApplyInfo(JSON.toJSONString(creditApplyBO));
        return creditApplyRecord;
    }

    default ResponseEnum mapCreditCode(String status, String message) {
        if (Objects.equals("SUBMIT_FAIL", status)) {
            if (StringUtils.isBlank(message)) {
                return ResponseEnum.SUCCESS;
            }
            switch (message) {
                case "重复撞库-有失败记录":
                case "重复撞库-有额度记录":
                    return ResponseEnum.CREDIT_REPEAT;
                case "参数异常-参数异常: 联系人姓名重复":
                case "参数异常-参数异常: 联系人姓名包含禁用名称":
                case "参数异常-参数异常: 联系人姓名包含敏感词":
                case "参数异常-参数异常: 用户姓名包含禁用名称":
                case "参数异常-参数异常: 联系人手机号重复":
                case "参数异常-参数异常: 身份证有效期错误":
                case "参数异常-参数异常: 用户姓名包含敏感词":
                case "进件提交失败,参数校验不通过":
                case "用户不存在":
                    return ResponseEnum.PARAM_ERROR;
                case "影像件下载失败":
                case "ocr文件下载失败":
                case "审核照片或者活体识别文件无法获取":
                case "渠道下载影像件失败不能执行后续动作":
                    return ResponseEnum.CREDIT_APPLY_IMAGE_DATA_ERROR;
                case "提交进件基础校验不通过":
                case "用户映射不匹配-手机号已注册其他cuid":
                    return ResponseEnum.CREDIT_DATA_NOT_PASS;
                case "该手机号注册次数超限，请更换号码后重试":
                    return ResponseEnum.USER_MOBILE_REGISTER_TIME_OVER_LIMIT;
                case "实名认证不通过,进件提交失败处理":
                case "进件提交失败":
                    return ResponseEnum.CREDIT_APPLY_SUBMIT_ERROR;
                case "账户被管制":
                    return ResponseEnum.CREDIT_ACCOUNT_BLOCKED;
                case "用户注册失败":
                    return ResponseEnum.USER_REGISTER_ERROR;
                case "系统异常":
                    return ResponseEnum.SYS_ERROR;
                default:
                    break;
            }
        }
        return ResponseEnum.SUCCESS;
    }

    /**
     * 转换授信申请信息
     *
     * @param creditApplyInfo creditApplyInfo
     * @return 申请信息
     */
    @Named("mapApplyInfo")
    default String mapApplyInfo(String creditApplyInfo) {
        if (StringUtils.isNotBlank(creditApplyInfo)) {
            final CreditApplyBO creditApplyBO = JSON.parseObject(creditApplyInfo, CreditApplyBO.class);
            CreditApplyRequest applyRequest = new CreditApplyRequest();
            applyRequest.setCuid(creditApplyBO.getCuid());
            applyRequest.setApplyNo(creditApplyBO.getApplySerial());
            applyRequest.setLawId(creditApplyBO.getLawId());
            applyRequest.setUserId(creditApplyBO.getCuid());
            applyRequest.setChannel(creditApplyBO.getChannel());
            applyRequest.setUid(creditApplyBO.getUid());
            if (creditApplyBO.getCreditApplyExtendFacts() != null) {
                applyRequest.setChannelParams(JSON.parseObject(JSON.toJSONString(creditApplyBO.getCreditApplyExtendFacts())));
            }
            return JSON.toJSONString(applyRequest);
        }
        return null;
    }

    /**
     * 转换资产账户过期时间
     *
     * @param creditApplyInfo creditApplyInfo
     * @return 资产账户过期时间
     */
    @Named("mapAccountExpireDate")
    default Date mapAccountExpireDate(String creditApplyInfo) {
        if (StringUtils.isNotBlank(creditApplyInfo)) {
            final CreditApplyBO creditApplyBO = JSON.parseObject(creditApplyInfo, CreditApplyBO.class);
            return Optional.ofNullable(creditApplyBO.getCreditApplyExtendFacts())
                    .map(CreditApplyExtendFacts::getRiskAccountExpireDate)
                    .map(DateUtil::toDate)
                    .orElse(null);
        }
        return null;
    }

    /**
     * 转换授信额度
     *
     * @param creditApplyInfo creditApplyInfo
     * @return 授信额度
     */
    @Named("mapCreditLimit")
    default Integer mapCreditLimit(String creditApplyInfo) {
        if (StringUtils.isNotBlank(creditApplyInfo)) {
            final CreditApplyBO creditApplyBO = JSON.parseObject(creditApplyInfo, CreditApplyBO.class);
            return Optional.ofNullable(creditApplyBO.getCreditApplyExtendFacts())
                    .map(CreditApplyExtendFacts::getCreditLimit)
                    .orElse(null);
        }
        return null;
    }

    /**
     * 转换重资产授信额度
     *
     * @param creditApplyInfo creditApplyInfo
     * @return 重资产授信额度
     */
    @Named("mapAssetLimit")
    default Integer mapAssetLimit(String creditApplyInfo) {
        if (StringUtils.isBlank(creditApplyInfo)) {
            return null;
        }
        final CreditApplyBO creditApplyBO = JSON.parseObject(creditApplyInfo, CreditApplyBO.class);
        ApiBusinessTypeEnum businessType = Optional.ofNullable(creditApplyBO.getCreditApplyExtendFacts())
                .map(CreditApplyExtendFacts::getBusinessTypeEnum)
                .orElse(null);
        Integer creditLimit = Optional.ofNullable(creditApplyBO.getCreditApplyExtendFacts())
                .map(CreditApplyExtendFacts::getCreditLimit)
                .orElse(null);
        if (businessType == null || creditLimit == null) {
            return null;
        }
        if (!Objects.equals(businessType, ApiBusinessTypeEnum.API_ASSET)) {
            return 0;
        }
        return creditLimit;
    }


    /**
     * 转换轻资产授信额度
     *
     * @param creditApplyInfo creditApplyInfo
     * @return 轻资产授信额度
     */
    @Named("mapLightLimit")
    default Integer mapLightLimit(String creditApplyInfo) {
        if (StringUtils.isBlank(creditApplyInfo)) {
            return null;
        }
        final CreditApplyBO creditApplyBO = JSON.parseObject(creditApplyInfo, CreditApplyBO.class);
        ApiBusinessTypeEnum businessType = Optional.ofNullable(creditApplyBO.getCreditApplyExtendFacts())
                .map(CreditApplyExtendFacts::getBusinessTypeEnum)
                .orElse(null);
        Integer creditLimit = Optional.ofNullable(creditApplyBO.getCreditApplyExtendFacts())
                .map(CreditApplyExtendFacts::getCreditLimit)
                .orElse(null);
        if (businessType == null || creditLimit == null) {
            return null;
        }
        if (!Objects.equals(businessType, ApiBusinessTypeEnum.API_LIGHT)) {
            return 0;
        }
        return creditLimit;
    }

    /**
     * 转换业务类型
     *
     * @param creditApplyInfo creditApplyInfo
     * @return 业务类型
     */
    @Named("mapBusinessType")
    default String mapBusinessType(String creditApplyInfo) {
        if (StringUtils.isNotBlank(creditApplyInfo)) {
            final CreditApplyBO creditApplyBO = JSON.parseObject(creditApplyInfo, CreditApplyBO.class);
            return Optional.ofNullable(creditApplyBO.getCreditApplyExtendFacts())
                    .map(CreditApplyExtendFacts::getBusinessTypeEnum)
                    .map(ApiBusinessTypeEnum::name)
                    .orElse(null);
        }
        return null;
    }

    /**
     * 转换进件申请记录状态
     * INIT            ("提交初始化"),
     * SUBMITING       ("提交处理中"),
     * SUBMIT_SUCCESS  ("提交成功"),
     * SUBMIT_FAIL     ("提交失败");
     *
     * @param creditApplyStatus creditApplyStatus
     * @return String
     */
    default String mapUserApplyLogStatus(CreditApplyStatus creditApplyStatus) {
        if (creditApplyStatus != null) {
            switch (creditApplyStatus) {
                case INIT:
                    return CreditApplyStatus.INIT.name();
                case PROCESSING:
                case PRE_PROCESSING:
                    return "SUBMITING";
                case SUBMIT_SUCCESS:
                case AUDITING:
                case ACCEPTED:
                case DENIED:
                    return CreditApplyStatus.SUBMIT_SUCCESS.name();
                case SUBMIT_FAIL:
                    return CreditApplyStatus.SUBMIT_FAIL.name();
                default:
                    return null;
            }
        }
        return null;
    }


    /**
     * 转换进件记录状态
     * AUDITING       ("进件审核中"),
     * ACCEPTED       ("审核通过"),
     * DENIED         ("审核拒绝"),
     *
     * @param creditApplyStatus creditApplyStatus
     * @return String
     */
    default String mapUserApplyStatus(CreditApplyStatus creditApplyStatus) {
        if (creditApplyStatus != null) {
            switch (creditApplyStatus) {
                case AUDITING:
                    return CreditApplyStatus.AUDITING.name();
                case ACCEPTED:
                    return CreditApplyStatus.ACCEPTED.name();
                case DENIED:
                    return CreditApplyStatus.DENIED.name();
                default:
                    return null;
            }
        }
        return null;
    }

    /**
     * 映射授信申请状态
     *
     * @param userApplyStatus 授信申请状态
     * @return 进件状态
     */
    @Named("mapCreditApplyStatus")
    default CreditApplyStatus mapCreditApplyStatus(String userApplyStatus) {
        if (StringUtils.isBlank(userApplyStatus)) {
            return null;
        }
        switch (userApplyStatus) {
            case "AUDITING":
                return CreditApplyStatus.AUDITING;
            case "ACCEPTED":
                return CreditApplyStatus.ACCEPTED;
            case "DENIED":
                return CreditApplyStatus.DENIED;
            case "SUBMIT_SUCCESS":
                return CreditApplyStatus.SUBMIT_SUCCESS;
            case "SUBMIT_FAIL":
                return CreditApplyStatus.SUBMIT_FAIL;
            case "SUBMITING":
                return CreditApplyStatus.PROCESSING;
            case "INIT":
                return CreditApplyStatus.INIT;
            default:
                return null;
        }
    }

    /**
     * 获取资产渠道业务类型
     *
     * @param firstBusType 首次审核类型
     * @return 资产渠道业务类型
     */
    default ApiBusinessTypeEnum mapApiBusinessTypeEnum(String firstBusType) {
        if (StringUtils.isBlank(firstBusType)) {
            return null;
        }
        switch (firstBusType) {
            case "API_ASSET":
                return ApiBusinessTypeEnum.API_ASSET;
            case "API_LIGHT":
                return ApiBusinessTypeEnum.API_LIGHT;
            default:
                return null;
        }
    }

    /**
     * 转换审核状态
     *
     * @param creditApplyInfo creditApplyInfo
     * @return 审核状态
     */
    @Named("mapCreditAuditStatus")
    default CreditAuditStatus mapCreditAuditStatus(String creditApplyInfo) {
        if (StringUtils.isNotBlank(creditApplyInfo)) {
            final CreditApplyBO creditApplyBO = JSON.parseObject(creditApplyInfo, CreditApplyBO.class);
            return Optional.ofNullable(creditApplyBO.getCreditApplyExtendFacts())
                    .map(CreditApplyExtendFacts::getCreditAuditStatus)
                    .orElse(null);
        }
        return null;
    }

}