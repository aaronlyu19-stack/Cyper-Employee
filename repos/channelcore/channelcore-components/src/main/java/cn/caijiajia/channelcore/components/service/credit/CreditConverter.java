package cn.caijiajia.channelcore.components.service.credit;


import cn.caijiajia.channelcore.components.domain.credit.*;
import cn.caijiajia.channelcore.components.domain.file.FileInfo;
import cn.caijiajia.channelcore.components.domain.file.FileInfoBo;
import cn.caijiajia.channelcore.components.domain.file.FileSyncBO;
import cn.caijiajia.channelcore.components.domain.limit.AccountAdjustBO;
import cn.caijiajia.channelcore.components.domain.limit.CreditLimitBO;
import cn.caijiajia.channelcore.components.domain.user.*;
import cn.caijiajia.channelcore.components.service.contract.ContractConverter;
import cn.caijiajia.channelcore.components.service.limit.LimitIntegrationService;
import cn.caijiajia.channelcore.components.service.notify.NotifyConverter;
import cn.caijiajia.channelcore.constants.enums.*;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.repository.entity.UserApply;
import cn.caijiajia.channelcore.repository.entity.UserApplyLog;
import cn.caijiajia.channelcore.req.CreditApplyRequest;
import cn.caijiajia.channelcore.req.CreditSupplementRequest;
import cn.caijiajia.channelcore.req.QueryCreditResultReq;
import cn.caijiajia.channelcore.req.SyncAuditResultReq;
import cn.caijiajia.channelcore.resp.BaseResp;
import cn.caijiajia.channelcore.resp.ChannelResp;
import cn.caijiajia.channelcore.resp.CreditApplyResponse;
import cn.caijiajia.channelcore.resp.QueryCreditResponse;
import cn.caijiajia.channelcore.utils.Checker;
import cn.caijiajia.customercenter.base.enums.ContactRelationEnum;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.tradengine.apply.common.bo.*;
import cn.caijiajia.tradengine.apply.common.constant.ApplyEducationEnum;
import cn.caijiajia.tradengine.apply.common.constant.ApplyMarriageEnum;
import cn.caijiajia.tradengine.apply.common.req.ApplyAuthReq;
import cn.caijiajia.tradengine.apply.common.req.ApplyReq;
import cn.caijiajia.tradengine.apply.common.req.CustomerSupplementReq;
import cn.caijiajia.tradengine.apply.common.req.FileSyncReq;
import cn.caijiajia.tradengine.apply.common.resp.ApplyResp;
import cn.hutool.core.util.EnumUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author xiayu
 */
@Service
public class CreditConverter {
    @Autowired
    private ContractConverter contractConverter;

    @Autowired
    private LimitIntegrationService limitIntegrationService;

    @Autowired
    private NotifyConverter notifyConverter;

    public CreditApplyInfoBo convertReq(CreditApplyRequest request) {
        CreditApplyInfoBo creditApplyInfoBo = CreditMapper.INSTANCE.mapCreditApplyInfoInBo(request);
        creditApplyInfoBo.setCreditStatus(SubmitStatusEnum.INIT);
        creditApplyInfoBo.setLawId(UUID.randomUUID().toString());
        return creditApplyInfoBo;
    }


    public CreditApplyInfoBo convertSyncAuditResult(SyncAuditResultReq request) {
        SyncAuditResultBO syncAuditResultBO = CreditSyncResultMapper.INSTANCE.mapCreditApplyInfoInBo(request);
        CreditApplyInfoBo creditApplyInfoBo = new CreditApplyInfoBo();
        creditApplyInfoBo.setApplyNo(syncAuditResultBO.getApplyNo());
        creditApplyInfoBo.setSyncAuditResultBO(syncAuditResultBO);
        return creditApplyInfoBo;
    }

