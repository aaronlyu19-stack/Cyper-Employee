package cn.caijiajia.channelcoreapi.service.credit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.channelcore.utilities.encrptor.des.MD5Util;
import cn.caijiajia.channelcoreapi.aspect.tracking.Tracking;
import cn.caijiajia.channelcoreapi.aspect.tracking.TrackingParam;
import cn.caijiajia.channelcoreapi.config.ChannelApiConfigs;
import cn.caijiajia.channelcoreapi.config.CreditConfig;
import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.*;
import cn.caijiajia.channelcoreapi.constants.access.AccessStatus;
import cn.caijiajia.channelcoreapi.constants.credit.CreditApplyStatus;
import cn.caijiajia.channelcoreapi.constants.credit.ImageDownloadType;
import cn.caijiajia.channelcoreapi.constants.credit.OcrSceneType;
import cn.caijiajia.channelcoreapi.constants.credit.RealNameStatus;
import cn.caijiajia.channelcoreapi.constants.creditcore.ChannelGwStatus;
import cn.caijiajia.channelcoreapi.constants.creditcore.CreditName;
import cn.caijiajia.channelcoreapi.constants.imagedata.ImageScene;
import cn.caijiajia.channelcoreapi.constants.imagedata.ImageType;
import cn.caijiajia.channelcoreapi.constants.riskaccount.AccountStatus;
import cn.caijiajia.channelcoreapi.constants.trackaction.UploadTdActionType;
import cn.caijiajia.channelcoreapi.constants.tracking.TrackingNode;
import cn.caijiajia.channelcoreapi.convertor.RiskbizcoreMapping;
import cn.caijiajia.channelcoreapi.domain.access.AccessBO;
import cn.caijiajia.channelcoreapi.domain.applycenter.CreditApplyAuditBO;
import cn.caijiajia.channelcoreapi.domain.applycenter.CreditApplySubmitBO;
import cn.caijiajia.channelcoreapi.domain.channelgw.BaseChannelGwResult;
import cn.caijiajia.channelcoreapi.domain.credit.*;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyIdNoOcrBO.CreditApplyIdNoOcrStatus;
import cn.caijiajia.channelcoreapi.domain.creditcore.CreditDataCollectBO;
import cn.caijiajia.channelcoreapi.domain.customer.CustomerMainBO;
import cn.caijiajia.channelcoreapi.domain.imagedata.IdCardBackOcr;
import cn.caijiajia.channelcoreapi.domain.imagedata.IdCardFrontOcr;
import cn.caijiajia.channelcoreapi.domain.imagedata.IdCardOcrBO;
import cn.caijiajia.channelcoreapi.domain.imagedata.ImageDataBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountLimitBO;
import cn.caijiajia.channelcoreapi.domain.riskbizcore.RiskRealNameBO;
import cn.caijiajia.channelcoreapi.domain.riskbizcore.RiskRealNameResultBO;
import cn.caijiajia.channelcoreapi.domain.user.ApiChangeMobileBO;
import cn.caijiajia.channelcoreapi.domain.user.UserBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.applycenter.IApplyCenterDelegator;
import cn.caijiajia.channelcoreapi.integration.creditcore.ICreditCoreDelegator;
import cn.caijiajia.channelcoreapi.integration.customercenter.ICustomerCenterDelegator;
import cn.caijiajia.channelcoreapi.integration.riskbizcore.IRiskDelegator;
import cn.caijiajia.channelcoreapi.integration.rocketmq.IRocketMqProductDelegator;
import cn.caijiajia.channelcoreapi.integration.user.IUserDelegator;
import cn.caijiajia.channelcoreapi.processor.credit.CreditApplyContext;
import cn.caijiajia.channelcoreapi.repository.CreditApplyRepository;
import cn.caijiajia.channelcoreapi.repository.FileRecordRepository;
import cn.caijiajia.channelcoreapi.repository.IDCardOcrRecordRepository;
import cn.caijiajia.channelcoreapi.repository.po.CreditApplyRecord;
import cn.caijiajia.channelcoreapi.repository.po.FileRecord;
import cn.caijiajia.channelcoreapi.repository.po.IDCardOcrRecord;
import cn.caijiajia.channelcoreapi.service.channelgw.ChannelGwService;
import cn.caijiajia.channelcoreapi.service.common.BizFlowService;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.creditcore.CreditCoreService;
import cn.caijiajia.channelcoreapi.service.customer.CustomerService;
import cn.caijiajia.channelcoreapi.service.imagedata.ImageDataService;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountService;
import cn.caijiajia.channelcoreapi.util.*;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Stream;

/**
 * <pre>
 * 进件相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/9
 */
@Slf4j
@Service("apiCreditApplyService")
public class CreditApplyService {
    @Autowired
    private CreditApplyRepository creditApplyRepository;
    @Autowired
    private DelegatorFactory delegatorFactory;
    @Autowired
    private CreditQueryService creditQueryService;
    @Autowired
    private ChannelGwService channelGwService;
    @Autowired
    private ChannelApiConfigs channelApiConfigs;
    @Autowired
    private ImageDataService imageDataService;
    @Autowired
    private BizFlowService bizFlowService;
    @Autowired
    private ChannelConfigService channelConfigService;
    @Autowired
    private RiskAccountService riskAccountService;
    @Autowired
    private FileRecordRepository fileRecordRepository;
    @Autowired
    private IDCardOcrRecordRepository iDCardOcrRecordRepository;
    @Autowired
    private CustomerService customerService;
    @Autowired
    @Qualifier("creditApplySubmitExecutor")
    private ThreadPoolTaskExecutor creditApplySubmitExecutor;
    @Autowired
    private CreditCoreService creditCoreService;
    /**
     * 检查进件幂等性
     *
     * @param channel     渠道
     * @param applySerial 渠道进件流水号
     * @return 进件结果
     */
    public CreditApplyRecord checkCreditApplyIdempotent(String channel, String applySerial) {
        return creditApplyRepository.findByChannelAndRequestSerial(channel, applySerial);
    }

    /**
     * 校验进件数据
     *
     * @param creditApplyBO 进件数据
     */
    @Tracking(trackingNode = TrackingNode.API_APPLY_APPLY_CHECK)
    public void checkCreditApplyData(@TrackingParam(method = "fillTrackingByCreditApplyBO") CreditApplyBO creditApplyBO) {
        // 用户基本信息校验
        final UserBaseInfo userBaseInfo = creditApplyBO.getUserBaseInfo();
        this.checkCreditApplyUserBaseInfo(userBaseInfo);
        // 联系人信息校验
        this.checkCreditApplyContactInfo(creditApplyBO.getContactInfo(), userBaseInfo);
        // 身份证ocr识别
        final IdentificationInfo identificationInfo = creditApplyBO.getIdentificationInfo();
        // 身份证信息校验
        this.checkCreditApplyIdentificationInfo(identificationInfo);
        // 设备信息校验
        this.checkCreditApplyDeviceInfo(creditApplyBO.getDeviceInfo());
        // 通用注解校验
        ValidateUtil.validate(creditApplyBO);
    }

    /**
     * 进件撞库
     *
     * @param creditApplyBO      进件对象
     * @param creditApplyContext 进件上下文
     */
    @Tracking(trackingNode = TrackingNode.API_APPLY_APPLY_ACCESS, respFunction = "fillTrackingByCreditAccessBO")
    public AccessBO doCreditAccess(@TrackingParam(method = "fillTrackingByCreditApplyBO") CreditApplyBO creditApplyBO, CreditApplyContext creditApplyContext) {
        String bizKeyFlow = channelConfigService.getBizFlowKeyMapping().get(Method.ACCESS.getMethod());
        bizFlowService.runBizFlowV5(bizKeyFlow, creditApplyBO.getLawId(), creditApplyContext, Maps.newHashMap());
        return creditApplyContext.getAccessBO();
    }

    /**
     * 影像件处理
     *
     * @param creditApplyBO 进件业务对象
     * @param creditConfig  进件配置
     */
    @Tracking(trackingNode = TrackingNode.API_APPLY_APPLY_IMAGE)
    public void doImageData(@TrackingParam(method = "fillTrackingByCreditApplyBO") CreditApplyBO creditApplyBO, CreditConfig creditConfig) {
    	
    	if (Indicator.Y.name().equals(creditConfig.getIsColseImgUpload())) {
    		log.info(" 渠道:{} 关闭影像件处理",creditApplyBO.getChannel());
    		return ;
    	}
        if (Objects.equals(creditConfig.getImageDownloadType(), ImageDownloadType.FILE_URL.name())) {
            // 如果是url下载模式的进件, 需要先保存影像件
            imageDataService.saveCreditImageByUrl(creditApplyBO, creditConfig);
        } else if (Objects.equals(creditConfig.getImageDownloadType(), ImageDownloadType.SFTP.name())) {
            // 如果是sftp下载模式的进件, 需要先保存影像件
            imageDataService.saveCreditImageBySftp(creditApplyBO, creditConfig);
        }
        // 身份证ocr增加识别和校验
        identificationOcr(creditApplyBO,creditConfig);
        // 实名、修改手机号
        realNameMobileChange(creditApplyBO);
        // 影像件上传
        imageDataService.uploadIdCardAndFaceImage(creditApplyBO.getChannel(), creditApplyBO.getApplySerial(), creditApplyBO.getUid(), ImageScene.APPLY);
    }

