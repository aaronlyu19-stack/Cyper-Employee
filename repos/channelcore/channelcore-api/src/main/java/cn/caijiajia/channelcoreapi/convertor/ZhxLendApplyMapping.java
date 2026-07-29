package cn.caijiajia.channelcoreapi.convertor;

import cn.caijiajia.channelcore.enums.SupplementSceneEnum;
import cn.caijiajia.channelcoreapi.api.controller.zhx.bean.*;
import cn.caijiajia.channelcoreapi.constants.applycenter.CreditAuditStatus;
import cn.caijiajia.channelcoreapi.constants.applycenter.TradEngineContactType;
import cn.caijiajia.channelcoreapi.constants.credit.*;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import cn.caijiajia.channelcoreapi.constants.user.UserStatus;
import cn.caijiajia.channelcoreapi.domain.applycenter.CreditApplyAuditBO;
import cn.caijiajia.channelcoreapi.domain.applycenter.CreditApplySubmitBO;
import cn.caijiajia.channelcoreapi.domain.card.BindCardInfoBO;
import cn.caijiajia.channelcoreapi.domain.credit.*;
import cn.caijiajia.channelcoreapi.domain.lend.LeLendSubmitBO;
import cn.caijiajia.channelcoreapi.domain.lend.LeLendSubmitResultBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.domain.lend.SyncLendResultBO;
import cn.caijiajia.channelcoreapi.domain.user.UserBO;
import cn.caijiajia.channelcoreapi.domain.user.UserCloseBo;
import cn.caijiajia.channelcoreapi.processor.lend.zhx.ZhxLendApplyContext;
import cn.caijiajia.customercenter.base.enums.CertificateType;
import cn.caijiajia.customercenter.base.enums.ContactRelationEnum;
import cn.caijiajia.tradengine.apply.common.bo.*;
import cn.caijiajia.tradengine.apply.common.constant.ApplyEducationEnum;
import cn.caijiajia.tradengine.apply.common.constant.ApplyMarriageEnum;
import cn.caijiajia.tradengine.apply.common.req.ApplyReq;
import cn.caijiajia.tradengine.apply.common.req.AuditSyncReq;
import cn.caijiajia.tradengine.apply.common.req.CustomerSupplementReq;
import cn.caijiajia.tradengine.apply.common.resp.AccountSyncResp;
import cn.caijiajia.tradengine.apply.common.resp.ApplyResp;
import cn.caijiajia.tradengine.common.constants.CodeEnum;
import cn.caijiajia.tradengine.lend.common.req.GuaranteeLendSubmitReq;
import cn.caijiajia.tradengine.lend.common.req.GuaranteelendConfirmReq;
import cn.caijiajia.tradengine.lend.common.req.LendCardInfoReq;
import cn.caijiajia.tradengine.lend.common.resp.GuaranteeLendConfirmResp;
import cn.caijiajia.tradengine.lend.common.resp.GuaranteeLendSubmitResp;
import cn.caijiajia.user.common.channeluser.resp.ChannelUserResp;
import cn.caijiajia.user.common.resp.UserRegistryResp;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.EnumUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.*;

import static cn.caijiajia.tradengine.lend.common.constant.LendStatus.*;

