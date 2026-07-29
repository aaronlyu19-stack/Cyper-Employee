package cn.caijiajia.channelcoreapi.convertor;

import cn.caijiajia.applycenter.common.bo.apply.*;
import cn.caijiajia.applycenter.common.constant.ApplyEducationEnum;
import cn.caijiajia.applycenter.common.constant.ApplyMarriageEnum;
import cn.caijiajia.applycenter.common.constant.SceneEnum;
import cn.caijiajia.applycenter.common.req.api.ApplyReq;
import cn.caijiajia.applycenter.common.req.collect.CustomerContactDto;
import cn.caijiajia.applycenter.common.req.collect.CustomerReq;
import cn.caijiajia.applycenter.common.resp.ApplySubmitRecordResp;
import cn.caijiajia.applycenter.common.resp.api.ApplyResp;
import cn.caijiajia.applycenter.common.resp.audit.AuditStatusResp;
import cn.caijiajia.channelcoreapi.api.handler.bean.credit.CreditApplyReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.credit.CreditApplyResp;
import cn.caijiajia.channelcoreapi.constants.credit.*;
import cn.caijiajia.channelcoreapi.domain.applycenter.AuditStatusBO;
import cn.caijiajia.channelcoreapi.domain.applycenter.CreditApplyAuditBO;
import cn.caijiajia.channelcoreapi.domain.applycenter.CreditApplySubmitBO;
import cn.caijiajia.channelcoreapi.domain.credit.*;
import cn.caijiajia.channelcoreapi.domain.creditcore.LbsCreditBO;
import cn.caijiajia.channelcoreapi.domain.imagedata.ImageDataBO;
import cn.caijiajia.channelcoreapi.processor.credit.CreditApplyContext;
import cn.caijiajia.channelcoreapi.repository.po.FileRecord;
import cn.caijiajia.tradengine.apply.common.bo.ImgStoreInfoBo;
import cn.caijiajia.tradengine.apply.common.req.CustomerSupplementReq;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * <pre>
 * 进件参数对象转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/24
 */
@Mapper(builder = @Builder(disableBuilder = true),
        imports = {Optional.class, StringUtils.class, SceneEnum.class},
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = CommonMapping.class)
public interface CreditApplyMapping {

    CreditApplyMapping INSTANCE = Mappers.getMapper(CreditApplyMapping.class);

    /**
     * 进件扩展参数对象转换
     *
     * @param creditApplyExtendFacts 进件扩展参数对象
     * @return CreditApplyExtendFacts
     */
    CreditApplyExtendFacts convertCreditApplyExtend(CreditApplyReq.CreditApplyChannelExtendFacts creditApplyExtendFacts);

    /**
     * 进件请求对象转换
     *
     * @param creditApplyReq 进件请求对象
     * @return CreditApplyBO
     */
    @Mappings({
            @Mapping(target = "creditApplyExtendFacts", source = "creditApplyExtendFacts"),
            @Mapping(target = "applySerial", source = "channelCreditApplySerial"),
            @Mapping(target = "lawId", expression = "java(cn.caijiajia.channelcoreapi.util.RandomUtil.uuid())"),
            @Mapping(target = "channelAccountId", source = "channelAccountId"),
    })
    @Named("convertCreditApplyBO")
    CreditApplyBO convertCreditApplyBO(CreditApplyReq creditApplyReq);

    /**
     * 进件上下文对象转换
     *
     * @param creditApplyReq 进件请求对象
     * @return
     */
    @Mappings({
            @Mapping(target = "creditApplyBO", source = "creditApplyReq", qualifiedByName = "convertCreditApplyBO"),
            @Mapping(target = "applySerial", source = "channelCreditApplySerial"),
    })
    CreditApplyContext convertCreditApplyContext(CreditApplyReq creditApplyReq);

    /**
     * 进件响应对象转换
     *
     * @param creditApplyBO 进件对象
     * @return CreditApplyResp
     */
    @Mappings({
            @Mapping(target = "creditStatus", expression = "java(creditApplyBO.getCreditApplyStatus().getCreditStatus())"),
    })
    CreditApplyResp convertCreditApplyResponse(CreditApplyBO creditApplyBO);

    /**
     * 位置对象转换
     *
     * @param lbsInfo 位置对象
     * @return LbsCreditBO
     */
    @Mappings({
            @Mapping(target = "address", source = "detailAddress"),
    })
    LbsCreditBO convertLbsCreditBO(LbsInfo lbsInfo);