    /**
     * 影像件处理
     * 1.去掉身份证ocr识别
     * 2.去掉配置校验
     *
     * @param creditApplyBO 进件业务对象
     * @param creditConfig  进件配置
     */
    @Tracking(trackingNode = TrackingNode.API_APPLY_APPLY_IMAGE)
    public void doImageDataWithoutRealName(@TrackingParam(method = "fillTrackingByCreditApplyBO") CreditApplyBO creditApplyBO, CreditConfig creditConfig) {
        if (Objects.equals(creditConfig.getImageDownloadType(), ImageDownloadType.FILE_URL.name())) {
            // 如果是url下载模式的进件, 需要先保存影像件
            imageDataService.saveCreditImageByUrl(creditApplyBO, creditConfig);
        } else if (Objects.equals(creditConfig.getImageDownloadType(), ImageDownloadType.SFTP.name())) {
            // 如果是sftp下载模式的进件, 需要先保存影像件
            imageDataService.saveCreditImageBySftp(creditApplyBO, creditConfig);
        }
        // 影像件上传
        imageDataService.uploadIdCardAndFaceImage(creditApplyBO.getChannel(), creditApplyBO.getApplySerial(), creditApplyBO.getUid(), ImageScene.APPLY);
    }


    private void realNameMobileChange(CreditApplyBO creditApplyBO) {
        // 实名状态，既不是需要实名，也不是实名中，还不是实名成功，则跳过；即只处理需要实名 or 实名 or 实名成功
        if (!Objects.equals(creditApplyBO.getRealNameStatus(), RealNameStatus.NEED)
                && !Objects.equals(creditApplyBO.getRealNameStatus(), RealNameStatus.PROCESSING)
                && !Objects.equals(creditApplyBO.getRealNameStatus(), RealNameStatus.SUCCESS)) {
            return;
        }
        try {
            // 实名
            realName(creditApplyBO);
            // api 修改手机号
            apiChangeMobile(creditApplyBO);
        } finally {
            // 更新授信申请记录
            updateApplyRecord(creditApplyBO);
        }
    }

    private void realName(CreditApplyBO creditApplyBO) {
        // 实名状态，既不是需要实名，也不是实名中，则跳过；即只处理需要实名的or实名中的
        if (!Objects.equals(creditApplyBO.getRealNameStatus(), RealNameStatus.NEED)
                && !Objects.equals(creditApplyBO.getRealNameStatus(), RealNameStatus.PROCESSING)) {
            return;
        }
        String channel = creditApplyBO.getChannel();
        String applySerial = creditApplyBO.getApplySerial();
        UserBaseInfo userBaseInfo = creditApplyBO.getUserBaseInfo();

        // 查询影像件
        final List<FileRecord> fileRecordList = fileRecordRepository.findByChannelAndRequestSerial(channel, applySerial);
        FileRecord facePhoto = fileRecordList.stream()
                .filter(e -> ImageType.FACE_PHOTO.equals(e.getFileType()))
                .findFirst()
                .orElse(null);
        if (facePhoto == null || StringUtils.isBlank(facePhoto.getFileBucketName()) || StringUtils.isBlank(facePhoto.getFilePath())) {
            log.warn("实名认证，活体影像件缺失");
            throw new ApiBizException(ResponseEnum.USER_REAL_NAME_ERROR, "实名认证，活体影像件缺失");
        }

        FileRecord idFront = fileRecordList.stream()
                .filter(e -> ImageType.IDCARD_FRONT.equals(e.getFileType()))
                .findFirst()
                .orElse(null);
        FileRecord idBack = fileRecordList.stream()
                .filter(e -> ImageType.IDCARD_BACK.equals(e.getFileType()))
                .findFirst()
                .orElse(null);

        RiskRealNameBO riskRealNameBO = new RiskRealNameBO()
                .setChannel(channel)
                .setName(userBaseInfo.getName())
                .setMobile(userBaseInfo.getMobile())
                .setIdNo(userBaseInfo.getIdentificationNo())
                .setIdFront(RiskbizcoreMapping.INSTANCE.convertToImageInfoReq(idFront))
                .setIdBack(RiskbizcoreMapping.INSTANCE.convertToImageInfoReq(idBack))
                .setLiveNess(RiskbizcoreMapping.INSTANCE.convertToImageInfoReq(facePhoto))
                .setBizSerialNo(MD5Util.md5Hex(applySerial))
                .setUid(MD5Util.md5Hex(String.format("%s%s", userBaseInfo.getIdentificationNo(), userBaseInfo.getMobile())));

        IRiskDelegator riskDelegator = delegatorFactory.getDelegator(IRiskDelegator.class);
        RiskRealNameResultBO riskRealNameResultBO = riskDelegator.realName(riskRealNameBO);
        // 实名认证审核中
        if (riskRealNameResultBO.isAuditing()) {
            creditApplyBO.setRealNameStatus(RealNameStatus.PROCESSING);
            throw new ApiBizException(ResponseEnum.USER_REAL_NAME_AUDITING);
        }
        if (riskRealNameResultBO.isReject()) {
            // 实名认证失败
            creditApplyBO.setRealNameStatus(RealNameStatus.FAIL);
            throw new ApiBizException(ResponseEnum.USER_REAL_NAME_ERROR, "用户实名认证不通过");
        }
        // 实名认证成功
        creditApplyBO.setRealNameStatus(RealNameStatus.SUCCESS);
    }

    private void apiChangeMobile(CreditApplyBO creditApplyBO) {
        // 实名状态，不是实名成功的，则跳过
        if (!Objects.equals(creditApplyBO.getRealNameStatus(), RealNameStatus.SUCCESS)) {
            return;
        }
        String channel = creditApplyBO.getChannel();
        String uid = creditApplyBO.getUid();
        String lawId = creditApplyBO.getLawId();
        UserBaseInfo userBaseInfo = creditApplyBO.getUserBaseInfo();
        String mobile = userBaseInfo.getMobile();

        try {
            IUserDelegator userDelegator = delegatorFactory.getDelegator(IUserDelegator.class);
            ApiChangeMobileBO apiChangeMobileBO = new ApiChangeMobileBO()
                    .setApiChannel(channel)
                    .setNewMobile(mobile)
                    .setUid(uid)
                    .setLawId(lawId);
            userDelegator.apiChangeMobile(apiChangeMobileBO);
        } catch (Exception e) {
            log.warn("用户修改手机号失败， channel:{}，uid:{}，lawId:{}， mobile:{}", channel, uid, lawId, mobile);
            throw new ApiBizException(ResponseEnum.USER_CHANGE_MOBILE_ERROR);
        }
    }


    /**
     * 影像件处理：转移影像件并保存纪录
     *
     * @param creditApplyBO 进件业务对象
     * @param creditConfig  进件配置
     */
    public void transferAndSaveImageData(CreditApplyBO creditApplyBO, CreditConfig creditConfig) {
        if (Objects.equals(creditConfig.getImageDownloadType(), ImageDownloadType.FILE_URL.name())) {
            // 如果是url下载模式的进件, 保存影像件
            imageDataService.saveCreditImageByUrl(creditApplyBO, creditConfig);
        } else if (Objects.equals(creditConfig.getImageDownloadType(), ImageDownloadType.SFTP.name())) {
            // 如果是sftp下载模式的进件, 保存影像件
            imageDataService.saveCreditImageBySftp(creditApplyBO, creditConfig);
        }
    }

    /**
     * 补充进件信息同步
     *
     * @param creditApplyBO 进件业务对象
     * @param creditConfig  进件配置
     */
    public void supplementInformationSync(CreditApplyBO creditApplyBO, CreditConfig creditConfig) {
        // 用户信息及影像件上传
        final List<FileRecord> fileRecordList = fileRecordRepository.findByChannelAndRequestSerial(creditApplyBO.getChannel(), creditApplyBO.getApplySerial());
        ImageDataBO imageDataBO = null;
        if (CollectionUtils.isNotEmpty(fileRecordList)) {
            imageDataBO = new ImageDataBO();
            // 身份证正面(人像)
            imageDataService.addIdCardFront(fileRecordList, imageDataBO);
            // 身份证反面(国徽)
            imageDataService.addIdCardBack(fileRecordList, imageDataBO);
            // 人脸照片
            imageDataService.addFace(fileRecordList, imageDataBO);
        }
        final IApplyCenterDelegator applyCenterDelegator = delegatorFactory.getDelegator(IApplyCenterDelegator.class);
        applyCenterDelegator.supplementInformation(creditApplyBO, imageDataBO, creditConfig.getSupplier());
    }

    /**
     * 影像件处理
     *
     * @param lendSubmitBO 借款业务对象
     * @param lendConfig 进件配置
     */
    @Tracking(trackingNode = TrackingNode.API_LEND_LEND_IMAGE)
    public void doImageData(@TrackingParam(method = "fillTrackingByLendSubmitBO") LendSubmitBO lendSubmitBO, LendConfig lendConfig) {
        transferFile(lendSubmitBO, lendConfig);
        // 影像件上传
        imageDataService.uploadIdCardAndFaceImage(lendSubmitBO.getChannel(), lendSubmitBO.getChannelLendSerial(), lendSubmitBO.getUid(), ImageScene.LOAN_SUPPLEMENT);
    }