/**
 * <pre>
 * 进件参数对象转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/24
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        imports = {Optional.class, ApplyEducationEnum.class, ApplyMarriageEnum.class},
        uses = CommonMapping.class)
public interface ZhxLendApplyMapping {

    /**
     * 扩展信息中渠道用户ID的key
     */
    String EXT_KEY_CHANNEL_UID = "api_channel_uid";

    ZhxLendApplyMapping INSTANCE = Mappers.getMapper(ZhxLendApplyMapping.class);

    /**
     * 构建包含渠道用户ID的扩展信息Map
     * <p>如果cuid为空，则不添加到扩展信息中</p>
     *
     * @param cuid 渠道用户ID
     * @return 包含api_channel_uid的扩展信息Map，如果cuid为空则返回空Map
     */
    default Map<String, Object> buildExtInfoWithCuid(String cuid) {
        Map<String, Object> extendInfo = new HashMap<>();
        Optional.ofNullable(cuid)
                .filter(StringUtils::isNotBlank)
                .ifPresent(id -> extendInfo.put(EXT_KEY_CHANNEL_UID, id));
        return extendInfo;
    }

    @Mappings({
            // 主映射规则
            @Mapping(target = "creditApplyBO", source = "creditApplyInfo"),
            @Mapping(target = "lendSubmitBO", source = "lendApplyInfo"),
            @Mapping(target = "creditApplyBO.channel", source = "channel"),
            @Mapping(target = "lendSubmitBO.channel", source = "channel"),
            @Mapping(target = "creditApplyBO.applySerial", source = "applySerial"),
            @Mapping(target = "lendSubmitBO.channelLendSerial", source = "applySerial"),
            @Mapping(target = "lendSubmitBO.channelLoanId", source = "applySerial"),
            @Mapping(target = "creditApplyBO.cuid", source = "cuid"),
            @Mapping(target = "lendSubmitBO.cuid", source = "cuid"),
            @Mapping(target = "creditApplyBO.creditType", source = "creditType")
    })
    ZhxLendApplyContext convertGuaranteeApplyContext(
            ZhxLendApplyReq creditApplyReq);

    // 后置处理：设置 UUID 依赖字段
    @AfterMapping
    default void afterMapping(
            ZhxLendApplyReq source,
            @MappingTarget ZhxLendApplyContext context) {

        String innerSerial = UUID.randomUUID().toString();
        context.setInnerSerial(innerSerial);

        if (context.getCreditApplyBO() != null) {
            context.getCreditApplyBO().setLawId(innerSerial);
        }
        if (context.getLendSubmitBO() != null) {
            context.getLendSubmitBO().setLendSerial(innerSerial);

        }
    }

    @Mappings({
            @Mapping(target = "creditStatus", source = "creditApplyBO.creditApplyStatus", qualifiedByName = "convertZhxCreditStatus"),
            @Mapping(target = "lendStatus", source = "lendSubmitBO.lendStatus", qualifiedByName = "convertZhxLendStatus"),
            @Mapping(target = "applySerial", expression = "java(creditApplyBO.getApplySerial())"),
            @Mapping(target = "uid", source = "creditApplyBO.uid"), // 明确来源字段（直接字段访问）
            @Mapping(target = "code", source = "lendSubmitBO.code.code"),
            @Mapping(target = "msg", source = "lendSubmitBO.msg"),
    })
    ZhxLendApplyResp convertGuaranteeApplyResponse(CreditApplyBO creditApplyBO, LendSubmitBO lendSubmitBO);


    /**
     * 状态转换
     *
     * @param creditApplyStatus 状态转换
     * @return String
     */
    @Named("convertZhxCreditStatus")
    default ZhxCreditStatus convertZhxCreditStatus(CreditApplyStatus creditApplyStatus) {
        return Optional.ofNullable(creditApplyStatus).map(ZhxCreditStatus::getByInnerStatus).orElse(null);
    }

    /**
     * 状态转换
     *
     * @param lendStatus 状态转换
     * @return String
     */
    @Named("convertZhxLendStatus")
    default ZhxLendStatus convertZhxLendStatus(LendStatus lendStatus) {
        return Optional.ofNullable(lendStatus).map(ZhxLendStatus::getByInnerStatus).orElse(null);
    }

    @Mappings({
            @Mapping(target = "result", source = "status", qualifiedByName = "convertCreditAuditStatus"),
    })
    CreditApplyAuditBO convertCreditApplyAuditBO(ZhxCreditSyncReq zhxCreditSyncReq);

    @Mappings({
            @Mapping(target = "lendStatus", source = "status", qualifiedByName = "convertLendAuditStatus"),
    })
    SyncLendResultBO convertSyncLendResultBO(ZhxLendSyncReq syncLendResultBO);

    /**
     * 进件请求对象转换
     *
     * @param creditApplyBO 进件对象
     * @return ApplyReq
     */
    @Mappings({
            @Mapping(target = "applyChannel", source = "channel"),
            @Mapping(target = "applyInfoBO", source = "creditApplyBO", qualifiedByName = "convertApplyInfoBO"),
            @Mapping(target = "extendInfo", source = "creditApplyBO", qualifiedByName = "convertCreditApplyExtendFacts"),
    })
    ApplyReq toCreditApplyReq(CreditApplyBO creditApplyBO);
 
    
    /**
     * 状态转换
     *
     * @param zhxCreditStatus 状态转换
     * @return String
     */
    @Named("convertCreditAuditStatus")
    default CreditAuditStatus convertCreditAuditStatus(ZhxCreditStatus zhxCreditStatus) {
        return Optional.ofNullable(zhxCreditStatus).map(e -> EnumUtil.fromString(CreditAuditStatus.class, e.name())).orElse(null);
    }

    /**
     * 状态转换
     *
     * @param zhxLendStatus 状态转换
     * @return String
     */
    @Named("convertLendAuditStatus")
    default LendStatus convertLendAuditStatus(ZhxLendStatus zhxLendStatus) {
        return Optional.ofNullable(zhxLendStatus).map(e -> EnumUtil.fromString(LendStatus.class, e.name())).orElse(null);
    }


    /**
     * 进件对象转换
     *
     * @param creditApplyBO 进件对象
     * @return ApplyInfoBO
     */
    @Mappings({
            @Mapping(target = "userBaseInfoBO", source = "userBaseInfo", qualifiedByName = "convertUserBaseInfo"),
            @Mapping(target = "identificationInfoBO", source = "identificationInfo", qualifiedByName = "convertIdentificationInfoBO"),
            @Mapping(target = "contactInfoList", source = "contactInfo", qualifiedByName = "convertContactInfoBO"),
            @Mapping(target = "lbsInfoBO", source = "lbsInfo", qualifiedByName = "convertLBSInfoBO"),
    })
    @Named("convertApplyInfoBO")
    ApplyInfoBO convertApplyInfoBO(CreditApplyBO creditApplyBO);

    /**
     * 工作类型对象转换
     *
     * @param workType 工作类型对象
     * @return String
     */
    @Named("convertWorkType")
    default String convertWorkType(WorkType workType) {
        return Optional.ofNullable(workType).map(WorkType::getDesc).orElse(null);
    }

    /**
     * 月收入对象转换
     *
     * @param monthlyIncome 月收入对象
     * @return String
     */
    @Named("convertMonthlyIncome")
    default String convertMonthlyIncome(MonthlyIncomeLever monthlyIncome) {
        return Optional.ofNullable(monthlyIncome).map(MonthlyIncomeLever::getDesc).orElse(null);
    }

    /**
     * 居住类型对象转换
     *
     * @param residenceType 居住类型
     * @return String
     */
    @Named("convertResidenceType")
    default String convertResidenceType(ResidenceType residenceType) {
        return Optional.ofNullable(residenceType).map(ResidenceType::getDesc).orElse(null);
    }

    /**
     * 性别对象转换
     *
     * @param gender 性别对象
     * @return String
     */
    @Named("convertGender")
    default String convertGender(Gender gender) {
        return Optional.ofNullable(gender).map(Gender::getDesc).orElse(null);
    }

    /**
     * 学历对象转换
     *
     * @param education 学历对象
     * @return ApplyEducationEnum
     */
    @Named("convertApplyEducationEnum")
    default ApplyEducationEnum convertApplyEducationEnum(Education education) {
        return Optional.ofNullable(education)
                .map(Education::getZhxApplyEducationEnum)
                .orElse(null);

    }

    /**
     * 职业转换
     *
     * @param profession 职业对象
     * @return Profession
     */
    @Named("convertApplyProfessionEnum")
    default cn.caijiajia.tradengine.apply.common.constant.Profession convertApplyProfessionEnum(Profession profession) {
        return Optional.ofNullable(profession)
                .map(Profession::getProfession)
                .orElse(null);
    }

    /**
     * 婚姻对象转换
     *
     * @param marriage 婚姻对象
     * @return ApplyMarriageEnum
     */
    @Named("convertApplyMarriageEnum")
    default ApplyMarriageEnum convertApplyMarriageEnum(Marriage marriage) {
        return Optional.ofNullable(marriage)
                .map(e -> EnumUtil.fromString(ApplyMarriageEnum.class, e.getApplyMarriageEnum().name()))
                .orElse(null);
    }

    /**
     * 进件申请扩展对象转换，将扩展字段拍平并添加渠道用户ID
     * <p>功能说明：</p>
     * <ul>
     *     <li>将CreditApplyExtendFacts对象转换为Map</li>
     *     <li>拍平creditCoreData和channelParam字段</li>
     *     <li>添加渠道用户ID到扩展信息中</li>
     * </ul>
     *
     * @param creditApplyBO 进件对象，包含用户信息和扩展字段
     * @return 扁平化后的扩展信息Map，包含api_channel_uid字段（如果cuid不为空）
     */
    @Named("convertCreditApplyExtendFacts")
    default Map<String,Object> convertCreditApplyExtendFacts(CreditApplyBO creditApplyBO) {
        final CreditApplyExtendFacts creditApplyExtendFacts = creditApplyBO.getCreditApplyExtendFacts();
        final Map<String, Object> extInfo = Optional.ofNullable(creditApplyExtendFacts).map(facts -> {
            Map<String, Object> extendFacts = BeanUtil.beanToMap(facts, false, true);
            //拍平存在扩展字段
            Map<String, Object> creditCoreData = facts.getCreditCoreData();
            Map<String, Object> channelParam = facts.getChannelParam();
            if (creditCoreData != null) {
                extendFacts.putAll(creditCoreData);
                extendFacts.remove("creditCoreData");
            }
            if (channelParam != null) {
                extendFacts.putAll(channelParam);
                extendFacts.remove("channelParam");
            }
            return extendFacts;
        }).orElseGet(HashMap::new);

        // 添加渠道用户ID（空值防护）
        Optional.ofNullable(creditApplyBO.getCuid())
                .filter(StringUtils::isNotBlank)
                .ifPresent(cuid -> extInfo.put(EXT_KEY_CHANNEL_UID, cuid));

        return extInfo;
    }
    
    /**
     * 用户基本信息对象转换
     *
     * @param userBasicInfoBO 用户基本信息对象
     * @return UserBaseInfoBO
     */
    @Named("convertUserBaseInfo")
    default UserBaseInfoBO convertUserBaseInfo(UserBaseInfo userBasicInfoBO) {
        String gender = Optional.ofNullable(userBasicInfoBO.getGender()).map(Gender::getDesc).orElse(null);
        UserBaseInfoBO userBaseInfoBO = new UserBaseInfoBO();
        userBaseInfoBO.setGender(gender);
        userBaseInfoBO.setName(userBasicInfoBO.getName());
        userBaseInfoBO.setCertificateType(CertificateType.ID_CARD.getDesc());
        userBaseInfoBO.setCertificateNo(userBasicInfoBO.getIdentificationNo());
        userBaseInfoBO.setMobile(userBasicInfoBO.getMobile());
        ApplyEducationEnum applyEducationEnum = convertApplyEducationEnum(userBasicInfoBO.getEducation());
        userBaseInfoBO.setEducationEnum(applyEducationEnum);
        userBaseInfoBO.setEmail(userBasicInfoBO.getEmail());
        ApplyMarriageEnum applyMarriageEnum = convertApplyMarriageEnum(userBasicInfoBO.getMarriage());
        userBaseInfoBO.setMarriageEnum(applyMarriageEnum);
        userBaseInfoBO.setBirthDay(userBasicInfoBO.getBirthDay());
        userBaseInfoBO.setWorkCompanyName(userBasicInfoBO.getCompanyName());
        String residenceType = convertResidenceType(userBasicInfoBO.getResidenceType());
        userBaseInfoBO.setResidenceStatus(residenceType);
        userBaseInfoBO.setProfession(convertApplyProfessionEnum(userBasicInfoBO.getProfession()));
        return userBaseInfoBO;
    }

    /**
     * 身份证对象转换
     *
     * @param identificationInfo 身份证对象
     * @return IdentificationInfoBO
     */
    @Mappings({
            @Mapping(target = "certificateValidFrom", source = "validDate", qualifiedByName = "getCertificateValidFrom"),
            @Mapping(target = "certificateValidTo", source = "validDate", qualifiedByName = "getCertificateValidTo"),
            @Mapping(target = "idCardFront", ignore = true),
            @Mapping(target = "idCardBack", ignore = true)

    })
    @Named("convertIdentificationInfoBO")
    IdentificationInfoBO convertIdentificationInfoBO(IdentificationInfo identificationInfo);

    @Named("getCertificateValidTo")
    default String getCertificateValidTo(String validDate) {
        if (StringUtils.isBlank(validDate)) {
            return null;
        }
        String[] split = validDate.split("-");
        return split.length == 2 ? split[1] : null;
    }

    @Named("getCertificateValidFrom")
    default String getCertificateValidFrom(String validDate) {
        if (StringUtils.isBlank(validDate)) {
            return null;
        }
        String[] split = validDate.split("-");
        return split.length == 2 ? split[0] : null;
    }


    /**
     * 关系对象转换
     *
     * @param relation 关系
     * @return String
     */
    @Named("convertRelation")
    default ContactRelationEnum convertRelation(Relation relation) {
        return Optional.ofNullable(relation).map(Relation::name).map(ContactRelationEnum::valueOf).orElse(null);
    }

    /**
     * 联系人对象转换
     *
     * @param contactInfo 联系人对象
     * @return ContactInfoBO
     */
    @Named("convertContactInfoBO")
    default List<ContactInfoBO> convertContactInfoBO(ContactInfo contactInfo) {
        List<ContactInfoBO> contactInfoBOList = new ArrayList<>();
        if (contactInfo != null) {
            if (StringUtils.isNotBlank(contactInfo.getCloseMobile())) {
                ContactInfoBO contactInfoBO = convertContactInfo(contactInfo.getCloseMobile(), contactInfo.getContactRelFst(), contactInfo.getCloseName(), 1);
                contactInfoBOList.add(contactInfoBO);
            }
            if (StringUtils.isNotBlank(contactInfo.getCommonMobile())) {
                ContactInfoBO contactInfoBO = convertContactInfo(contactInfo.getCommonMobile(), contactInfo.getContactRelSec(), contactInfo.getCommonName(),2);
                contactInfoBOList.add(contactInfoBO);
            }
        }
        return contactInfoBOList;
    }

    @Named("convertContactInfo")
    default ContactInfoBO convertContactInfo(String mobile, Relation relation, String contactName, int i) {
        ContactInfoBO contactInfoBO = new ContactInfoBO();
        contactInfoBO.setContactName(contactName);
        contactInfoBO.setContactMobile(mobile);
        ContactRelationEnum applyEducationEnum = convertRelation(relation);
        contactInfoBO.setContactRelation(applyEducationEnum);
        contactInfoBO.setContactOrder((byte) i);
        contactInfoBO.setContactType("一般联系人");
        return contactInfoBO;

    }


    /**
     * LBS对象转换
     *
     * @param lbsInfo LBS对象
     * @return LBSInfoBO
     */
    @Named("convertLBSInfoBO")
    LBSInfoBO convertLBSInfoBO(LbsInfo lbsInfo);

    /**
     * 设备对象转换
     *
     * @param deviceInfo 设备对象
     * @return DeviceInfoBO
     */
    @Named("convertDeviceInfoBO")
    DeviceInfoBO convertDeviceInfoBO(DeviceInfo deviceInfo);

    /**
     * 进件提交响应对象转换
     *
     * @param applyResp 进件提交响应对象
     * @return CreditApplySubmitBO
     */
    @Mappings({
        @Mapping(target = "errorCode", source = "errorCode" , qualifiedByName = "convertTradengineChanelApplyCode"),
    })
    CreditApplySubmitBO convertCreditApplySubmitBO(ApplyResp applyResp);
    
    @Named("convertTradengineChanelApplyCode")
    default String convertTradengineChanelApplyCode (String errorCode) {
    	return Optional.ofNullable(errorCode).map(code -> {
    		boolean anyMatch = Arrays.asList(CodeEnum.PARAMETER_VALIDATE_ERROR.getCode(),CodeEnum.IMAGE_TOO_MUCH.getCode())
    		.stream().anyMatch( co -> String.valueOf(co).equals(errorCode));
    		return anyMatch?"E_C_3":code;
    	}).orElse(errorCode);
    }

    /**
     * 渠道借款提交参数转换
     * @param leLendSubmitBO 借款提交参数
     * @return GuaranteeLendSubmitReq
     */
    @Mappings({
            @Mapping(target = "assetId", source = "assetProductId"),
            @Mapping(target = "applyTime", source = "lentTime"),
            @Mapping(target = "lendPurpose", source = "purpose"),
            @Mapping(target = "extField", source = "leLendSubmitBO", qualifiedByName = "convertLendSubmitExtfield"),
            @Mapping(target = "cardInfo", source = "bindCardInfo", qualifiedByName = "convertCardInfo")
    })
    GuaranteeLendSubmitReq convertToLendSubmitReq(LeLendSubmitBO leLendSubmitBO);

    @Named("convertCardInfo")
    @Mappings({
            @Mapping(target = "cardNo", source = "cardNo"),
            @Mapping(target = "mobile", source = "mobile"),
            @Mapping(target = "name", source = "userName"),
            @Mapping(target = "certificateNo", source = "identificationNo"),
            @Mapping(target = "cardType", source = "cardType")
    })
    LendCardInfoReq convertCardInfo(BindCardInfoBO bindCardInfoBO);

    /**
     * 渠道借款提交参数扩展字段转换
     * <p>功能说明：</p>
     * <ul>
     *     <li>提取extField中的channelParam字段</li>
     *     <li>将特定的额度相关字段合并到channelParam中</li>
     *     <li>添加渠道用户ID到扩展信息</li>
     * </ul>
     *
     * @param leLendSubmitBO 借款提交参数，包含扩展字段和渠道用户ID
     * @return 处理后的扩展信息Map，包含api_channel_uid和channelParam相关字段
     */
	@Named("convertLendSubmitExtfield")
    default Map<String,Object> convertLendSubmitExtfield(LeLendSubmitBO leLendSubmitBO) {
        final Map<String, Object> extField = leLendSubmitBO.getExtField();
        final Map<String, Object> extendInfo = Optional.ofNullable(extField).map(fieldMap -> {
            Object channelParamObj = fieldMap.get("channelParam");
            Map<String, Object> channelParam = new HashMap<>();
            if (channelParamObj instanceof Map) {
                channelParam.putAll((Map<String, Object>) channelParamObj);
            }
            Optional.ofNullable(fieldMap.get("api_appen_lend_available_limit"))
                    .ifPresent(v -> channelParam.put("api_appen_lend_available_limit", v));
            Optional.ofNullable(fieldMap.get("api_appen_lend_credit_limit"))
                    .ifPresent(v -> channelParam.put("api_appen_lend_credit_limit", v));

            return channelParam;
        }).orElseGet(HashMap::new);

        // 添加渠道用户ID（空值防护）
        Optional.ofNullable(leLendSubmitBO.getCuid())
                .filter(StringUtils::isNotBlank)
                .ifPresent(cuid -> extendInfo.put(EXT_KEY_CHANNEL_UID, cuid));

        return extendInfo;
    }

    LeLendSubmitResultBO convertToLeLendSubmitResultBO(GuaranteeLendSubmitResp lendSubmitResp);

    /**
     * 进件同步请求对象转换
     *
     * @param creditApplyAuditBO 进件同步请求对象
     * @return AuditSyncReq
     */
    @Mappings({
            @Mapping(target = "errCode", source = "errorCode"),
            @Mapping(target = "status", source = "result"),
            @Mapping(target = "productCdList", source = "creditApplyAuditBO", qualifiedByName = "getProductCdList"),
            @Mapping(target = "extendInfo", source = "creditApplyAuditBO", qualifiedByName = "convertAuditSyncExtInfo")
    })
    AuditSyncReq toAuditSyncReq(CreditApplyAuditBO creditApplyAuditBO);

    /**
     * 进件同步请求扩展信息转换
     *
     * @param creditApplyAuditBO 进件同步请求对象
     * @return 包含渠道用户ID的扩展信息Map
     */
    @Named("convertAuditSyncExtInfo")
    default Map<String,Object> convertAuditSyncExtInfo(CreditApplyAuditBO creditApplyAuditBO) {
        return buildExtInfoWithCuid(creditApplyAuditBO.getCuid());
    }

    /**
     * 获取产品编码列表
     * @param creditApplyAuditBO 进件同步请求对象
     * @return 产品编码列表
     */
    @Named("getProductCdList")
    default List<LoanAccountBo> getProductCdList(CreditApplyAuditBO creditApplyAuditBO) {
        String assetId = creditApplyAuditBO.getAssetId();
        LoanAccountBo loanAccountBo = new LoanAccountBo();
        loanAccountBo.setProductCd("CREDIT_GUARANTEE");
        loanAccountBo.setAssetId(assetId);
        loanAccountBo.setChannel(creditApplyAuditBO.getChannel());
        return Collections.singletonList(loanAccountBo);
    }

    @Mappings({
            @Mapping(target = "reason", source = "failedReason"),
    })
    CreditApplyAuditBO toAuditSyncResp(AccountSyncResp accountSyncResp);

    /**
     * 同步放款结果转换
     * @param syncLendResultBO 同步放款结果
     * @return GuaranteeLendConfirmReq
     */
    @Mappings({
            @Mapping(target = "bizSerial", source = "lendSerial"),
            @Mapping(target = "status", source = "lendStatus", qualifiedByName = "convertLendStatus"),
            @Mapping(target = "extField", source = "syncLendResultBO", qualifiedByName = "convertGuaranteeLendConfirmExtInfo"),
    })
    GuaranteelendConfirmReq convertToSyncLendResult(SyncLendResultBO syncLendResultBO);

    /**
     * 渠道确认放款扩展参数转换
     *
     * @param syncLendResultBO 同步放款结果
     * @return 包含渠道用户ID的扩展信息Map
     */
    @Named("convertGuaranteeLendConfirmExtInfo")
    default Map<String,Object> convertGuaranteeLendConfirmExtInfo(SyncLendResultBO syncLendResultBO) {
        return buildExtInfoWithCuid(syncLendResultBO.getCuid());
    }

    /**
     * 渠道确认放款结果转换
     * @param lendStatus 放款结果
     * @return 渠道确认放款结果
     */
    @Named("convertLendStatus")
    default String convertLendStatus(LendStatus lendStatus) {
        if (lendStatus == LendStatus.SUCCESS) {
            return lent.name();
        } else if (lendStatus == LendStatus.FAILED) {
            return lendFailed.name();
        } else if (lendStatus == LendStatus.DENIED) {
            return rejected.name();
        }
        else {
            return null;
        }

    }

    SyncLendResultBO convertToSyncLendResultBO(GuaranteeLendConfirmResp resp);

    /**
     * 用户对象转换
     *
     * @param userVo userVo
     * @return UserBO
     */
    @Mapping(target = "status", source = "status", qualifiedByName = "mapUserStatus")
    UserBO convertUserBO(UserRegistryResp userVo);

    /**
     * 用户状态映射
     *
     * @param status status
     * @return UserStatus
     */
    @Named("mapUserStatus")
    default UserStatus mapUserStatus(String status) {
        if (StringUtils.isBlank(status)) {
            return null;
        }
        switch (status) {
            case "NORMAL":
                return UserStatus.NORMAL;
            case "NO_PASSWORD":
                return UserStatus.NO_PASSWORD;
            case "CLOSED":
                return UserStatus.CLOSED;
            case "CHANGE_MOBILE":
                return UserStatus.CHANGE_MOBILE;
            case "API_REPLACE":
                return UserStatus.API_REPLACE;
            case "MOBILE_INVALID":
                return UserStatus.MOBILE_INVALID;
            default:
                return null;
        }
    }

    CreditSupplementInfoBo convertZhxSupplementApplyReq(ZhxSupplementApplyReq zhxSupplementApplyReq);

    default CustomerSupplementReq convertCustomerSupplementReq(CreditSupplementInfoBo supplementInfoBo) {
        UserBaseInfo userBaseInfo = supplementInfoBo.getUserBaseInfo();
        IdentificationInfo identificationInfo = supplementInfoBo.getIdentificationInfo();
        UserBaseInfoBO userBaseInfoBO = convertUserBaseInfo(userBaseInfo);
        IdentificationInfoBO identificationInfoBO = convertIdentificationInfoBO(identificationInfo);
        CustomerSupplementReq customerSupplementReq = convertCustomerSupplementReq(userBaseInfoBO, identificationInfoBO);
        customerSupplementReq.setBizSerial(supplementInfoBo.getBizSerial());
        customerSupplementReq.setUid(supplementInfoBo.getUid());
        customerSupplementReq.setScene(supplementInfoBo.getSupplementSceneEnum().name());
        customerSupplementReq.setChannel(supplementInfoBo.getChannel());
        if(supplementInfoBo.getLbsInfo() != null) {
            customerSupplementReq.setProvince(supplementInfoBo.getLbsInfo().getProvince());
            customerSupplementReq.setCity(supplementInfoBo.getLbsInfo().getCity());
            customerSupplementReq.setCountryTown(supplementInfoBo.getLbsInfo().getCountryTown());
            customerSupplementReq.setLongitude(supplementInfoBo.getLbsInfo().getParallel());
            customerSupplementReq.setMarriage(supplementInfoBo.getLbsInfo().getMeridian());
        }
        return customerSupplementReq;
    }
    @Mappings({
            @Mapping(target = "name", source = "userBaseInfoBO.name"),
            @Mapping(target = "academic", expression = "java(Optional.ofNullable(userBaseInfoBO).map(UserBaseInfoBO::getEducationEnum).map(ApplyEducationEnum::getDesc).orElse(null))"),
            @Mapping(target = "marriage", expression = "java(Optional.ofNullable(userBaseInfoBO).map(UserBaseInfoBO::getMarriageEnum).map(ApplyMarriageEnum::getDesc).orElse(null))"),
            @Mapping(target = "workUnit", source = "userBaseInfoBO.workCompanyName"),
            @Mapping(target = "identAddress", source = "identificationInfoBO.identificationAddress")
    })
    CustomerSupplementReq convertCustomerSupplementReq(UserBaseInfoBO userBaseInfoBO, IdentificationInfoBO identificationInfoBO);

    /**
     * 用户信息变更转换
     * @param request 请求对象
     * @return bo
     */
    default UserCloseBo convertUserCloseIBo(UserCloseRegisterReq request) {
        UserCloseBo userCloseBo = new UserCloseBo();
        if (StringUtils.isBlank(request.getSerialNo())) {
            userCloseBo.setRequestSerial(cn.hutool.core.lang.UUID.randomUUID().toString());
        } else {
            userCloseBo.setRequestSerial(request.getSerialNo());
        }
        userCloseBo.setUid(request.getUid());
        userCloseBo.setChannel(request.getChannel());
        return userCloseBo;
    }

    UserCloseRegisterResponse convertUserCloseRegisterResponse(UserCloseBo userCloseBo);

    /**
     * 贷中补件转换
     *
     * @param lendSubmitBO 借款提交对象
     * @return 贷中补件请求对象
     */
    default CustomerSupplementReq convertToCustomerSupplementReq(LendSubmitBO lendSubmitBO) {
        UserBaseInfo userBaseInfo = lendSubmitBO.getUserBaseInfo();
        IdentificationInfo identificationInfo = lendSubmitBO.getIdentificationInfo();
        UserBaseInfoBO userBaseInfoBO = userBaseInfo == null ? null : convertUserBaseInfo(userBaseInfo);
        IdentificationInfoBO identificationInfoBO = convertIdentificationInfoBO(identificationInfo);
        CustomerSupplementReq customerSupplementReq = convertCustomerSupplementReq(userBaseInfoBO, identificationInfoBO);
        customerSupplementReq = customerSupplementReq == null ? new CustomerSupplementReq() : customerSupplementReq;
        customerSupplementReq.setBizSerial(lendSubmitBO.getLendSerial());
        customerSupplementReq.setUid(lendSubmitBO.getUid());
        customerSupplementReq.setScene(SupplementSceneEnum.LEND_SUPPLEMENT.name());
        customerSupplementReq.setChannel(lendSubmitBO.getChannel());
        LbsInfo lbsInfo = lendSubmitBO.getLbsInfo();
        if (lbsInfo != null) {
            customerSupplementReq.setProvince(lbsInfo.getProvince());
            customerSupplementReq.setCity(lbsInfo.getCity());
            customerSupplementReq.setCountryTown(lbsInfo.getCountryTown());
            customerSupplementReq.setLongitude(lbsInfo.getParallel());
            customerSupplementReq.setMarriage(lbsInfo.getMeridian());
        }
        List<ContactInfoBO> contactInfoBOList = convertContactInfo(lendSubmitBO.getContactInfo());
        if (CollectionUtils.isNotEmpty(contactInfoBOList)) {
            customerSupplementReq.setContactList(contactInfoBOList);
        }
        return customerSupplementReq;
    }

    /**
     * 联系人信息转换
     *
     * @param contactInfo 联系人信息
     * @return 联系人信息集合
     */
    default List<ContactInfoBO> convertContactInfo(ContactInfo contactInfo) {
        if (contactInfo == null
                || StringUtils.isAnyBlank(contactInfo.getCloseName(),
                contactInfo.getCloseMobile(),
                contactInfo.getCommonName(),
                contactInfo.getCommonMobile())
                || ObjectUtils.anyNull(contactInfo.getContactRelFst(), contactInfo.getContactRelSec())) {
            return Collections.emptyList();
        }
        List<ContactInfoBO> contactList = new ArrayList<>();
        ContactInfoBO closeContact = new ContactInfoBO();
        closeContact.setContactType(TradEngineContactType.EMERGENCY_CONTACT.getType());
        closeContact.setContactName(contactInfo.getCloseName());
        closeContact.setContactMobile(contactInfo.getCloseMobile());
        closeContact.setContactRelation(convertContactRelationEnum(contactInfo.getContactRelFst()));
        closeContact.setContactOrder((byte) 1);
        contactList.add(closeContact);

        ContactInfoBO commonContact = new ContactInfoBO();
        commonContact.setContactType(TradEngineContactType.COMMON_CONTACT.getType());
        commonContact.setContactName(contactInfo.getCommonName());
        commonContact.setContactMobile(contactInfo.getCommonMobile());
        commonContact.setContactRelation(convertContactRelationEnum(contactInfo.getContactRelSec()));
        commonContact.setContactOrder((byte) 2);
        contactList.add(commonContact);
        return contactList;
    }

    /**
     * 联系人关系转换
     *
     * @param relation API联系人关系
     * @return tradengine联系人关系
     */
    default ContactRelationEnum convertContactRelationEnum(Relation relation) {
        if (relation == null) {
            return null;
        }
        for (ContactRelationEnum value : ContactRelationEnum.values()) {
            if (Objects.equals(value.name(), relation.name())) {
                return value;
            }
        }
        return null;
    }

    /**
     * 渠道用户信息转换
     * @param channelUserResp 渠道用户信息
     * @return 用户信息
     */
    UserBO convertUserBO(ChannelUserResp channelUserResp);
}