    public QueryCreditResponseBo convertQueryCreditResultReq(QueryCreditResultReq request) {
        QueryCreditResponseBo queryCreditResponseBo = new QueryCreditResponseBo();
        queryCreditResponseBo.setApplyNo(request.getApplyNo());
        queryCreditResponseBo.setChannel(request.getChannel());
        queryCreditResponseBo.setProductList(request.getProductList());
        return queryCreditResponseBo;
    }

    public CreditApplyResponse convertRes(CreditApplyInfoBo infoInBo) {
        return CreditApplyResponse.builder()
                .applyNo(infoInBo.getApplyNo())
                .uid(infoInBo.getUid())
                .lawId(infoInBo.getLawId())
                .creditStatus(SubmitStatusEnum.INIT.name()).build();
    }

    public QueryCreditResponse convertSyncAuditResult(CreditApplyInfoBo infoInBo) {
        return CreditQueryResultMapper.INSTANCE.mapQueryCreditResponseBo(infoInBo.getQueryCreditResponseBo());
    }

    public QueryCreditResponse convertCreditResponse(QueryCreditResponseBo infoInBo) {
        return CreditQueryResultMapper.INSTANCE.mapQueryCreditResponseBo(infoInBo);
    }

    public UserApplyLog convertLog(CreditApplyInfoBo applyInfoBo) {
        UserApplyLog userApplyLog = new UserApplyLog();
        userApplyLog.setSerial(applyInfoBo.getApplyNo());
        userApplyLog.setCuid(applyInfoBo.getOpenId());
        userApplyLog.setChannel(applyInfoBo.getChannel());
        userApplyLog.setLawId(applyInfoBo.getLawId());
        userApplyLog.setApplyInfo(JSON.toJSONString(applyInfoBo));
        userApplyLog.setStatus(SubmitStatusEnum.INIT.name());
        return userApplyLog;
    }

    public SubmitStatusEnum convertApplyResult(CreditApplyResp creditApplyResp) {
        ApplyResultEnum processStatus = creditApplyResp.getProcessStatus();
        switch (processStatus) {
            case NOT_FUND:
            case DENIED:
                return SubmitStatusEnum.FAIL;
            case CREATED:
                return SubmitStatusEnum.SUBMIT_SUCCESS;
            case AUDITING:
                return SubmitStatusEnum.AUDITING;
            case ACCEPTED:
                return SubmitStatusEnum.ACCEPTED;
        }
        return null;
    }

    /**
     * 转换授信额度查询响应对象
     *
     * @param queryCreditResponseBo queryCreditResultReq
     * @param userApplyLog            userApplyLog
     * @return 授信额度查询响应对象
     */
    public QueryCreditResponseBo convertQueryCreditResponse(QueryCreditResponseBo queryCreditResponseBo, UserApplyLog userApplyLog) {
        String applyStatus = userApplyLog.getStatus();
        SubmitStatusEnum submitStatusEnum = EnumUtil.fromString(SubmitStatusEnum.class, applyStatus);
        QueryCreditResponseBo response = QueryCreditResponseBo.builder()
                .applyNo(queryCreditResponseBo.getApplyNo())
                .uid(userApplyLog.getUid())
                .creditStatus(userApplyLog.getStatus())
                .build();
        if (submitStatusEnum == SubmitStatusEnum.SYNC_SUCCESS && CollectionUtils.isNotEmpty(queryCreditResponseBo.getProductList())) {
            // todo获取授信详情
            List<CreditLimitBO> creditLimitList = limitIntegrationService.getCreditLimitList(userApplyLog.getUid(), queryCreditResponseBo.getProductList());
            response.setCreditLimitList(creditLimitList);
        } else {
            response.setMsg(userApplyLog.getMessage());
        }
        return response;
    }