    private void transferFile(LendSubmitBO lendSubmitBO, LendConfig lendConfig) {
        final CreditConfig creditConfig = channelConfigService.getCreditConfig(lendSubmitBO.getChannel());
        if (Objects.equals(lendConfig.getImageDownloadType(), ImageDownloadType.FILE_URL.name())) {
            // 如果是url下载模式的进件, 需要先保存影像件
            imageDataService.saveImageByUrl(lendSubmitBO, lendConfig, creditConfig);
        } else if (Objects.equals(lendConfig.getImageDownloadType(), ImageDownloadType.SFTP.name())) {
            // 如果是sftp下载模式的进件, 需要先保存影像件
            imageDataService.saveImageBySftp(lendSubmitBO, lendConfig, creditConfig);
        }
    }

    /**
     * 初始化进件记录
     *
     * @param creditApplyBO 进件申请数据
     */
    public void initCreditApplyRecord(CreditApplyBO creditApplyBO) {
        creditApplyBO.setCreditApplyStatus(CreditApplyStatus.INIT);
        final CreditApplyRecord creditApplyRecord = new CreditApplyRecord()
                .setRequestSerial(creditApplyBO.getApplySerial())
                .setLawId(creditApplyBO.getLawId())
                .setChannel(creditApplyBO.getChannel())
                .setCuid(creditApplyBO.getCuid())
                .setUid(creditApplyBO.getUid())
                .setCreditApplyInfo(JSON.toJSONString(creditApplyBO))
                .setCreditStatus(CreditApplyStatus.INIT)
                .setCode(ResponseEnum.SUCCESS)
                .setMessage(CreditApplyStatus.INIT.getMessage())
                .setChannelAccountId(creditApplyBO.getChannelAccountId());
        creditApplyRepository.save(creditApplyRecord);
    }

    /**
     * 更新进件记录
     *
     * @param creditApplyBO 进件申请数据
     */
    public void updateApplyRecord(CreditApplyBO creditApplyBO) {
        final String channel = creditApplyBO.getChannel();
        final String applySerial = creditApplyBO.getApplySerial();
        CreditApplyRecord creditApplyRecord = creditApplyRepository.findByChannelAndRequestSerialWithoutNull(channel, applySerial);
        creditApplyRecord.setCreditStatus(creditApplyBO.getCreditApplyStatus());
        creditApplyRecord.setCode(creditApplyBO.getCode());
        creditApplyRecord.setMessage(creditApplyBO.getMsg());
        creditApplyRecord.setUid(creditApplyBO.getUid());
        creditApplyRecord.setRealNameStatus(creditApplyBO.getRealNameStatus());
        creditApplyRecord.setCreditApplyInfo(JSON.toJSONString(creditApplyBO));
        creditApplyRepository.updateCreditApplyRecord(creditApplyRecord);
    }

    /**
     * 加载进件申请数据
     *
     * @param channel     渠道
     * @param applySerial 进件流水号
     * @return CreditApplyBO
     */
    public CreditApplyBO loadCreditApplyBO(String channel, String applySerial) {
        final CreditApplyRecord creditApplyRecord = creditApplyRepository.findByChannelAndRequestSerialWithoutNull(channel, applySerial);
        final String applyInfo = creditApplyRecord.getCreditApplyInfo();
        ValidateUtil.checkArgument(StringUtils.isNotBlank(applyInfo), "进件申请数据为空");
        final CreditApplyBO creditApplyBO = JSON.parseObject(applyInfo, CreditApplyBO.class);
        ValidateUtil.checkArgument(creditApplyBO != null, "进件申请数据为空");
        final List<String> groups = channelApiConfigs.getChannelValidationGroups().get(channel);
        final Class<?>[] groupClasses = ValidationGroups.getGroupClassByName(groups);
        ValidateUtil.validate(creditApplyBO, groupClasses);
        return creditApplyBO;
    }

    /**
     * 加载进件申请数据
     *
     * @param channel 渠道
     * @param lawId   进件流水号
     * @return CreditApplyBO
     */
    public CreditApplyBO loadCreditApplyByLawId(String channel, String lawId) {
        final CreditApplyRecord creditApplyRecord = creditApplyRepository.findByChannelAndLawId(channel, lawId);
        if (creditApplyRecord != null && StringUtils.isNotBlank(creditApplyRecord.getCreditApplyInfo())) {
            final String applyInfo = creditApplyRecord.getCreditApplyInfo();
            final CreditApplyBO creditApplyBO = JSON.parseObject(applyInfo, CreditApplyBO.class);
            ValidateUtil.checkArgument(creditApplyBO != null, "进件申请数据为空");
            ValidateUtil.validate(creditApplyBO);
            return creditApplyBO;
        }
        return null;
    }

    /**
     * 进件提交AC
     *
     * @param creditApplyBO 渠道进件数据
     * @return CreditApplySubmitBO
     */
    @Tracking(trackingNode = TrackingNode.API_APPLY_APPLY_SUBMIT, respFunction = "fillTrackingByCreditApplySubmitBO")
    public CreditApplySubmitBO channelApply(@TrackingParam(method = "fillTrackingByCreditApplyBO") CreditApplyBO creditApplyBO) {
        final IApplyCenterDelegator applyCenterDelegator = delegatorFactory.getDelegator(IApplyCenterDelegator.class);
        return applyCenterDelegator.channelApply(creditApplyBO);
    }


    /**
     * 授信结果回调
     *
     * @param creditApplyBO 进件申请数据
     * @param creditConfig  进件配置
     * @return 是否推送成功
     */
    @Tracking(trackingNode = TrackingNode.API_APPLY_APPLY_NOTIFY, respFunction = "fillTrackingByNotifyResult")
    public boolean creditResultNotify(@TrackingParam(method = "fillTrackingByCreditApplyBO") CreditApplyBO creditApplyBO, CreditConfig creditConfig) {
        final String channel = creditApplyBO.getChannel();
        final String creditResultNotifyUrl = creditConfig.getCreditResultNotifyUrl();
        if (StringUtils.isBlank(creditResultNotifyUrl)) {
            log.info("channel {} creditResultNotifyUrl is null - ignore", channel);
            return true;
        }
        // 查询授信结果
        final CreditResultBO creditResultBO = creditQueryService.queryCreditResult(creditApplyBO.getChannel(), creditApplyBO.getCuid(), creditApplyBO.getApplySerial());
        if (creditResultBO != null &&
                (CreditApplyStatus.ACCEPTED.equals(creditResultBO.getCreditStatus()) || CreditApplyStatus.DENIED.equals(creditResultBO.getCreditStatus()))) {
            // 通知外部渠道
            final BaseChannelGwResult baseChannelGwResult = channelGwService.sendMsg(creditApplyBO.getChannel(), creditResultNotifyUrl, creditResultBO, BaseChannelGwResult.class);
            return baseChannelGwResult != null && ChannelGwStatus.SUCCESS.equals(baseChannelGwResult.getStatus());
        }
        return false;
    }

    /**
     * 授信结果回调-手动终止场景
     *
     * @param creditApplyBO 进件申请数据
     * @param creditConfig  进件配置
     * @return 是否推送成功
     */
    public boolean creditDeniedResultNotify(CreditApplyBO creditApplyBO, CreditConfig creditConfig) {
        final String channel = creditApplyBO.getChannel();
        final String creditResultNotifyUrl = creditConfig.getCreditResultNotifyUrl();
        if (StringUtils.isBlank(creditResultNotifyUrl)) {
            log.info("channel {} creditResultNotifyUrl is null - ignore", channel);
            return true;
        }
        // 构建授信结果
        CreditResultBO creditResultBO = new CreditResultBO();
        creditResultBO.setCreditStatus(CreditApplyStatus.DENIED);
        creditResultBO.setChannel(channel);
        creditResultBO.setUid(creditApplyBO.getUid());
        creditResultBO.setApplySerial(creditApplyBO.getApplySerial());
        creditResultBO.setCode(creditApplyBO.getCode());
        creditResultBO.setMsg(creditApplyBO.getMsg());
        // 通知外部渠道
        final BaseChannelGwResult baseChannelGwResult = channelGwService.sendMsg(creditApplyBO.getChannel(), creditResultNotifyUrl, creditResultBO, BaseChannelGwResult.class);
        return baseChannelGwResult != null && ChannelGwStatus.SUCCESS.equals(baseChannelGwResult.getStatus());
    }