    /**
     * 影像件对象转换
     *
     * @param fileRecord 影像件对象
     * @return ImageInfo
     */
    @Mappings({
            @Mapping(target = "bucketName", source = "fileBucketName"),
            @Mapping(target = "fileName", source = "filePath"),
            @Mapping(target = "tag", source = "fileType"),
    })
    ImageInfo convertImageInfo(FileRecord fileRecord);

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
        return Optional.ofNullable(education).map(Education::getApplyEducationEnum).orElse(null);
    }

    /**
     * 婚姻对象转换
     *
     * @param marriage 婚姻对象
     * @return ApplyMarriageEnum
     */
    @Named("convertApplyMarriageEnum")
    default ApplyMarriageEnum convertApplyMarriageEnum(Marriage marriage) {
        return Optional.ofNullable(marriage).map(Marriage::getApplyMarriageEnum).orElse(null);
    }

    /**
     * 用户基本信息对象转换
     *
     * @param userBaseInfo 用户基本信息对象
     * @return UserBaseInfoBO
     */
    @Mappings({
            @Mapping(target = "workType", source = "workType", qualifiedByName = "convertWorkType"),
            @Mapping(target = "residenceType", source = "residenceType", qualifiedByName = "convertResidenceType"),
            @Mapping(target = "monthlyIncome", source = "monthlyIncome", qualifiedByName = "convertMonthlyIncome"),
            @Mapping(target = "sex", source = "gender", qualifiedByName = "convertGender"),
            @Mapping(target = "educationEnum", source = "education", qualifiedByName = "convertApplyEducationEnum"),
            @Mapping(target = "marriageEnum", source = "marriage", qualifiedByName = "convertApplyMarriageEnum"),
    })
    @Named("convertUserBaseInfoBO")
    UserBaseInfoBO convertUserBaseInfoBO(UserBaseInfo userBaseInfo);

    /**
     * 身份证对象转换
     *
     * @param identificationInfo 身份证对象
     * @return IdentificationInfoBO
     */
    @Mappings({
            @Mapping(target = "idCardFront", ignore = true),
            @Mapping(target = "idCardBack", ignore = true)
    })
    @Named("convertIdentificationInfoBO")
    IdentificationInfoBO convertIdentificationInfoBO(IdentificationInfo identificationInfo);

    /**
     * 关系对象转换
     *
     * @param relation 关系
     * @return String
     */
    @Named("convertRelation")
    default String convertRelation(Relation relation) {
        return Optional.ofNullable(relation).map(Relation::name).orElse(null);
    }

    /**
     * 联系人对象转换
     *
     * @param contactInfo 联系人对象
     * @return ContactInfoBO
     */
    @Mappings({
            @Mapping(target = "contactRelFst", source = "contactRelFst", qualifiedByName = "convertRelation"),
            @Mapping(target = "contactRelSec", source = "contactRelSec", qualifiedByName = "convertRelation")
    })
    @Named("convertContactInfoBO")
    ContactInfoBO convertContactInfoBO(ContactInfo contactInfo);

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
     * 进件对象转换
     *
     * @param creditApplyBO 进件对象
     * @return ApplyInfoBO
     */
    @Mappings({
            @Mapping(target = "userBaseInfoBO", source = "userBaseInfo", qualifiedByName = "convertUserBaseInfoBO"),
            @Mapping(target = "identificationInfoBO", source = "identificationInfo", qualifiedByName = "convertIdentificationInfoBO"),
            @Mapping(target = "contactInfoBO", source = "contactInfo", qualifiedByName = "convertContactInfoBO"),
            @Mapping(target = "lbsInfoBO", source = "lbsInfo", qualifiedByName = "convertLBSInfoBO"),
            @Mapping(target = "deviceInfoBO", source = "deviceInfo", qualifiedByName = "convertDeviceInfoBO"),
    })
    @Named("convertApplyInfoBO")
    ApplyInfoBO convertApplyInfoBO(CreditApplyBO creditApplyBO);

    /**
     * 进件请求对象转换
     *
     * @param creditApplyBO 进件对象
     * @return ApplyReq
     */
    @Mappings({
            @Mapping(target = "applyChannel", source = "channel"),
            @Mapping(target = "apiChannel", source = "channel"),
            @Mapping(target = "appName", constant = "api"),
            @Mapping(target = "applyInfoBO", source = "creditApplyBO", qualifiedByName = "convertApplyInfoBO"),
            @Mapping(target = "extendInfo", source = "creditApplyExtendFacts"),
            @Mapping(target = "applyTemplate", expression = "java(cn.caijiajia.applycenter.common.constant.ApplyTemplateEnum.valueOf(creditApplyBO.getChannel() + \"_APPLY\"))"),
    })
    ApplyReq toCreditApplyReq(CreditApplyBO creditApplyBO);

    /**
     * 进件提交响应对象转换
     *
     * @param applyResp 进件提交响应对象
     * @return CreditApplySubmitBO
     */
    CreditApplySubmitBO convertCreditApplySubmitBO(ApplyResp applyResp);

    /**
     * 进件审核响应对象转换
     *
     * @param applySubmitRecord 进件审核响应对象
     * @return CreditApplyAuditBO
     */
    @Mappings({
            @Mapping(target = "result", source = "auditStatus"),
    })
    CreditApplyAuditBO convertCreditApplyAuditBO(ApplySubmitRecordResp applySubmitRecord);

    /**
     * 进件申请信息转化为用户补充信息
     *
     * @param creditApplyBO 进件申请信息
     * @param imageDataBO   影像件信息
     * @param supplier      补充信息供应商
     * @return 用户补充信息
     */
    @Mapping(target = "uid", source = "creditApplyBO.uid")
    @Mapping(target = "channel", source = "creditApplyBO.channel")
    @Mapping(target = "scene", expression = "java(SceneEnum.CHANNEL_SUPPLEMENT.name())")
    @Mapping(target = "reason", expression = "java(SceneEnum.CHANNEL_SUPPLEMENT.getDesc())")
    @Mapping(target = "bizSerial", source = "creditApplyBO.lawId")
    @Mapping(target = "name", source = "creditApplyBO.userBaseInfo.name")
    @Mapping(target = "gender", source = "creditApplyBO.userBaseInfo.gender", qualifiedByName = "convertGender")
    @Mapping(target = "nationality", constant = "中国")
    @Mapping(target = "certificateType", constant = "IDENTIFICATION")
    @Mapping(target = "certificateNo", expression = "java(Optional.ofNullable(creditApplyBO)" +
            ".map(CreditApplyBO::getIdentificationInfo)" +
            ".map(IdentificationInfo::getIdentificationNo)" +
            ".orElse(Optional.ofNullable(creditApplyBO)" +
            ".map(CreditApplyBO::getUserBaseInfo).map(UserBaseInfo::getIdentificationNo).orElse(null)))")
    @Mapping(target = "nation", source = "creditApplyBO.identificationInfo.nation")
    @Mapping(target = "birthday", source = "creditApplyBO.userBaseInfo.birthDay")
    @Mapping(target = "identAddress", source = "creditApplyBO.identificationInfo.identificationAddress")
    @Mapping(target = "certificateValidFrom", expression = "java(extractValidDateFrom(creditApplyBO))")
    @Mapping(target = "certificateValidTo", expression = "java(extractValidDateTo(creditApplyBO))")
    @Mapping(target = "issueGroup", source = "creditApplyBO.identificationInfo.issueGroup")
    @Mapping(target = "certificateFrontImage", source = "imageDataBO.idCardFront")
    @Mapping(target = "certificateBackImage", source = "imageDataBO.idCardBack")
    // sampan TODO 2025/4/29: 活体AC没有入参，需要AC确认后，实现
    @Mapping(target = "supplier", source = "supplier")
    @Mapping(target = "professionDesc", source = "creditApplyBO.userBaseInfo.workType.desc")
    @Mapping(target = "residenceStatus", source = "creditApplyBO.userBaseInfo.residenceType.desc")
    @Mapping(target = "workUnit", source = "creditApplyBO.userBaseInfo.companyName")
    @Mapping(target = "mobile", source = "creditApplyBO.userBaseInfo.mobile")
    @Mapping(target = "marriage", source = "creditApplyBO.userBaseInfo.marriage.applyMarriageEnum.desc")
    @Mapping(target = "academic", source = "creditApplyBO.userBaseInfo.education.applyEducationEnum.desc")
    @Mapping(target = "income", source = "creditApplyBO.userBaseInfo.monthlyIncome.desc")
    @Mapping(target = "email", source = "creditApplyBO.userBaseInfo.email")
    @Mapping(target = "residentialDetailAddress", source = "creditApplyBO.userBaseInfo.residenceAddress")
    @Mapping(target = "address", source = "creditApplyBO.lbsInfo.detailAddress")
    @Mapping(target = "province", source = "creditApplyBO.lbsInfo.province")
    @Mapping(target = "city", source = "creditApplyBO.lbsInfo.city")
    @Mapping(target = "countryTown", source = "creditApplyBO.lbsInfo.countryTown")
    @Mapping(target = "meridian", source = "creditApplyBO.lbsInfo.meridian")
    @Mapping(target = "parallel", source = "creditApplyBO.lbsInfo.parallel")
    @Mapping(target = "contactList", expression = "java(creditApplyBO == null ? null : contactToCustomerContactDto(creditApplyBO.getUid(), creditApplyBO.getChannel(), creditApplyBO.getContactInfo()))")
    CustomerReq convertCustomerReq(CreditApplyBO creditApplyBO, ImageDataBO imageDataBO, String supplier);


    /**
     * 进件申请信息转化为用户补充信息
     *
     * @param creditApplyBO 进件申请信息
     * @param imageDataBO   影像件信息
     * @param supplier      补充信息供应商
     * @return 用户补充信息
     */
    @Mapping(target = "uid", source = "creditApplyBO.uid")
    @Mapping(target = "channel", source = "creditApplyBO.channel")
    @Mapping(target = "scene", expression = "java(SceneEnum.COMMON_SUPPLEMENT.name())")
    @Mapping(target = "reason", expression = "java(SceneEnum.COMMON_SUPPLEMENT.getDesc())")
    @Mapping(target = "bizSerial", source = "creditApplyBO.lawId")
    @Mapping(target = "name", source = "creditApplyBO.identificationInfo.name")
    @Mapping(target = "certificateType", constant = "身份证")
    @Mapping(target = "certificateNo", source = "creditApplyBO.identificationInfo.identificationNo")
    @Mapping(target = "nation", source = "creditApplyBO.identificationInfo.nation")
    @Mapping(target = "identAddress", source = "creditApplyBO.identificationInfo.identificationAddress")
    @Mapping(target = "certificateValidFrom", expression = "java(extractValidDateFrom(creditApplyBO))")
    @Mapping(target = "certificateValidTo", expression = "java(extractValidDateTo(creditApplyBO))")
    @Mapping(target = "issueGroup", source = "creditApplyBO.identificationInfo.issueGroup")
    @Mapping(target = "certificateFront", source = "imageDataBO.idCardFront")
    @Mapping(target = "certificateBack", source = "imageDataBO.idCardBack")
    @Mapping(target = "faceInfos", source = "imageDataBO.facePhoto")
    @BeanMapping(ignoreByDefault = true)
    CustomerSupplementReq convertCustomerSupplementReq(CreditApplyBO creditApplyBO, ImageDataBO imageDataBO, String supplier);

    /**
     * api 影像信息列表转换为 AC 影像信息列表
     *
     * @param imageInfo api 影像信息
     * @return AC 影像信息列表
     */
    default List<ImgStoreInfoBo> convertImgStoreInfoBoList(ImageInfo imageInfo) {
        return Lists.newArrayList(convertImgStoreInfoBo(imageInfo));
    }

    /**
     * api 影像信息 转换为 AC 影像信息
     *
     * @param imageInfo api 影像信息
     * @return AC 影像信息
     */
    @Mapping(target = "bucketName", source = "bucketName")
    @Mapping(target = "filePath", expression = "java(extractFilePath(imageInfo.getFileName()))")
    @Mapping(target = "fileName", expression = "java(extractFileName(imageInfo.getFileName()))")
    @BeanMapping(ignoreByDefault = true)
    ImgStoreInfoBo convertImgStoreInfoBo(ImageInfo imageInfo);

    /**
     * api 影像信息 转换为 AC 影像信息
     *
     * @param imageInfo api 影像信息
     * @return AC 影像信息
     */
    @Mapping(target = "filePath", expression = "java(extractFilePath(imageInfo.getFileName()))")
    @Mapping(target = "fileName", expression = "java(extractFileName(imageInfo.getFileName()))")
    ImageInfoBO convertImageInfoBO(ImageInfo imageInfo);

    /**
     * 联系人信息转换为 AC 联系人信息
     *
     * @param uid         用户id
     * @param channel     渠道
     * @param contactInfo 联系人信息
     * @return AC 联系人信息
     */
    default List<CustomerContactDto> contactToCustomerContactDto(String uid, String channel, ContactInfo contactInfo) {
        if (contactInfo == null) {
            return Collections.emptyList();
        }
        List<CustomerContactDto> customerContactDtoList = new ArrayList<>();
        if (StringUtils.isNoneBlank(contactInfo.getCloseName(), contactInfo.getCloseMobile(), contactInfo.getCommonName(), contactInfo.getCommonMobile())
                && ObjectUtils.allNotNull(contactInfo.getContactRelFst(), contactInfo.getContactRelSec())) {
            CustomerContactDto closeCustomerContactDto = new CustomerContactDto();
            closeCustomerContactDto.setUid(uid);
            closeCustomerContactDto.setChannel(channel);
            closeCustomerContactDto.setContactType("亲密联系人");
            closeCustomerContactDto.setContactName(contactInfo.getCloseName());
            closeCustomerContactDto.setContactMobile(contactInfo.getCloseMobile());
            closeCustomerContactDto.setContactRelation(Optional.ofNullable(contactInfo.getContactRelFst()).map(Relation::getDesc).orElse(null));
            closeCustomerContactDto.setContactOrder((byte) 1);
            customerContactDtoList.add(closeCustomerContactDto);

            CustomerContactDto commonCustomerContactDto = new CustomerContactDto();
            commonCustomerContactDto.setUid(uid);
            commonCustomerContactDto.setChannel(channel);
            commonCustomerContactDto.setContactType("一般联系人");
            commonCustomerContactDto.setContactName(contactInfo.getCommonName());
            commonCustomerContactDto.setContactMobile(contactInfo.getCommonMobile());
            commonCustomerContactDto.setContactRelation(Optional.ofNullable(contactInfo.getContactRelSec()).map(Relation::getDesc).orElse(null));
            commonCustomerContactDto.setContactOrder((byte) 2);
            customerContactDtoList.add(commonCustomerContactDto);
        }
        return customerContactDtoList;
    }

    /**
     * AC用户授信审核状态转换
     *
     * @param auditStatusResp AC 授信状态响应
     * @return AC 授信状态对象
     */
    AuditStatusBO convertAuditStatusBO(AuditStatusResp auditStatusResp);

    /**
     * 提取证件有效期起始日期
     *
     * @param creditApplyBO 进件申请信息
     * @return 有效期起始日期
     */
    @Named("extractValidDateFrom")
    default String extractValidDateFrom(CreditApplyBO creditApplyBO) {
        if (creditApplyBO == null) {
            return null;
        }
        return Optional.ofNullable(creditApplyBO.getIdentificationInfo())
                .map(IdentificationInfo::getValidDate)
                .filter(StringUtils::isNotBlank)
                .filter(v -> v.contains("-"))
                .map(v -> v.split("-", 2)[0]) // 限制split结果为2个元素
                .orElse(null);
    }

    /**
     * 提取证件有效期截止日期
     *
     * @param creditApplyBO 进件申请信息
     * @return 有效期截止日期
     */
    @Named("extractValidDateTo")
    default String extractValidDateTo(CreditApplyBO creditApplyBO) {
        if (creditApplyBO == null) {
            return null;
        }
        return Optional.ofNullable(creditApplyBO.getIdentificationInfo())
                .map(IdentificationInfo::getValidDate)
                .filter(StringUtils::isNotBlank)
                .filter(v -> v.contains("-"))
                .map(v -> {
                    String[] parts = v.split("-", 2);
                    return parts.length > 1 ? parts[1] : null;
                })
                .orElse(null);
    }

    /**
     * 从完整文件路径中提取目录路径
     *
     * @param fullPath 完整文件路径,如 "/path/to/file.jpg"
     * @return 目录路径,如 "/path/to";如果没有目录则返回 null
     */
    @Named("extractFilePath")
    default String extractFilePath(String fullPath) {
        if (StringUtils.isBlank(fullPath)) {
            return null;
        }

        // 统一处理Windows和Unix路径分隔符
        String normalizedPath = fullPath.replace('\\', '/');
        int lastSeparatorIndex = normalizedPath.lastIndexOf('/');

        if (lastSeparatorIndex == -1) {
            return null; // 没有路径分隔符,文件在当前目录
        }

        if (lastSeparatorIndex == 0) {
            return "/"; // 文件在根目录
        }

        return normalizedPath.substring(0, lastSeparatorIndex);
    }

    /**
     * 从完整文件路径中提取文件名
     *
     * @param fullPath 完整文件路径,如 "/path/to/file.jpg"
     * @return 文件名,如 "file.jpg";如果路径为空则返回 null
     */
    @Named("extractFileName")
    default String extractFileName(String fullPath) {
        if (StringUtils.isBlank(fullPath)) {
            return null;
        }

        // 统一处理Windows和Unix路径分隔符
        String normalizedPath = fullPath.replace('\\', '/');
        int lastSeparatorIndex = normalizedPath.lastIndexOf('/');

        if (lastSeparatorIndex == -1) {
            return normalizedPath; // 没有路径分隔符,整个字符串就是文件名
        }

        String fileName = normalizedPath.substring(lastSeparatorIndex + 1);
        return StringUtils.isNotBlank(fileName) ? fileName : null;
    }
}