    public ApplyReq buildApplyReq(CreditApplyInfoBo creditApplyInfoBo) {
        UserApplyInfoBO applyInfo = creditApplyInfoBo.getApplyInfo();
        ApplyReq applyReq = new ApplyReq();
        applyReq.setUid(creditApplyInfoBo.getUid());
        applyReq.setLawId(creditApplyInfoBo.getLawId());
        applyReq.setApplyChannel(creditApplyInfoBo.getChannel());
        applyReq.setApplyTemplate(creditApplyInfoBo.getEntryScene());
        applyReq.setApplyScene(creditApplyInfoBo.getApplyScene());
        ApplyInfoBO applyInfoBO = new ApplyInfoBO();
        applyReq.setApplyInfoBO(applyInfoBO);
        UserBaseInfoBO userBaseInfoBO = convertUserBaseInfoBO(applyInfo.getUserBasicInfo());
        IdentificationInfoBO identificationInfoBO = convertIdentificationInfoBO(applyInfo.getIdentificationInfo(), creditApplyInfoBo.getFileInfoBoList());
        List<FaceInfoBO> faceInfoBO = convertFaceInfoBO(applyInfo.getFaceInfoList(), creditApplyInfoBo.getFileInfoBoList());
        List<ContactInfoBO> contactInfoList = convertContactInfoList(applyInfo.getContactInfoList());
        List<ContractInfoBo> contactInfo = contractConverter.convertContractInfoList(creditApplyInfoBo.getFileInfoBoList());
        applyInfoBO.setUserBaseInfoBO(userBaseInfoBO);
        applyInfoBO.setIdentificationInfoBO(identificationInfoBO);
        applyInfoBO.setFaceInfoBO(faceInfoBO);
        applyInfoBO.setContactInfoList(contactInfoList);
        applyInfoBO.setContractInfo(contactInfo);
        return applyReq;
    }

    public CreditApplyResp convertApplyResp(ApplyResp applyResp, CreditApplyInfoBo creditApplyInfoBo) {
        CreditApplyResp creditApplyResp = new CreditApplyResp();
        creditApplyResp.setUid(applyResp.getUid());
        creditApplyResp.setLawId(applyResp.getLawId());
        creditApplyResp.setSuccess(true);
        creditApplyResp.setErrorCode(applyResp.getErrorCode());
        creditApplyResp.setReturnMessage(applyResp.getReturnMessage());
        creditApplyResp.setProcessStatus(EnumUtil.fromString(ApplyResultEnum.class, applyResp.getProcessStatus(), ApplyResultEnum.DENIED));
        creditApplyResp.setCustomerNo(applyResp.getCustomerNo());
        return creditApplyResp;
    }


    /**
     * 获取调额申请
     * @param accountAdjustBO 调额申请对象
     * @return req
     */
    public ApplyAuthReq getApplyAuthReq(AccountAdjustBO accountAdjustBO) {
        ApplyAuthReq applyAuthReq = new ApplyAuthReq();
        applyAuthReq.setUid(accountAdjustBO.getUid());
        applyAuthReq.setLawId(accountAdjustBO.getBizSerial());
        applyAuthReq.setApplyChannel(accountAdjustBO.getChannel());
        applyAuthReq.setScene(accountAdjustBO.getAdjustScene().name());
        List<ContractInfoBo> contactInfo = contractConverter.convertContractInfoList(accountAdjustBO.getFileInfoBoList());
        applyAuthReq.setContractInfo(contactInfo);
        return applyAuthReq;
    }

    private List<ContactInfoBO> convertContactInfoList(List<UserContactInfoBO> contactInfoList) {
        return contactInfoList.stream().map(this::convertContactInfo).collect(Collectors.toList());
    }