    /**
     * <strong>进件准入节点</strong>
     * </br>
     * 使用场景：融担进件准入,API走进件撞库
     * 
     * @param accessBO 撞库业务对象
     * @param creditApplyBO 进件申请业务对象
     * @param creditApplyContext 进件申请上下文对象
     * @return 撞库结果
     */
    public AccessBO applyAccess (AccessBO accessBO, CreditApplyBO creditApplyBO, CreditApplyContext creditApplyContext) {
    	final IUserDelegator userDelegator = delegatorFactory.getDelegator(IUserDelegator.class);
    	final ICustomerCenterDelegator customerCenterDelegator = delegatorFactory.getDelegator(ICustomerCenterDelegator.class);
    	///// 一身份证多手机号校验
    	UserBO user = userDelegator.getUserByMobileAndChannel(accessBO.getMobile(), accessBO.getChannel());
    	String mobileRegistUid = Optional.ofNullable(user).map(UserBO::getUid).orElse(null);
    	CustomerMainBO customer = customerCenterDelegator.queryCustomerMainByIdNo(accessBO.getIdNo());
    	String reailnameUID = Optional.ofNullable(customer).filter(CustomerMainBO::getRealname).map(CustomerMainBO::getUid).orElse(null);
    	// 已实名但UID不同
        if (StringUtils.isNotBlank(reailnameUID) && StringUtils.isNotBlank(mobileRegistUid)
                && !reailnameUID.equals(mobileRegistUid)) {
            accessBO.setAccessStatus(AccessStatus.REJECT);
    		accessBO.setMsg(String.format("一身份证多手机号规则拦截-%s-%s", reailnameUID, mobileRegistUid));
    		return accessBO;
    	}
    	///// 检查uid是否已存在映射
        final CreditApplyRecord applyRecord = creditQueryService.findAcceptApplyRecord(accessBO.getChannel(), mobileRegistUid);
        if (applyRecord != null && !applyRecord.getCuid().equals(accessBO.getCuid())) {
            accessBO.setAccessStatus(AccessStatus.REJECT);
    		accessBO.setMsg("手机号已注册其他cuid");
    		return accessBO;
        }
    	//// 授信被拒冷静期检查
    	CreditApplyRecord caRecord = creditApplyRepository.findLatestByChannelAndCuidAndCreditStatus(accessBO.getChannel(), accessBO.getCuid(),CreditApplyStatus.DENIED);
    	CreditConfig creditConf = channelConfigService.getCreditConfig(accessBO.getChannel());
    	Integer cooldownDays =  Optional.ofNullable(creditConf.getNextApplyTimeAfterReject()).map(Integer::intValue).orElse(0);

    	if (caRecord != null && cooldownDays > 0) {
    		if (!checkCreditCooldownPeriod(accessBO, caRecord, cooldownDays)) {
    			return accessBO;
    		}
    	}
    	//// 授信记录校验额度是否有效
    	if (caRecord != null && CreditApplyStatus.ACCEPTED == caRecord.getCreditStatus()) {
    		RiskAccountLimitBO riskAcc =  riskAccountService.queryRiskAccountLimit(accessBO.getChannel(), caRecord.getUid());
    		if (AccountStatus.ACTIVE == riskAcc.getAccountStatus()) {
    			accessBO.setAccessStatus(AccessStatus.REJECT);
        		accessBO.setMsg("重复进件规则拦截");
        		return accessBO;
    		}
    	}

        // 执行进件撞库
        if (Indicator.isTrue(creditApplyBO.getCreditAccess())) {
            CreditApplyService proxy = (CreditApplyService) AopContext.currentProxy();
            proxy.doCreditAccess(creditApplyBO, creditApplyContext);
        } else {
            // 不进行进件撞库的, 直接返回撞库成功
            accessBO.setAccessStatus(AccessStatus.ACCEPTED);
        }
    	return accessBO ;
    }

    /**
     * 检查授信冷静期限制
     * <p>融担业务规则：授信被拒后需要冷静期才能再次申请</p>
     *
     * @param accessBO 准入业务对象
     * @param caRecord 授信申请记录
     * @param cooldownDays 冷静期天数
     * @return true-不在冷静期，false-在冷静期内
     */
    private boolean checkCreditCooldownPeriod(AccessBO accessBO, CreditApplyRecord caRecord, Integer cooldownDays) {
        // 获取上次更新时间
        LocalDateTime lastUpdateTime = caRecord.getUpdatedAt();
        if (lastUpdateTime == null) {
            log.warn("授信记录更新时间为空, channel={}, cuid={}",
                accessBO.getChannel(), accessBO.getCuid());
            return true; // 时间为空，放行
        }

        // 计算冷静期结束时间
        LocalDateTime cooldownEndTime = lastUpdateTime.plusDays(cooldownDays);
        LocalDateTime now = LocalDateTime.now();

        // 判断当前时间是否在冷静期内
        boolean inCooldownPeriod = now.isBefore(cooldownEndTime);

        if (inCooldownPeriod) {
            // 在冷静期内，拒绝申请
            accessBO.setAccessStatus(AccessStatus.REJECT);
            accessBO.setMsg(StrUtil.format("冷静期{}天规则拦截", cooldownDays));
            log.info("用户在授信冷静期内, channel={}, cuid={}, lastUpdateTime={}, cooldownEndTime={}",
                accessBO.getChannel(), accessBO.getCuid(), lastUpdateTime, cooldownEndTime);
            return false;
        }

        return true;
    }

    /**
     * <strong>资信数据保存</strong>
     * <p>
     * 使用场景：融担人行特征数据资信平台存储
     * <p>
     * <b>注意：</b>资信数据推送失败不会中断主流程,只记录日志。
     * 这是为了保证授信申请流程的连续性,即使资信平台暂时不可用也不影响用户进件。
     *
     * @param creditApplyBO 授信申请业务对象
     * @throws IllegalArgumentException 如果 creditApplyBO 为空
     */
    public void pushData(CreditApplyBO creditApplyBO) {
        if (creditApplyBO == null) {
            throw new IllegalArgumentException("creditApplyBO cannot be null");
        }

        Map<String, Object> creditCoreData = Optional.ofNullable(creditApplyBO.getCreditApplyExtendFacts())
                .map(CreditApplyExtendFacts::getCreditCoreData)
                .orElse(null);

        try {
            // 推送资信数据到资信平台
            creditCoreService.pushCreditData(
                    creditApplyBO.getChannel(),
                    creditApplyBO.getUid(),
                    creditApplyBO.getLawId(),
                    creditCoreData);

            // 更新进件申请记录-推送成功
            creditApplyBO.setPushCreditDataSuccess(Indicator.Y);
            updateApplyRecord(creditApplyBO);

            log.info("资信数据推送成功 - 渠道:{}, 用户:{}, 流水:{}",
                    creditApplyBO.getChannel(),
                    creditApplyBO.getUid(),
                    creditApplyBO.getLawId());
        } catch (Exception e) {
            // 资信数据推送失败不影响主流程,只记录告警日志
            log.warn("资信数据推送失败,不影响主流程 - 渠道:{}, 用户:{}, 流水:{}",
                    creditApplyBO.getChannel(),
                    creditApplyBO.getUid(),
                    creditApplyBO.getLawId(),
                    e);

            // 记录推送失败状态,便于后续补偿
             creditApplyBO.setPushCreditDataSuccess(Indicator.N);
             updateApplyRecord(creditApplyBO);
        }

    }

    /**
     * <strong>身份证OCR识别</strong>
     * <p>
     * 使用场景：渠道身份证八要素字段缺失情况下，通过报文网关设置 channelOcrFlag=Y 开启OCR识别
     *
     * @param creditApplyBO 进件申请业务对象
     * @return 身份证OCR识别结果
     */
    public CreditApplyIdNoOcrBO dataCollectIdNoOCR(CreditApplyBO creditApplyBO) {
        String uid = creditApplyBO.getUid();
        String channel = creditApplyBO.getChannel();

        final ICreditCoreDelegator creditCoreDelegator = delegatorFactory.getDelegator(ICreditCoreDelegator.class);
        final CreditConfig creditConf = channelConfigService.getCreditConfig(channel);
        List<FileRecord> fileRecordList = fileRecordRepository.findByChannelAndRequestSerial(channel, creditApplyBO.getApplySerial());
        if (CollectionUtils.isEmpty(fileRecordList)) {
            return new CreditApplyIdNoOcrBO()
                    .setCollectStatus(CreditApplyIdNoOcrStatus.PARAM_INVALID)
                    .setMsg("身份证OCR解析失败,本地数据表缺少身份证图片");
        }
        ImageDataBO imageDataBO = new ImageDataBO();
        imageDataService.addIdCardFront(fileRecordList, imageDataBO);
        imageDataService.addIdCardBack(fileRecordList, imageDataBO);

        String supplier = creditConf.getSupplier();
        String creditDataToken = creditConf.getCreditDataToket();

        IdentificationInfo idNo = creditApplyBO.getIdentificationInfo();
        CreditDataCollectBO idCardFrontOcr = creditCoreDelegator.dataCollectIDnoOCR(channel
                , uid, imageDataService.getImageBase64(imageDataBO.getIdCardFront())
                , supplier, creditDataToken, CreditName.ID_CARD_FRONT_OCR);
        CreditDataCollectBO idCardBackOcr = creditCoreDelegator.dataCollectIDnoOCR(channel
                , uid, imageDataService.getImageBase64(imageDataBO.getIdCardBack())
                , supplier, creditDataToken, CreditName.ID_CARD_BACK_OCR);
        creditApplyBO.setIdNoOcrParseSuccess(Indicator.N)
                .setIdNoOcrParseRunNum(creditApplyBO.getIdNoOcrParseRunNum() + 1);
        IdCardOcrBO idCardOcrBO = mergeIdCardOcrBO(idCardFrontOcr, idCardBackOcr);
        CreditApplyIdNoOcrBO idNoOcrBO = new CreditApplyIdNoOcrBO();
        if (Indicator.isTrue(idCardOcrBO.getIdNoOcrParseSuccess())) {
            // 身份证OCR识别成功
            Pair<Boolean, String> orcCheckResult = checkIdCardOcrInfo(idCardOcrBO, creditApplyBO);
            if (Objects.equals(Boolean.FALSE, orcCheckResult.getLeft())) {
                // 身份证OCR识别结果校验失败
                idNoOcrBO.setCollectStatus(CreditApplyIdNoOcrStatus.PARAM_INVALID)
                        .setIdNoOcrParseRunNum(creditApplyBO.getIdNoOcrParseRunNum())
                        .setMsg(orcCheckResult.getRight());
            } else {
                creditApplyBO.setIdNoOcrParseSuccess(Indicator.Y);
                IdCardFrontOcr cardFrontOcr = Optional.ofNullable(idCardOcrBO.getIdCardFrontOcr()).orElse(new IdCardFrontOcr());
                IdCardBackOcr cardBackOcr = Optional.ofNullable(idCardOcrBO.getIdCardBackOcr()).orElse(new IdCardBackOcr());
                creditApplyBO.getIdentificationInfo()
                        .setIdentificationAddress(StringUtils.defaultIfBlank(idNo.getIdentificationAddress(), cardFrontOcr.getAddress()))
                        .setIdentificationNo(StringUtils.defaultIfBlank(idNo.getIdentificationNo(), cardFrontOcr.getCardId()))
                        .setNation(StringUtils.defaultIfBlank(idNo.getNation(), cardFrontOcr.getNation()))
                        .setIssueGroup(StringUtils.defaultIfBlank(idNo.getIssueGroup(), cardBackOcr.getAgency()))
                        .setValidDate(StringUtils.defaultIfBlank(idNo.getValidDate(),
                                Optional.ofNullable(cardBackOcr.getValidDate()).map(str -> idNoOcrValidConvert(cardBackOcr)).orElse(StringUtils.EMPTY)
                        ));
                idNoOcrBO.setCollectStatus(CreditApplyIdNoOcrStatus.SUCCESS)
                        .setIdNoOcrParseRunNum(creditApplyBO.getIdNoOcrParseRunNum());
            }
        } else {
            log.info("idCardFrontOcr:{} idCardBackOcr:{} ", idCardFrontOcr.getMsg(), idCardBackOcr.getMsg());
            idNoOcrBO.setCollectStatus(CreditApplyIdNoOcrStatus.FAIL)
                    .setIdNoOcrParseRunNum(creditApplyBO.getIdNoOcrParseRunNum())
                    .setMsg("身份证OCR解析失败");
        }
        updateApplyRecord(creditApplyBO);
        return idNoOcrBO;
    }