    private ContactInfoBO convertContactInfo(UserContactInfoBO userContactInfoBO) {
        ContactInfoBO contactInfoBO = new ContactInfoBO();
        contactInfoBO.setContactType(userContactInfoBO.getContactType());
        contactInfoBO.setContactName(userContactInfoBO.getContactName());
        contactInfoBO.setContactMobile(userContactInfoBO.getContactMobile());
        ContactRelationEnum applyEducationEnum = Optional.ofNullable(userContactInfoBO.getContactRelation()).map(e -> EnumUtil.fromString(ContactRelationEnum.class, e.name())).orElse(null);
        contactInfoBO.setContactRelation(applyEducationEnum);
        contactInfoBO.setContactOrder(userContactInfoBO.getContactOrder());
        contactInfoBO.setContactInfoRemark(userContactInfoBO.getContactInfoRemark());
        return contactInfoBO;

    }

    private List<FaceInfoBO> convertFaceInfoBO(List<UserFaceInfoBO> faceInfoList, List<FileInfoBo> fileInfoBoList) {
        if (CollectionUtils.isEmpty(faceInfoList) || CollectionUtils.isEmpty(fileInfoBoList)) {
            return Collections.emptyList();
        }
        UserFaceInfoBO userFaceInfoBO = faceInfoList.get(0);
        ImageInfoBO imageInfoBO = getImageFileByType(fileInfoBoList, FileTypeEnum.FACE01);
        if (Objects.isNull(imageInfoBO)) {
            throw new CjjServerException(ChannelBusinessErrorEnum.UNKONW_PHOTO.getInnerCode(), ChannelBusinessErrorEnum.UNKONW_PHOTO.getMsg());
        } else {
            FaceInfoBO faceInfoBO = new FaceInfoBO();
            faceInfoBO.setSupplier(userFaceInfoBO.getSupplier());
            faceInfoBO.setPhoto(imageInfoBO);
            faceInfoBO.setCollectAt(userFaceInfoBO.getCollectAt());
            return Lists.newArrayList(faceInfoBO);
        }
    }

    private IdentificationInfoBO convertIdentificationInfoBO(UserIdentificationInfoBO identificationInfo, List<FileInfoBo> fileInfoBoList) {
        IdentificationInfoBO identificationInfoBO = new IdentificationInfoBO();
        identificationInfoBO.setSupplier(identificationInfo.getSupplier());
        identificationInfoBO.setIdentificationNo(identificationInfo.getIdentificationNo());
        identificationInfoBO.setName(identificationInfo.getName());
        identificationInfoBO.setIdentificationAddress(identificationInfo.getIdentificationAddress());
        identificationInfoBO.setCertificateValidFrom(identificationInfo.getCertificateValidFrom());
        identificationInfoBO.setCertificateValidTo(identificationInfo.getCertificateValidTo());
        identificationInfoBO.setNation(identificationInfo.getNation());
        identificationInfoBO.setIssueGroup(identificationInfo.getIssueGroup());

        ImageInfoBO setIdCardFront = getImageFileByType(fileInfoBoList, FileTypeEnum.IDCARD_FRONT);
        if (Objects.nonNull(setIdCardFront)) {
            identificationInfoBO.setIdCardFront(setIdCardFront);
        }

        ImageInfoBO setIdCardBack = getImageFileByType(fileInfoBoList, FileTypeEnum.IDCARD_BACK);
        if (Objects.nonNull(setIdCardBack)) {
            identificationInfoBO.setIdCardBack(setIdCardBack);
        }

        identificationInfoBO.setCollectAt(identificationInfo.getCollectAt());
        return identificationInfoBO;
    }

    private ImageInfoBO getImageFileByType(List<FileInfoBo> fileInfoBoList, FileTypeEnum fileTypeEnum) {
        if (fileInfoBoList == null) {
            return null;
        }
        return fileInfoBoList.stream().filter(e -> (e.getFileTypeEnum() == fileTypeEnum && e.getFileInfo() != null)).findFirst().map(e -> {
                    FileInfo fileInfo = e.getFileInfo();
                    return ImageInfoBO.builder()
                            .bucketName(fileInfo.getBucketName())
                            .filePath(fileInfo.getFilePath())
                            .fileName(fileInfo.getFileName())
                            .build();
                }
        ).orElse(null);
    }

    private ImgStoreInfoBo getImageFileByTypeSupplement(List<FileInfoBo> fileInfoBoList, FileTypeEnum fileTypeEnum, Date collectAt, String supplier) {
        if (fileInfoBoList == null) {
            return null;
        }
        return fileInfoBoList.stream().filter(e -> (e.getFileTypeEnum() == fileTypeEnum && e.getFileInfo() != null)).findFirst().map(e -> {
                    FileInfo fileInfo = e.getFileInfo();
                    return ImgStoreInfoBo.builder()
                            .bucketName(fileInfo.getBucketName())
                            .filePath(fileInfo.getFilePath())
                            .fileName(fileInfo.getFileName())
                            .collectAt(collectAt)
                            .supplier(supplier)
                            .build();
                }
        ).orElse(null);
    }


    private UserBaseInfoBO convertUserBaseInfoBO(UserBasicInfoBO userBasicInfoBO) {
        UserBaseInfoBO userBaseInfoBO = new UserBaseInfoBO();
        userBaseInfoBO.setGender(userBasicInfoBO.getGender());
        userBaseInfoBO.setName(userBasicInfoBO.getName());
        userBaseInfoBO.setNationality(userBasicInfoBO.getNationality());
        userBaseInfoBO.setCertificateType(userBasicInfoBO.getCertificateType().getMsg());
        userBaseInfoBO.setCertificateNo(userBasicInfoBO.getCertificateNo());
        userBaseInfoBO.setMobile(userBasicInfoBO.getMobile());
        ApplyEducationEnum applyEducationEnum = Optional.ofNullable(userBasicInfoBO.getEducationEnum()).map(e -> EnumUtil.fromString(ApplyEducationEnum.class, e.name())).orElse(ApplyEducationEnum.OTHER);
        userBaseInfoBO.setEducationEnum(applyEducationEnum);
        userBaseInfoBO.setEmail(userBasicInfoBO.getEmail());
        ApplyMarriageEnum applyMarriageEnum = Optional.ofNullable(userBasicInfoBO.getMarriageEnum()).map(e -> EnumUtil.fromString(ApplyMarriageEnum.class, e.name())).orElse(ApplyMarriageEnum.OTHERS);

        userBaseInfoBO.setMarriageEnum(applyMarriageEnum);
        userBaseInfoBO.setIncomeLowerLimit(userBasicInfoBO.getIncomeLowerLimit());
        userBaseInfoBO.setIncomeUpperLimit(userBasicInfoBO.getIncomeUpperLimit());
        userBaseInfoBO.setBirthDay(userBasicInfoBO.getBirthDay());
        userBaseInfoBO.setWorkCompanyName(userBasicInfoBO.getCompanyName());
        userBaseInfoBO.setResidenceStatus(userBasicInfoBO.getResidenceStatus());
        userBaseInfoBO.setRealNameTime(userBasicInfoBO.getRealNameTime());
        return userBaseInfoBO;
    }

    /**
     * 转换用户申请对象
     * @param creditApplyInfoBo creditApplyInfoBo
     * @return userApply
     */
    public UserApply convertUserApply(CreditApplyInfoBo creditApplyInfoBo) {
        UserApply userApply = new UserApply();
        userApply.setSerial(cn.hutool.core.lang.UUID.randomUUID().toString());
        userApply.setCuid(creditApplyInfoBo.getOpenId());
        userApply.setUid(creditApplyInfoBo.getUid());
        userApply.setChannel(creditApplyInfoBo.getChannel());
        userApply.setLawid(creditApplyInfoBo.getLawId());
        userApply.setStatus(ApplyResultEnum.getAuditResult(creditApplyInfoBo.getSyncAuditResultBO().getCreditStatus().name()).name());
        return userApply;

    }