    /**
     * 合并身份证OCR信息
     *
     * @param idCardFrontDataCollect 身份证正面OCR信息
     * @param idCardBackDataCollect  身份证反面OCR信息
     * @return 合并后的身份证OCR信息
     */
    private IdCardOcrBO mergeIdCardOcrBO(CreditDataCollectBO idCardFrontDataCollect, CreditDataCollectBO idCardBackDataCollect) {
        IdCardFrontOcr idCardFrontOcr = new IdCardFrontOcr();
        if (Objects.equals(ResponseEnum.SUCCESS, idCardFrontDataCollect.getCode())) {
            IdCardOcrBO cardFrontBO = BeanUtil.fillBeanWithMap(idCardFrontDataCollect.getData(), new IdCardOcrBO(), true);
            idCardFrontOcr = Optional.ofNullable(cardFrontBO.getIdCardFrontOcr()).orElse(new IdCardFrontOcr());
            idCardFrontOcr.setIdNoOcrParseSuccess(Indicator.Y);
        } else {
            idCardFrontOcr.setIdNoOcrParseSuccess(Indicator.N);
            idCardFrontOcr.setMsg(idCardFrontOcr.getMsg());
        }

        IdCardBackOcr idCardBackOcr = new IdCardBackOcr();
        if (Objects.equals(ResponseEnum.SUCCESS, idCardBackDataCollect.getCode())) {
            IdCardOcrBO cardBackBO = BeanUtil.fillBeanWithMap(idCardBackDataCollect.getData(), new IdCardOcrBO(), true);
            idCardBackOcr = Optional.ofNullable(cardBackBO.getIdCardBackOcr()).orElse(new IdCardBackOcr());
            idCardBackOcr.setIdNoOcrParseSuccess(Indicator.Y);
        } else {
            idCardBackOcr.setIdNoOcrParseSuccess(Indicator.N);
            idCardBackOcr.setMsg(idCardBackOcr.getMsg());
        }
        return creditCoreService.mergeIdCardOcrBO(idCardFrontOcr, idCardBackOcr);
    }

    private Pair<Boolean, String> checkIdCardOcrInfo(IdCardOcrBO idCardOcrBO,
                                                     CreditApplyBO creditApplyBO) {
        if (!Indicator.isTrue(idCardOcrBO.getIdNoOcrParseSuccess())) {
            log.warn("身份证识别失败，无法校验，uid:{}，lawId:{}, applySerial:{}", creditApplyBO.getUid(), creditApplyBO.getLawId(), creditApplyBO.getApplySerial());
            return Pair.of(false, "身份证OCR解析失败，OCR校验失败");
        }
        String identificationNo = Optional.ofNullable(creditApplyBO.getIdentificationInfo()).map(IdentificationInfo::getIdentificationNo).orElse(null);
        String ocrIdentificationNo = Optional.ofNullable(idCardOcrBO.getIdCardFrontOcr()).map(IdCardFrontOcr::getCardId).orElse(null);
        if (!Objects.equals(identificationNo, ocrIdentificationNo)) {
            return Pair.of(false, "身份证OCR识别结果校验失败：身份证号不一致");
        }
        return Pair.of(true, "OCR校验成功");
    }

	private String idNoOcrValidConvert(IdCardBackOcr cardBacktOcr) {
		String validata = cardBacktOcr.getValidDate();
		try {
			final Pair<String, String> validDatePair = IdentityUtil.getValidDatePair(validata);
		    if (validDatePair != null) {
		       String start = DateUtil.parseDate2fromt(validDatePair.getLeft(), DateUtil.ID_CARD_VALID_DATE_FORMAT_OCR
		    		   , DateUtil.ID_CARD_VALID_DATE_FORMAT);
		       if (start == null) return StringUtils.EMPTY;
		       String right = validDatePair.getRight();
		       if (!DateUtil.ID_CARD_LONG_TERM .equals(right)) {
		    	   right = DateUtil.parseDate2fromt(right, DateUtil.ID_CARD_VALID_DATE_FORMAT_OCR
		        		   , DateUtil.ID_CARD_VALID_DATE_FORMAT);
		       }
		       // 长期转 2999
		       right = DateUtil.parseIdCardValidDateEnd(right).format(DateTimeFormatter.ofPattern(DateUtil.ID_CARD_VALID_DATE_FORMAT));
		       return start+"-"+right;
		    }
		} catch (Exception e) {
			log.error("ocr解析有效时间失败",e);
		}
		return validata;
	}

    /**
     * 渠道归因上报
     *
     * @param creditApplyBO 渠道进件数据
     */
    public void applyCompleteUpload(CreditApplyBO creditApplyBO) {
        final String channel = creditApplyBO.getChannel();
        final String uid = creditApplyBO.getUid();
        final UserBaseInfo userBaseInfo = creditApplyBO.getUserBaseInfo();
        if (userBaseInfo != null) {
        	final IRocketMqProductDelegator productDelegator = delegatorFactory.getDelegator(IRocketMqProductDelegator.class);
            if (StringUtils.isNotBlank(userBaseInfo.getMobile())) {
                // 渠道归因上报
                final String mobile = userBaseInfo.getMobile();
                productDelegator.uploadAction(channel, uid, mobile, UploadTdActionType.IDENTITY_AUTH_COUNTS);
                productDelegator.uploadAction(channel, uid, mobile, UploadTdActionType.AFR_COUNTS);
                productDelegator.uploadAction(channel, uid, mobile, UploadTdActionType.PEOPLE_INFO_COUNTS);
                productDelegator.uploadAction(channel, uid, mobile, UploadTdActionType.AUTO_AUDIT_COUNTS);
            }
            if (StringUtils.isNotBlank(userBaseInfo.getName())) {
                //发送授信协议
            	productDelegator.uploadApplyComplete(uid, creditApplyBO.getLawId(), userBaseInfo.getName());
            }
        }
    }