    public QueryCreditResponseBo convertQueryCreditResponseBo(CreditApplyInfoBo creditApplyInfoBo) {
        SyncAuditResultBO syncAuditResultBO = creditApplyInfoBo.getSyncAuditResultBO();
        QueryCreditResponseBo creditResponseBo = new QueryCreditResponseBo();
        creditResponseBo.setApplyNo(creditApplyInfoBo.getApplyNo());
        creditResponseBo.setChannel(creditApplyInfoBo.getChannel());
        List<String> productList = syncAuditResultBO.getAccountBalanceDetailList().stream().map(AccountBalanceDetailBO::getProduct).collect(Collectors.toList());
        creditResponseBo.setProductList(productList);
        return creditResponseBo;

    }

    public CreditSupplementInfoBo convertSupplementReq(CreditSupplementRequest bizRequest) {
        return CreditSupplementMapper.INSTANCE.mapCreditApplyInfoInBo(bizRequest);
    }

    public BaseResp convertSupplementResponse(CreditSupplementInfoBo bizBo) {
        return new BaseResp();
    }

    public CustomerSupplementReq convertCustomerSupplementReq(CreditSupplementInfoBo creditSupplementInfoBo) {
        CustomerSupplementReq customerSupplementReq = new CustomerSupplementReq();
        customerSupplementReq.setBizSerial(creditSupplementInfoBo.getBizSerial());
        customerSupplementReq.setUid(creditSupplementInfoBo.getUid());
        customerSupplementReq.setScene(creditSupplementInfoBo.getSupplementSceneEnum().name());
        customerSupplementReq.setChannel(creditSupplementInfoBo.getChannel());
        UserApplyInfoBO supplementInfo = creditSupplementInfoBo.getSupplementInfo();
        UserIdentificationInfoBO identificationInfo = supplementInfo.getIdentificationInfo();
        UserBasicInfoBO userBasicInfo = supplementInfo.getUserBasicInfo();
        List<UserFaceInfoBO> faceInfoList = supplementInfo.getFaceInfoList();
        List<UserContactInfoBO> contactInfoList = supplementInfo.getContactInfoList();
        if (userBasicInfo != null) {
            customerSupplementReq.setName(userBasicInfo.getName());
            customerSupplementReq.setGender(userBasicInfo.getGender());
            customerSupplementReq.setGender(userBasicInfo.getGender());
            customerSupplementReq.setName(userBasicInfo.getName());
            customerSupplementReq.setNationality(userBasicInfo.getNationality());
            customerSupplementReq.setCertificateType(Optional.ofNullable(userBasicInfo.getCertificateType()).map(CertificateType::getMsg).orElse(null));
            customerSupplementReq.setCertificateNo(userBasicInfo.getCertificateNo());
            customerSupplementReq.setMobile(userBasicInfo.getMobile());
            customerSupplementReq.setAcademic(Optional.ofNullable(userBasicInfo.getEducationEnum()).map(CreditApplyEducationEnum::getDesc).orElse(null));
            customerSupplementReq.setEmail(userBasicInfo.getEmail());
            String applyMarriageEnum = Optional.ofNullable(userBasicInfo.getMarriageEnum()).map(Enum::name).orElse(null);
            customerSupplementReq.setMarriage(applyMarriageEnum);
            customerSupplementReq.setIncomeLowerLimit(userBasicInfo.getIncomeLowerLimit());
            customerSupplementReq.setIncomeUpperLimit(userBasicInfo.getIncomeUpperLimit());
            customerSupplementReq.setBirthday(userBasicInfo.getBirthDay());
            customerSupplementReq.setWorkUnit(userBasicInfo.getCompanyName());
            customerSupplementReq.setResidenceStatus(userBasicInfo.getResidenceStatus());
            customerSupplementReq.setRealnameTime(userBasicInfo.getRealNameTime());
            customerSupplementReq.setResidentialAddress(userBasicInfo.getResidentialAddress());
            customerSupplementReq.setResidentialDetailAddress(userBasicInfo.getResidentialDetailAddress());
            customerSupplementReq.setProvince(userBasicInfo.getProvince());
            customerSupplementReq.setCity(userBasicInfo.getCity());
            customerSupplementReq.setCountryTown(userBasicInfo.getCountryTown());
            customerSupplementReq.setLongitude(userBasicInfo.getLongitude());
            customerSupplementReq.setLatitude(userBasicInfo.getLatitude());
            customerSupplementReq.setProfessionCode(userBasicInfo.getProfessionCode());
            customerSupplementReq.setLbsDetailAddress(userBasicInfo.getLbsDetailAddress());
        }
        if (CollectionUtils.isNotEmpty(contactInfoList)) {
            customerSupplementReq.setContactList(convertContactInfoList(contactInfoList));
        }
        List<FileInfoBo> fileInfoBoList = creditSupplementInfoBo.getFileInfoBoList();
        if (identificationInfo != null) {
            customerSupplementReq.setName(identificationInfo.getName());
            customerSupplementReq.setCertificateValidFrom(identificationInfo.getCertificateValidFrom());
            customerSupplementReq.setCertificateValidTo(identificationInfo.getCertificateValidTo());
            customerSupplementReq.setNation(identificationInfo.getNation());
            customerSupplementReq.setIssueGroup(identificationInfo.getIssueGroup());
            customerSupplementReq.setIssueGroup(identificationInfo.getIssueGroup());
            customerSupplementReq.setIdentAddress(identificationInfo.getIdentificationAddress());
            customerSupplementReq.setCertificateFront(getImageFileByTypeSupplement(fileInfoBoList, FileTypeEnum.IDCARD_FRONT, identificationInfo.getCollectAt(), identificationInfo.getSupplier()));
            customerSupplementReq.setCertificateBack(getImageFileByTypeSupplement(fileInfoBoList, FileTypeEnum.IDCARD_BACK, identificationInfo.getCollectAt(), identificationInfo.getSupplier()));

        }
        if (CollectionUtils.isNotEmpty(faceInfoList)) {
            List<ImgStoreInfoBo> faceImgList = faceInfoList.stream().map(e -> this.getImageFileByTypeSupplement(fileInfoBoList, FileTypeEnum.FACE01, e.getCollectAt(), e.getSupplier())).collect(Collectors.toList());
            customerSupplementReq.setFaceInfos(faceImgList);
        }
        return customerSupplementReq;


    }