    /**
     * 身份证OCR识别
     *
     * <p>对身份证影像进行OCR识别,提取身份证信息。如果渠道未传其他参数则覆盖,
     * 如果渠道传了则校验是否一致。</p>
     *
     * <p><b>注意</b>: 此方法原为private,现改为public以支持授信补件流程中的身份证OCR处理。
     * 外部调用时需要确保已经正确设置了CreditApplyBO的相关字段。</p>
     *
     * <p>方法执行流程:</p>
     * <ol>
     *   <li>检查是否已经在实名认证中,如果是则跳过</li>
     *   <li>判断渠道是否开启OCR识别配置</li>
     *   <li>获取身份证影像数据</li>
     *   <li>调用OCR服务识别身份证信息</li>
     *   <li>校验OCR结果与渠道传入信息的一致性</li>
     * </ol>
     *
     * @param creditApplyBO 进件信息,不能为null
     * @param creditConf 进件配置,不能为null
     * @throws IllegalArgumentException 如果参数为null
     * @since 2025-12-09 (feature_6457: 梅州-影像件补件)
     */
    public void identificationOcr(CreditApplyBO creditApplyBO,CreditConfig creditConf) {
        if (Objects.equals(creditApplyBO.getRealNameStatus(), RealNameStatus.PROCESSING)) {
            // 已经在实名中的，无须再身份证ocr识别
            return;
        }
        ///1.判断是否开启ocr识别
        if (StringUtils.isEmpty(creditConf.getCreditIdcardOcrSwitch()) || Indicator.N.name().equals(creditConf.getCreditIdcardOcrSwitch())) {
            log.info("渠道:{} 未开启ocr识别配置",creditApplyBO.getChannel());
            return ;
        }
        ///2.获取ocr数据
        final ICreditCoreDelegator creditCoreDelegator = delegatorFactory.getDelegator(ICreditCoreDelegator.class);
        List<FileRecord> fileRecordList = fileRecordRepository.findByChannelAndRequestSerial(creditApplyBO.getChannel(), creditApplyBO.getApplySerial());
        ImageDataBO imageDataBO = null;
        if (CollectionUtils.isNotEmpty(fileRecordList)) {
            imageDataBO = new ImageDataBO();
            imageDataService.addIdCardFront(fileRecordList, imageDataBO);
            imageDataService.addIdCardBack(fileRecordList, imageDataBO);
        }
        if (imageDataBO == null) {
            log.info("渠道：{} 身份证OCR解析失败,本地数据表缺少身份证图片,授信流水号：{}",creditApplyBO.getChannel(),creditApplyBO.getApplySerial());
            return;
        }
        IdentificationInfo idNo = creditApplyBO.getIdentificationInfo();
        CreditDataCollectBO idCardFrontOcr = creditCoreDelegator.dataCollectIDnoOCR(creditApplyBO.getChannel()
                , creditApplyBO.getUid(), imageDataService.getImageBase64(imageDataBO.getIdCardFront())
                , creditConf.getSupplier(), creditConf.getCreditDataToket(), CreditName.ID_CARD_FRONT_OCR);
        CreditDataCollectBO idCardBackOcr = creditCoreDelegator.dataCollectIDnoOCR(creditApplyBO.getChannel()
                , creditApplyBO.getUid(), imageDataService.getImageBase64(imageDataBO.getIdCardBack())
                , creditConf.getSupplier(), creditConf.getCreditDataToket(), CreditName.ID_CARD_BACK_OCR);
        creditApplyBO.setIdNoOcrParseSuccess(Indicator.N);
        //重新构建一个 CreditApplyBO对象，为防止识别信息覆盖渠道信息并更新错误信息
        IDCardOcrRecord iDCardOcrRecord = new IDCardOcrRecord();
        ///3.解析ocr识别信息，更新进件信息，保存ocr识别记录
        if (ResponseEnum.SUCCESS == idCardFrontOcr.getCode()
                && ResponseEnum.SUCCESS == idCardBackOcr.getCode()) {
            creditApplyBO.setIdNoOcrParseSuccess(Indicator.Y);
            iDCardOcrRecord.setResCode(CreditIdcardOcrEnum.CREDIT_OCR_SUCCESS.getCode());
            IdCardOcrBO cardFrontBO = BeanUtil.fillBeanWithMap(idCardFrontOcr.getData(), new IdCardOcrBO(), true);
            IdCardOcrBO cardBackBO = BeanUtil.fillBeanWithMap(idCardBackOcr.getData(), new IdCardOcrBO(), true);
            IdCardFrontOcr cardFrontOcr = Optional.ofNullable(cardFrontBO.getIdCardFrontOcr()).orElse(new IdCardFrontOcr());
            IdCardBackOcr cardBackOcr = Optional.ofNullable(cardBackBO.getIdCardBackOcr()).orElse(new IdCardBackOcr());
            IdentificationInfo identificationInfo = creditApplyBO.getIdentificationInfo();
            String beforeIdentificationNo = StringUtils.defaultString(idNo.getIdentificationNo(), StringUtils.EMPTY);
            String afterIdentificationNo  = StringUtils.defaultString(cardFrontOcr.getCardId(), StringUtils.EMPTY);
            //渠道信息为空则使用ocr信息
            identificationInfo
                    .setIdentificationAddress(StringUtils.isEmpty(idNo.getIdentificationAddress()) ? cardFrontOcr.getAddress() : idNo.getIdentificationAddress())
                    .setIdentificationNo(StringUtils.isEmpty(beforeIdentificationNo) ? afterIdentificationNo : beforeIdentificationNo)
                    .setNation(StringUtils.isEmpty(idNo.getNation())? cardFrontOcr.getNation() : idNo.getNation())
                    .setIssueGroup(StringUtils.isEmpty(idNo.getIssueGroup())? cardBackOcr.getAgency() : idNo.getIssueGroup())
                    .setValidDate(StringUtils.isEmpty(idNo.getValidDate()) ? Optional.ofNullable(cardBackOcr.getValidDate()).map(str-> idNoOcrValidConvert(cardBackOcr)).orElse(StringUtils.EMPTY) : idNo.getValidDate());
            //ocr识别失败和身份证号校验失败message：身份证号校验	身份证号校验不一致
            //构建ocr识别记录
            buildIDCardOcrRecord(cardFrontOcr,cardBackOcr,iDCardOcrRecord,creditApplyBO,creditConf);
            if(StringUtils.isNotEmpty(beforeIdentificationNo) && !beforeIdentificationNo.equals(afterIdentificationNo)){
                log.info("ocr识别失败和身份证号校验失败message：身份证号校验	身份证号校验不一致,授信流水号：{}",creditApplyBO.getApplySerial());
                iDCardOcrRecord.setResCode(CreditIdcardOcrEnum.CREDIT_OCR_VERIFY_FAIL.getCode());
                iDCardOcrRecordRepository.save(iDCardOcrRecord);
                throw new ApiBizException(ResponseEnum.CREDIT_APPLY_IDNO_CARD_ERROR.getCode(), ResponseEnum.CREDIT_APPLY_IDNO_CARD_ERROR.getMsg());
            }else if(StringUtils.isNotEmpty(beforeIdentificationNo) && beforeIdentificationNo.equals(afterIdentificationNo)){
                iDCardOcrRecord.setResCode(CreditIdcardOcrEnum.CREDIT_OCR_VERIFY_SUCCESS.getCode());
                iDCardOcrRecordRepository.save(iDCardOcrRecord);
            }
        } else {
            log.info("授信场景ocr识别：idCardFrontOcr:{} idCardBackOcr:{} ",idCardFrontOcr.getMsg(),idCardBackOcr.getMsg());
            buildIDCardOcrRecord(iDCardOcrRecord,creditApplyBO,creditConf);
            iDCardOcrRecord.setResCode(CreditIdcardOcrEnum.CREDIT_OCR_FAIL.getCode());
            iDCardOcrRecordRepository.save(iDCardOcrRecord);
            //ocr识别失败和身份证号校验失败message：1.身份证正面识别失败	身份证正面识别失败 2:身份证背面识别失败	身份证背面识别失败
            if(ResponseEnum.SUCCESS != idCardFrontOcr.getCode()){
                throw new ApiBizException(ResponseEnum.CREDIT_APPLY_IDNO_CARD_OCR_FRONT_ERROR.getCode(), ResponseEnum.CREDIT_APPLY_IDNO_CARD_OCR_FRONT_ERROR.getMsg());
            }
            if(ResponseEnum.SUCCESS != idCardBackOcr.getCode()){
                throw new ApiBizException(ResponseEnum.CREDIT_APPLY_IDNO_CARD_OCR_BACK_ERROR.getCode(), ResponseEnum.CREDIT_APPLY_IDNO_CARD_OCR_BACK_ERROR.getMsg());
            }
        }
    }

    /**
     * 构建ocr识别记录
     */
    private void buildIDCardOcrRecord(IDCardOcrRecord iDCardOcrRecord, CreditApplyBO creditApplyBO,CreditConfig creditConf) {
        iDCardOcrRecord
                .setCuid(creditApplyBO.getCuid())
                .setUid(creditApplyBO.getUid())
                .setBizSerial(creditApplyBO.getLawId())
                .setScene_type(OcrSceneType.APPLY)
                .setChannel(creditApplyBO.getChannel())
                .setSupplierName(creditConf.getSupplier())
               ;
    }

    /**
     * 构建ocr识别记录
     */
    private void buildIDCardOcrRecord(IdCardFrontOcr cardFrontOcr, IdCardBackOcr cardBackOcr,
                                      IDCardOcrRecord iDCardOcrRecord, CreditApplyBO creditApplyBO,CreditConfig creditConf) {
        iDCardOcrRecord
                .setCuid(creditApplyBO.getCuid())
                .setUid(creditApplyBO.getUid())
                .setBizSerial(creditApplyBO.getLawId())
                .setScene_type(OcrSceneType.APPLY)
                .setChannel(creditApplyBO.getChannel())
                .setSupplierName(creditConf.getSupplier())
                .setAddress(cardFrontOcr.getAddress())
                .setBirthday(cardFrontOcr.getBirthday())
                .setIdCardNo(cardFrontOcr.getCardId())
                .setGender(cardFrontOcr.getGender())
                .setName(cardFrontOcr.getName())
                .setNation(cardFrontOcr.getNation())
                .setAgency(cardBackOcr.getAgency())
                .setValidDate(cardBackOcr.getValidDate());
    }

    /**
     * 构建ocr识别记录
     */
    private IDCardOcrRecord buildIDCardOcrRecord(IdCardOcrBO idCardOcrBO, IdCardFrontOcr cardFrontOcr, IdCardBackOcr cardBackOcr, String uid, String channel, String supplier, String cuid, String serial, OcrSceneType ocrSceneType) {
        IDCardOcrRecord iDCardOcrRecord = new IDCardOcrRecord();
        CreditIdcardOcrEnum creditIdcardOcrEnum = idCardOcrBO.getIdNoOcrParseSuccess().isTrue() ? CreditIdcardOcrEnum.CREDIT_OCR_SUCCESS : CreditIdcardOcrEnum.CREDIT_OCR_FAIL;
        iDCardOcrRecord
                .setCuid(cuid)
                .setUid(uid)
                .setBizSerial(serial)
                .setScene_type(ocrSceneType)
                .setChannel(channel)
                .setSupplierName(supplier)
                .setAddress(cardFrontOcr.getAddress())
                .setBirthday(cardFrontOcr.getBirthday())
                .setIdCardNo(cardFrontOcr.getCardId())
                .setGender(cardFrontOcr.getGender())
                .setName(cardFrontOcr.getName())
                .setNation(cardFrontOcr.getNation())
                .setAgency(cardBackOcr.getAgency())
                .setValidDate(cardBackOcr.getValidDate())
                .setResCode(creditIdcardOcrEnum.getCode());
        return iDCardOcrRecord;
    }

    /**
     * 创建失败授信信息
     */
    private void buildFailCreditApplyBO(CreditApplyBO newCreditApplyBO,ResponseEnum responseEnum) {
        newCreditApplyBO.setCreditApplyStatus(CreditApplyStatus.SUBMIT_FAIL);
        newCreditApplyBO.setCode(responseEnum);
        newCreditApplyBO.setMsg(responseEnum.getMsg());
    }

    /**
     * 校验进件用户基本信息
     * 1.性别处理
     * 2.其他渠道定制校验信息
     *
     * @param userBaseInfo 用户基本信息
     */
    private void checkCreditApplyUserBaseInfo(UserBaseInfo userBaseInfo) {
        if (userBaseInfo != null) {
            // 性别处理,如果渠道没传可以用身份证号解析出来
            if (userBaseInfo.getGender() == null && StringUtils.isNotBlank(userBaseInfo.getIdentificationNo())) {
                userBaseInfo.setGender(IdentityUtil.getGenderByIdCard(userBaseInfo.getIdentificationNo()));
            }
            // 敏感词
            final List<String> addressBookSensitiveList = channelApiConfigs.getAddressBookSensitiveList();
            if (CollectionUtils.isNotEmpty(addressBookSensitiveList)) {
                final boolean containSensitive = addressBookSensitiveList.stream().anyMatch(s -> userBaseInfo.getName().contains(s));
                if (containSensitive) {
                    throw new ApiBizException(ResponseEnum.PARAM_ERROR.getCode(), ResponseEnum.PARAM_ERROR.getMsg() + ": 用户姓名包含敏感词");
                }
            }
            // 联系人禁用名称
            final List<String> contactsNotSupportNameList = channelApiConfigs.getContactsNotSupportNameList();
            if (CollectionUtils.isNotEmpty(contactsNotSupportNameList)) {
                final boolean containNotSupportName = contactsNotSupportNameList.stream().anyMatch(s -> userBaseInfo.getName().contains(s));
                if (containNotSupportName) {
                    throw new ApiBizException(ResponseEnum.PARAM_ERROR.getCode(), ResponseEnum.PARAM_ERROR.getMsg() + ": 用户姓名包含禁用名称");
                }
            }
        }
    }

    /**
     * 校验进件联系人信息
     * 1.联系人手机号不能重复
     * 2.联系人姓名不能重复
     * 3.联系人姓名 敏感词
     * 4.其他渠道定制校验信息
     *
     * @param contactInfo  联系人信息
     * @param userBaseInfo 用户基本信息
     */
    private void checkCreditApplyContactInfo(ContactInfo contactInfo, UserBaseInfo userBaseInfo) {
        if (contactInfo == null) {
            return;
        }
        // 联系人手机号重复校验
        final String closeMobile = contactInfo.getCloseMobile();
        final String commonMobile = contactInfo.getCommonMobile();
        final String userMobile = Optional.ofNullable(userBaseInfo).map(UserBaseInfo::getMobile).orElse(null);
        String[] mobileNos = Stream.of(closeMobile, commonMobile, userMobile).filter(StringUtils::isNotBlank).toArray(String[]::new);
        ValidateUtil.checkArgument(StringUtil.hasNoDuplicates(mobileNos), ResponseEnum.PARAM_ERROR, ResponseEnum.PARAM_ERROR.getMsg() + ": 联系人手机号重复");

        // 联系人姓名重复校验
        final String closeName = contactInfo.getCloseName();
        final String commonName = contactInfo.getCommonName();
        final String userName = Optional.ofNullable(userBaseInfo).map(UserBaseInfo::getName).orElse(null);
        String[] names = Stream.of(closeName, commonName, userName).filter(StringUtils::isNotBlank).toArray(String[]::new);
        ValidateUtil.checkArgument(StringUtil.hasNoDuplicates(names), ResponseEnum.PARAM_ERROR, ResponseEnum.PARAM_ERROR.getMsg() + ": 联系人姓名重复");

        // 敏感词
        final List<String> addressBookSensitiveList = channelApiConfigs.getAddressBookSensitiveList();
        if (CollectionUtils.isNotEmpty(addressBookSensitiveList)) {
            final boolean containSensitive = addressBookSensitiveList.stream().anyMatch(s -> closeName.contains(s) || (commonName != null && commonName.contains(s)));
            ValidateUtil.checkArgument(!containSensitive, ResponseEnum.PARAM_ERROR, ResponseEnum.PARAM_ERROR.getMsg() + ": 联系人姓名包含敏感词");
        }
        // 联系人禁用名称
        final List<String> contactsNotSupportNameList = channelApiConfigs.getContactsNotSupportNameList();
        if (CollectionUtils.isNotEmpty(contactsNotSupportNameList)) {
            final boolean containNotSupportName = contactsNotSupportNameList.stream().anyMatch(s -> closeName.contains(s) || (commonName != null && commonName.contains(s)));
            ValidateUtil.checkArgument(!containNotSupportName, ResponseEnum.PARAM_ERROR, ResponseEnum.PARAM_ERROR.getMsg() + ": 联系人姓名包含禁用名称");
        }
    }

    /**
     * 校验进件身份证信息
     * 1.年龄校验
     * 2.身份证有效期校验
     * 3.其他渠道定制校验信息
     *
     * @param identificationInfo 身份证信息
     */
    private void checkCreditApplyIdentificationInfo(IdentificationInfo identificationInfo) {
        if (identificationInfo != null) {
            // 年龄校验
            final Integer age = IdentityUtil.getAgeByIdNo(identificationInfo.getIdentificationNo());
            if (age != null && age.compareTo(18) < 0) {
                throw new ApiBizException(ResponseEnum.PARAM_ERROR.getCode(), ResponseEnum.PARAM_ERROR.getMsg() + ": 年龄未满18周岁");
            }
            // 身份证有效期校验
            final Pair<String, String> validDatePair = IdentityUtil.getValidDatePair(identificationInfo.getValidDate());
            if (validDatePair != null) {
                final LocalDate validDateStart = DateUtil.parseIdCardValidDateStart(validDatePair.getLeft());
                final LocalDate validDateEnd = DateUtil.parseIdCardValidDateEnd(validDatePair.getRight());
                if (validDateStart.isAfter(LocalDate.now()) || validDateEnd.isBefore(LocalDate.now())) {
                    throw new ApiBizException(ResponseEnum.PARAM_ERROR.getCode(), ResponseEnum.PARAM_ERROR.getMsg() + ": 身份证有效期错误");
                }
            }
        }
    }

    /**
     * 1.设备IP没有就随机给一个
     * 2.设备id超过127取md5
     * 3.设备id是否传参
     * 4.其他渠道定制校验信息
     *
     * @param deviceInfo 设备信息
     */
    private void checkCreditApplyDeviceInfo(DeviceInfo deviceInfo) {
        if (deviceInfo != null) {
            // 设备IP没有就随机给一个
            if (StringUtils.isBlank(deviceInfo.getClientIp())) {
                deviceInfo.setClientIp(RandomUtil.getRandomIp());
            }
            // 设备id超过127取md5
            if (StringUtils.isNotBlank(deviceInfo.getDeviceId()) && deviceInfo.getDeviceId().length() > 127) {
                deviceInfo.setDeviceId(DigestUtils.md5Hex(deviceInfo.getDeviceId()));
            }
        }
    }

    /**
     * 进件提交AC
     *
     * @param creditApplyAuditBO 渠道进件数据
     */
    public void syncAuditResult(CreditApplyAuditBO creditApplyAuditBO) {
        final IApplyCenterDelegator applyCenterDelegator = delegatorFactory.getDelegator(IApplyCenterDelegator.class);
        CreditApplyAuditBO result = applyCenterDelegator.syncAuditResult(creditApplyAuditBO);
        ValidateUtil.checkArgument(result != null && result.getSyncSuccess(), result.getReason());

    }