    public ChannelResp convertNotify(CreditApplyInfoBo creditApplyInfoBo) {
        QueryCreditResponse queryCreditResponse = new QueryCreditResponse();
        queryCreditResponse.setApplyNo(creditApplyInfoBo.getApplyNo());
        queryCreditResponse.setCreditStatus(creditApplyInfoBo.getCreditStatus().name());
        queryCreditResponse.setUid(creditApplyInfoBo.getUid());
        return notifyConverter.buildChannelResp(queryCreditResponse);
    }

    public UserApply convertUserApply(UserFixInfoBO userFixInfoBO) {
        UserApply userApply = new UserApply();
        userApply.setSerial(cn.hutool.core.lang.UUID.randomUUID().toString());
        userApply.setCuid(userFixInfoBO.getOpenId());
        userApply.setUid(userFixInfoBO.getUid());
        userApply.setChannel(userFixInfoBO.getChannel());
        userApply.setLawid(userFixInfoBO.getUid());
        userApply.setStatus(ApplyResultEnum.ACCEPTED.name());
        return userApply;
    }

    /**
     * 构建授信申请文件请求
     * @param fileSyncBO 文件同步bo
     * @return req
     */
    public FileSyncReq buildApplyFileReq(FileSyncBO fileSyncBO) {
        FileSyncReq applyFileReq = new FileSyncReq();
        applyFileReq.setUid(fileSyncBO.getUid());
        applyFileReq.setLawId(fileSyncBO.getLawId());
        applyFileReq.setApplyChannel(fileSyncBO.getChannel());
        applyFileReq.setCreditType(fileSyncBO.getCreditType());
        applyFileReq.setScene(fileSyncBO.getScene().name());
        IdentificationInfoFileBO identificationInfoBO = convertIdentificationInfoFileBO(fileSyncBO.getFileInfoList());
        List<FaceInfoBO> faceInfoBO = convertFaceInfoBO(fileSyncBO.getFileInfoList());
        List<ContractInfoBo> contractInfo = contractConverter.convertContractInfoList(fileSyncBO.getFileInfoList());
        ApplyFileInfoBO applyFileInfoBO = new ApplyFileInfoBO();
        applyFileInfoBO.setIdentificationInfoFileBO(identificationInfoBO);
        applyFileInfoBO.setFaceInfoBO(faceInfoBO);
        applyFileInfoBO.setContractInfo(contractInfo);
        applyFileReq.setApplyFileInfoBO(applyFileInfoBO);
        return applyFileReq;
    }