    /**
     * 贷中补件-补充基本信息
     *
     * @param lendSubmitBO 借款提交对象
     */
    @Tracking(trackingNode = TrackingNode.API_LEND_LEND_SUPPLEMENT)
    public void supplyCreditApplyInfo(@TrackingParam(method = "fillTrackingByLendSubmitBO") LendSubmitBO lendSubmitBO) {
        if (Objects.isNull(lendSubmitBO.getUserBaseInfo())
                && Objects.isNull(lendSubmitBO.getLbsInfo())
                && Objects.isNull(lendSubmitBO.getContactInfo())
                && Objects.isNull(lendSubmitBO.getIdentificationInfo())) {
            return;
        }
        checkCreditApplyContactInfo(lendSubmitBO.getContactInfo(), lendSubmitBO.getUserBaseInfo());
        final IApplyCenterDelegator applyCenterDelegator = delegatorFactory.getDelegator(IApplyCenterDelegator.class);
        applyCenterDelegator.sceneSupplyment(lendSubmitBO);
    }


    /**
     * 贷中补件-补充身份证信息
     *
     * @param lendSubmitBO
     * @param lendConfig
     * @return
     */
    @Tracking(trackingNode = TrackingNode.API_LEND_LEND_SUPPLEMENT)
    public void supplyIdentificationInfo(@TrackingParam(method = "fillTrackingByLendSubmitBO") LendSubmitBO lendSubmitBO, LendConfig lendConfig) {
        if (Objects.isNull(lendSubmitBO.getIdentificationInfo()) && Objects.isNull(lendSubmitBO.getFaceInfo())) {
            return;
        }
        doImageData(lendSubmitBO, lendConfig);
        IApplyCenterDelegator applyCenterDelegator = delegatorFactory.getDelegator(IApplyCenterDelegator.class);
        applyCenterDelegator.supplementInfoV1(lendSubmitBO);
    }

    /**
     * 授信失败处理
     *
     * @param creditApplyBO 进件记录
     * @param code          错误码
     * @param msg           错误信息
     */
    public void makeCreditFail(CreditApplyBO creditApplyBO, ResponseEnum code, String msg) {
        creditApplyBO.setCreditApplyStatus(CreditApplyStatus.SUBMIT_FAIL);
        creditApplyBO.setCode(code);
        creditApplyBO.setMsg(msg);

        final CreditApplyRecord creditApplyRecord = new CreditApplyRecord()
                .setRequestSerial(creditApplyBO.getApplySerial())
                .setLawId(creditApplyBO.getLawId())
                .setChannel(creditApplyBO.getChannel())
                .setCuid(creditApplyBO.getCuid())
                .setUid(creditApplyBO.getUid())
                .setCreditApplyInfo(creditApplyBO.toJsonStringByFilter())
                .setCreditStatus(creditApplyBO.getCreditApplyStatus())
                .setCode(code)
                .setMessage(msg);
        creditApplyRepository.save(creditApplyRecord);
    }

    /**
     * 单笔单批授信直接成功
     *
     * @param creditApplyBO 进件记录
     */
    public void singleBatchCreditDirectSuccess(CreditApplyBO creditApplyBO) {
        creditApplyBO.setSingleBatchCreditDirectSuccess(Indicator.Y);
        creditApplyBO.setCreditApplyStatus(CreditApplyStatus.ACCEPTED);
        creditApplyBO.setCode(ResponseEnum.SUCCESS);
        creditApplyBO.setMsg("进件成功");

        final CreditApplyRecord creditApplyRecord = new CreditApplyRecord()
                .setRequestSerial(creditApplyBO.getApplySerial())
                .setLawId(creditApplyBO.getLawId())
                .setChannel(creditApplyBO.getChannel())
                .setCuid(creditApplyBO.getCuid())
                .setUid(creditApplyBO.getUid())
                .setCreditApplyInfo(creditApplyBO.toJsonStringByFilter())
                .setCreditStatus(creditApplyBO.getCreditApplyStatus())
                .setCode(creditApplyBO.getCode())
                .setMessage(creditApplyBO.getMsg());
        creditApplyRepository.save(creditApplyRecord);
    }

    /**
     * 贷中身份证OCR
     * @param lendSubmitBO
     * @param lendConfig
     */
    public void ocrIdentificationInfo(LendSubmitBO lendSubmitBO, LendConfig lendConfig) {
        // 判断是否需要OCR
        Indicator needOcr = needOcrWhenLendMidSupplement(lendSubmitBO, lendConfig);
        if (Indicator.isFalse(needOcr)) {
            return;
        }
        // 图片转存
        transferFile(lendSubmitBO, lendConfig);
        // 进行ocr识别
        IdCardOcrBO idCardOcrBO = creditCoreService.ocrIdentificationInfo(lendSubmitBO.getChannel(), lendSubmitBO.getChannelLendSerial(), lendSubmitBO.getUid(), lendSubmitBO.getCuid(), OcrSceneType.LEND);
        ValidateUtil.checkArgument(idCardOcrBO.getIdNoOcrParseSuccess().isTrue(), ResponseEnum.ID_CARD_OCR_FAIL);
        // ocr信息校验
        Indicator checkOcrInfoResult = creditCoreService.checkIdCardOcrInfo(idCardOcrBO, lendSubmitBO);
        iDCardOcrRecordRepository.updateCheckResult(lendSubmitBO.getChannelLendSerial(), OcrSceneType.LEND, checkOcrInfoResult);
        ValidateUtil.checkArgument(checkOcrInfoResult.isTrue(), ResponseEnum.ID_CARD_OCR_CHECK_FAIL);
        // 赋值ocr信息
        creditCoreService.enhanceIdentificationInfo(lendSubmitBO.getIdentificationInfo(), idCardOcrBO);
    }


    /**
     * 判断贷中补件是否需要OCR
     *
     * @param lendSubmitBO 借款提交对象
     * @param lendConfig   借款配置
     * @return 是否需要OCR
     */
    private Indicator needOcrWhenLendMidSupplement(LendSubmitBO lendSubmitBO, LendConfig lendConfig) {
        // 参数校验
        if (lendSubmitBO == null || lendConfig == null) {
            return Indicator.N;
        }

        IdentificationInfo identificationInfo = lendSubmitBO.getIdentificationInfo();
        if (identificationInfo == null) {
            return Indicator.N;
        }

        // 检查OCR开关
        if (!isOcrSwitchEnabled(lendConfig)) {
            return Indicator.N;
        }

        // 根据影像件下载类型判断是否需要OCR
        String imageDownloadType = lendConfig.getImageDownloadType();
        if (isFileUrlOrSftpType(imageDownloadType)) {
            return hasIdCardImages(identificationInfo) ? Indicator.Y : Indicator.N;
        }

        if (ImageDownloadType.BASE64.name().equals(imageDownloadType)) {
            return hasFileRecords(lendSubmitBO) ? Indicator.Y : Indicator.N;
        }

        return Indicator.N;
    }

    /**
     * 检查OCR识别开关是否开启
     */
    private boolean isOcrSwitchEnabled(LendConfig lendConfig) {
        String loanIdCardOcrSwitch = lendConfig.getLoanIdcardOcrSwitch();
        return StringUtils.isNotEmpty(loanIdCardOcrSwitch) && Indicator.Y.name().equals(loanIdCardOcrSwitch);
    }

    /**
     * 判断是否为URL或SFTP下载类型
     */
    private boolean isFileUrlOrSftpType(String imageDownloadType) {
        return ImageDownloadType.FILE_URL.name().equals(imageDownloadType)
                || ImageDownloadType.SFTP.name().equals(imageDownloadType);
    }

    /**
     * 检查是否存在身份证正反面图片
     */
    private boolean hasIdCardImages(IdentificationInfo identificationInfo) {
        return StringUtils.isNotBlank(identificationInfo.getIdCardFront())
                || StringUtils.isNotBlank(identificationInfo.getIdCardBack());
    }

    /**
     * 检查是否存在文件保存记录
     */
    private boolean hasFileRecords(LendSubmitBO lendSubmitBO) {
        String channel = lendSubmitBO.getChannel();
        String channelLendSerial = lendSubmitBO.getChannelLendSerial();
        List<FileRecord> fileRecordList = fileRecordRepository.findByChannelAndRequestSerial(channel, channelLendSerial);
        return CollectionUtils.isNotEmpty(fileRecordList);
    }

    /**
     * 异步同步进件影像件
     *
     * @param creditApplyContext 进件上下文
     * @param processContext     业务上下文
     */
    public void doAsyncImageFiles(ProcessContext<CreditApplyContext> processContext, CreditApplyContext creditApplyContext) {
        final CreditConfig creditConfig = creditApplyContext.getCreditConfig();
        if (!Indicator.Y.name().equals(creditConfig.getIsAsyncImageFiles())) {
            return;
        }
        final CreditApplyBO creditApplyBO = creditApplyContext.getCreditApplyBO();
        String bizKeyFlow = channelConfigService.getBizFlowKeyMapping().get(Method.ASYNC_IMAGE.getMethod());
        ThreadUtil.execute(creditApplySubmitExecutor,
                () -> bizFlowService.runBizFlowV5(bizKeyFlow, creditApplyBO.getLawId(), creditApplyContext, processContext.getFacts()),
                Method.ASYNC_IMAGE.getMethod());
    }

}