    private IdentificationInfoFileBO convertIdentificationInfoFileBO(List<FileInfoBo> fileInfoList) {
        if (CollectionUtils.isEmpty(fileInfoList)) {
            return null;
        }
        ImageInfoBO idCardFront = getImageFileByType(fileInfoList, FileTypeEnum.IDCARD_FRONT);
        ImageInfoBO idCardBack = getImageFileByType(fileInfoList, FileTypeEnum.IDCARD_BACK);
        List<FileInfoBo> fileInfoBoList = getFileInfoBoList(fileInfoList, FileTypeEnum.IDCARD_FRONT);
        if (!CollectionUtils.isEmpty(fileInfoBoList)) {
            IdentificationInfoFileBO identificationInfoBO = new IdentificationInfoFileBO();
            Date collectAt = fileInfoBoList.get(0).getCollectAt();
            String supplier = fileInfoBoList.get(0).getSupplier();
            identificationInfoBO.setIdCardBack(idCardBack);
            identificationInfoBO.setIdCardFront(idCardFront);
            identificationInfoBO.setSupplier(supplier);
            identificationInfoBO.setCollectAt(collectAt);
            return identificationInfoBO;
        }
        return null;
    }

    private List<FaceInfoBO> convertFaceInfoBO(List<FileInfoBo> fileInfoBoList) {
        if (CollectionUtils.isEmpty(fileInfoBoList)) {
            return Collections.emptyList();
        }
        List<FileInfoBo> fileInfoList = getFileInfoBoList(fileInfoBoList, FileTypeEnum.FACE01);
        if (!CollectionUtils.isEmpty(fileInfoList)) {
            FaceInfoBO faceInfoBO = new FaceInfoBO();
            Date collectAt = fileInfoList.get(0).getCollectAt();
            String supplier = fileInfoList.get(0).getSupplier();
            faceInfoBO.setSupplier(supplier);
            faceInfoBO.setCollectAt(collectAt);
            ImageInfoBO imageInfoBO = getImageFileByType(fileInfoList, FileTypeEnum.FACE01);
            Checker.checkTrueThrowSeverException(Objects.nonNull(imageInfoBO), ChannelBusinessErrorEnum.UNKONW_PHOTO);
            faceInfoBO.setPhoto(imageInfoBO);
            return Lists.newArrayList(faceInfoBO);
        }
        return null;
    }


    private List<FileInfoBo> getFileInfoBoList(List<FileInfoBo> fileInfoBoList, FileTypeEnum fileTypeEnum) {
        if (fileInfoBoList == null) {
            return null;
        }
        return fileInfoBoList.stream().filter(e -> (e.getFileTypeEnum() == fileTypeEnum && e.getFileInfo() != null)).collect(Collectors.toList());
    }
}
