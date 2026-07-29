package cn.caijiajia.channelcoreapi.service.access;

import cn.caijiajia.channelcoreapi.aspect.tracking.Tracking;
import cn.caijiajia.channelcoreapi.aspect.tracking.TrackingParam;
import cn.caijiajia.channelcoreapi.config.AccessConfig;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.access.AccessFactor;
import cn.caijiajia.channelcoreapi.constants.access.AccessScene;
import cn.caijiajia.channelcoreapi.constants.access.AccessStatus;
import cn.caijiajia.channelcoreapi.constants.customer.HashType;
import cn.caijiajia.channelcoreapi.constants.tracking.TrackingNode;
import cn.caijiajia.channelcoreapi.domain.access.AccessBO;
import cn.caijiajia.channelcoreapi.domain.access.AccessExtendFacts;
import cn.caijiajia.channelcoreapi.domain.access.AccessStrategyOutBO;
import cn.caijiajia.channelcoreapi.domain.customer.CustomerHashBO;
import cn.caijiajia.channelcoreapi.domain.riskbizcore.RiskAccessBO;
import cn.caijiajia.channelcoreapi.domain.user.UserBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.customercenter.ICustomerCenterDelegator;
import cn.caijiajia.channelcoreapi.integration.etunnel.IEtunnelDelegator;
import cn.caijiajia.channelcoreapi.integration.riskbizcore.IRiskDelegator;
import cn.caijiajia.channelcoreapi.integration.user.IUserDelegator;
import cn.caijiajia.channelcoreapi.repository.AccessRepository;
import cn.caijiajia.channelcoreapi.repository.UserRepository;
import cn.caijiajia.channelcoreapi.repository.po.AccessRecord;
import cn.caijiajia.channelcoreapi.repository.po.UserMapping;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountService;
import cn.caijiajia.channelcoreapi.util.DateUtil;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

/**
 * 撞库流程服务类
 *
 * @author 黄士民
 * @date 2024/12/26 14:03
 */
@Service("apiAccessService")
public class AccessService {

    @Autowired
    private AccessRepository accessRepository;
    @Autowired
    private DelegatorFactory delegatorFactory;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RiskAccountService riskAccountService;
    @Autowired
    private ChannelConfigService channelConfigService;

    /**
     * 撞库幂等处理
     *
     * @param channel             渠道
     * @param channelAccessSerial 渠道撞库流水号
     */
    public AccessBO checkAccessIdempotent(String channel, String channelAccessSerial) {
        final AccessRecord accessRecord = accessRepository.findByChannelAndRequestSerial(channel, channelAccessSerial);
        if (accessRecord != null) {
            final AccessBO accessBO = new AccessBO();
            accessBO.setCode(accessRecord.getCode());
            accessBO.setMsg(accessRecord.getMessage());
            accessBO.setChannelAccessSerial(accessRecord.getRequestSerial());
            accessBO.setAccessStatus(accessRecord.getAccessStatus());
            final AccessConfig accessConfig = channelConfigService.getAccessConfig(channel);
            Integer nextAccessDays = accessConfig.getNextAccessTimeAfterReject();
            if (AccessStatus.ACCEPTED.equals(accessRecord.getAccessStatus())) {
                nextAccessDays = accessConfig.getNextAccessTimeAfterPass();
            }
            if (nextAccessDays != null) {
                accessBO.setNextAccessTime(accessRecord.getCreatedAt().plus(nextAccessDays, ChronoUnit.DAYS).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            }
            return accessBO;
        }
        return null;
    }

    /**
     * 初始化撞库记录
     *
     * @param accessBo 撞库请求入参
     */
    public void initAccessRecord(AccessBO accessBo) {
        AccessRecord accessRecord = new AccessRecord();
        accessRecord.setRequestSerial(accessBo.getChannelAccessSerial());
        accessRecord.setBizSerialNo(accessBo.getBizSerialNo());
        accessRecord.setAccessStatus(AccessStatus.INIT);
        accessRecord.setChannel(accessBo.getChannel());
        accessRecord.setAccessType(accessBo.getAccessType());
        accessRecord.setChannelMobile(accessBo.getChannelMobile());
        accessRecord.setChannelIdNo(accessBo.getChannelIdNo());
        accessRecord.setMobileMd5(accessBo.getMobileMd5());
        accessRecord.setIdNoMd5(accessBo.getIdNoMd5());
        accessRecord.setNameIdNoMd5(accessBo.getNameIdNoMd5());
        accessRecord.setMobile(accessBo.getMobile());
        accessRecord.setIdNo(accessBo.getIdNo());
        accessRecord.setUid(accessBo.getUid());
        accessRecord.setAccessScene(accessBo.getAccessScene());
        accessRecord.setCode(ResponseEnum.SUCCESS);
        accessRecord.setMessage(AccessStatus.INIT.getDesc());
        accessRepository.save(accessRecord);
    }

    /**
     * 更新撞库记录
     *
     * @param accessBO 撞库对象
     */
    public void updateAccessRecord(AccessBO accessBO) {
        final AccessRecord accessRecord = accessRepository.findByChannelAndRequestSerialWithoutNull(accessBO.getChannel(), accessBO.getChannelAccessSerial());
        if (accessBO.getCode() != null) {
            accessRecord.setCode(accessBO.getCode());
        }
        if (StringUtils.isNotBlank(accessBO.getMsg())) {
            accessRecord.setMessage(accessBO.getMsg());
        }
        if (accessBO.getRiskAccessResult() != null) {
            accessRecord.setRiskAccessResult(accessBO.getRiskAccessResult());
        }
        if (accessBO.getLightAccessResult() != null) {
            accessRecord.setLightAccessResult(accessBO.getLightAccessResult());
        }
        if (StringUtils.isNotBlank(accessBO.getRiskAddCode())) {
            accessRecord.setRiskAddCode(accessBO.getRiskAddCode());
        }
        if (accessBO.getAccessStatus() != null) {
            accessRecord.setAccessStatus(accessBO.getAccessStatus());
        }
        if (accessBO.getAccessType() != null) {
            accessRecord.setAccessType(accessBO.getAccessType());
        }
        if (accessBO.getAccessFactor() != null) {
            accessRecord.setAccessFactor(accessBO.getAccessFactor());
        }
        if (StringUtils.isNotBlank(accessBO.getUid())) {
            accessRecord.setUid(accessBO.getUid());
        }
        if (StringUtils.isNotBlank(accessBO.getMobile())) {
            accessRecord.setMobile(accessBO.getMobile());
        }
        if (StringUtils.isNotBlank(accessBO.getIdNo())) {
            accessRecord.setIdNo(accessBO.getIdNo());
        }
        if (StringUtils.isNotBlank(accessBO.getMobileMd5()) && StringUtils.isBlank(accessRecord.getMobileMd5())) {
            accessRecord.setMobileMd5(accessBO.getMobileMd5());
        }
        if (StringUtils.isNotBlank(accessBO.getIdNoMd5()) && StringUtils.isBlank(accessRecord.getIdNoMd5())) {
            accessRecord.setIdNoMd5(accessBO.getIdNoMd5());
        }
        accessRepository.update(accessRecord);
    }

    /**
     * 检查撞库是否降级
     *
     * @param accessBO            撞库对象
     * @param accessStrategyOutBo 撞库策略输出对象
     */
    @Tracking(trackingNode = TrackingNode.API_APPLY_ACCESS_DOWNGRADE)
    public void checkAccessDegradation(@TrackingParam(method = "fillTrackingByAccessBO") AccessBO accessBO, AccessStrategyOutBO accessStrategyOutBo) {
        if (accessStrategyOutBo != null && Indicator.isTrue(accessStrategyOutBo.getAccessDegradation())) {
            throw new ApiBizException(ResponseEnum.ACCESS_DEGRADATION, "降级");
        }
    }

    /**
     * 1.判断是否有重复撞库记录
     * 2.判断多少天内是否有撞库记录
     *
     * @param accessBO     撞库对象
     * @param accessConfig 撞库配置
     */
    @Tracking(trackingNode = TrackingNode.API_APPLY_ACCESS_FAIL_REPEAT)
    public void checkRejectLogAndAccessRepeat(@TrackingParam(method = "fillTrackingByAccessBO") AccessBO accessBO, AccessConfig accessConfig) {
        if (AccessScene.LEND_SUBMIT.equals(accessBO.getAccessScene())) {
            // 借款撞库不校验
            return;
        }
        if (accessConfig.getNextAccessTimeAfterReject() != null) {
            Integer nextAccessTimeAfterReject = accessConfig.getNextAccessTimeAfterReject();
            LocalDateTime createdStart = DateUtil.minus(nextAccessTimeAfterReject.longValue(), ChronoUnit.DAYS);

            final String channel = accessBO.getChannel();
            final String idNoMd5 = accessBO.getIdNoMd5();
            final String mobileMd5 = accessBO.getMobileMd5();
            final String nameIdNoMd5 = accessBO.getNameIdNoMd5();
            final AccessScene accessScene = accessBO.getAccessScene();
            final List<AccessRecord> byChannelAndMobileMd5 = accessRepository.findByChannelAndMobileMd5(channel, mobileMd5, AccessStatus.REJECT, createdStart, LocalDateTime.now(), accessScene);
            final List<AccessRecord> byChannelAndIdNoMd5 = accessRepository.findByChannelAndIdNoMd5(channel, idNoMd5, AccessStatus.REJECT, createdStart, LocalDateTime.now(), accessScene);
            final List<AccessRecord> byChannelAndNameIdNoMd5 = accessRepository.findByChannelAndNameIdNoMd5(channel, nameIdNoMd5, AccessStatus.REJECT, createdStart, LocalDateTime.now(), accessScene);
            if (CollectionUtils.isNotEmpty(byChannelAndMobileMd5) || CollectionUtils.isNotEmpty(byChannelAndIdNoMd5) || CollectionUtils.isNotEmpty(byChannelAndNameIdNoMd5)) {
                throw new ApiBizException(ResponseEnum.ACCESS_REPEAT, "有失败记录");
            }
        }
    }

    /**
     * 1.判断是否有重复撞库记录
     * 2.判断多少天内是否有撞库记录
     *
     * @param accessBO     撞库对象
     * @param accessConfig 撞库配置
     */
    @Tracking(trackingNode = TrackingNode.API_APPLY_ACCESS_SUCCESS_REPEAT)
    public void checkAcceptLogAndAccessRepeat(@TrackingParam(method = "fillTrackingByAccessBO") AccessBO accessBO, AccessConfig accessConfig) {
        if (AccessScene.LEND_SUBMIT.equals(accessBO.getAccessScene())) {
            // 借款撞库不校验
            return;
        }
        if (accessConfig.getNextAccessTimeAfterPass() != null) {
            Integer nextAccessTimeAfterPass = accessConfig.getNextAccessTimeAfterPass();
            LocalDateTime createdStart = DateUtil.minus(nextAccessTimeAfterPass.longValue(), ChronoUnit.DAYS);

            final String channel = accessBO.getChannel();
            final String idNoMd5 = accessBO.getIdNoMd5();
            final String mobileMd5 = accessBO.getMobileMd5();
            final String nameIdNoMd5 = accessBO.getNameIdNoMd5();
            final AccessScene accessScene = accessBO.getAccessScene();
            final List<AccessRecord> byChannelAndMobileMd5 = accessRepository.findByChannelAndMobileMd5(channel, mobileMd5, AccessStatus.ACCEPTED, createdStart, LocalDateTime.now(), accessScene);
            final List<AccessRecord> byChannelAndIdNoMd5 = accessRepository.findByChannelAndIdNoMd5(channel, idNoMd5, AccessStatus.ACCEPTED, createdStart, LocalDateTime.now(), accessScene);
            final List<AccessRecord> byChannelAndNameIdNoMd5 = accessRepository.findByChannelAndNameIdNoMd5(channel, nameIdNoMd5, AccessStatus.ACCEPTED, createdStart, LocalDateTime.now(), accessScene);
            if (CollectionUtils.isNotEmpty(byChannelAndMobileMd5) || CollectionUtils.isNotEmpty(byChannelAndIdNoMd5) || CollectionUtils.isNotEmpty(byChannelAndNameIdNoMd5)) {
                throw new ApiBizException(ResponseEnum.ACCESS_REPEAT, "有成功记录");
            }
        }
    }

    /**
     * 查询指定场景指定天数内的撞库记录
     *
     * @param channel     渠道
     * @param idNoMd5     身份证md5
     * @param days        天数
     * @param accessScene 撞库场景
     * @return AccessRecord
     */
    public AccessRecord queryLastRecordInDays(String channel, String idNoMd5, Integer days, AccessScene accessScene) {
        // 输入参数校验
        if (StringUtils.isAnyBlank(channel, idNoMd5) || days == null || accessScene == null) {
            return null;
        }
        // 计算开始时间
        LocalDateTime createdStart = LocalDateTime.now().minusDays(days);
        // 查询记录
        return accessRepository.findByChannelAndIdNoMd5(channel, idNoMd5, accessScene, createdStart, LocalDateTime.now());
    }

    /**
     * 检查是否存在有效的额度账户
     * 撞库阶段会尝试用uid\cuid\idNoMd5\mobileMd5查询用户信息
     *
     * @param accessBO 撞库请求
     */
    @Tracking(trackingNode = TrackingNode.API_APPLY_ACCESS_LIMIT_CHECK)
    public void checkActiveLimit(@TrackingParam(method = "fillTrackingByAccessBO") AccessBO accessBO) {
        if (AccessScene.LEND_SUBMIT.equals(accessBO.getAccessScene())) {
            // 借款撞库不校验
            return;
        }
        final String channel = accessBO.getChannel();
        String uid = this.getUidFromUserMapping(accessBO);
        if (StringUtils.isNotBlank(uid)) {
            final Indicator checkAvailableLimit = riskAccountService.checkActiveLimit(channel, uid);
            if (Indicator.isTrue(checkAvailableLimit)) {
                throw new ApiBizException(ResponseEnum.ACCESS_REPEAT, "有额度记录");
            }
        }
    }

    /**
     * 获取用户uid
     *
     * @param accessBO 撞库请求业务对象
     * @return 用户uid
     */
    public String getUidFromUserMapping(AccessBO accessBO) {
        final String channel = accessBO.getChannel();
        String uid = accessBO.getUid();
        if (StringUtils.isBlank(uid) && StringUtils.isNotBlank(accessBO.getCuid())) {
            final UserMapping byChannelAndCuid = userRepository.findByChannelAndCuid(channel, accessBO.getCuid());
            uid = Optional.ofNullable(byChannelAndCuid).map(UserMapping::getUid).orElse(null);
        }
        if (StringUtils.isBlank(uid) && StringUtils.isNotBlank(accessBO.getIdNoMd5())) {
            final UserMapping byChannelAndIdNoMd5 = userRepository.findByChannelAndIdNoMd5(channel, accessBO.getIdNoMd5());
            uid = Optional.ofNullable(byChannelAndIdNoMd5).map(UserMapping::getUid).orElse(null);
        }
        if (StringUtils.isBlank(uid) && StringUtils.isNotBlank(accessBO.getMobileMd5())) {
            final UserMapping byChannelAndMobileMd5 = userRepository.findByChannelAndMobileMd5(channel, accessBO.getMobileMd5());
            uid = Optional.ofNullable(byChannelAndMobileMd5).map(UserMapping::getUid).orElse(null);
        }
        if (StringUtils.isBlank(uid) && StringUtils.isNotBlank(accessBO.getNameIdNoMd5())) {
            final UserMapping byChannelAndNameIdNoMd5 = userRepository.findByChannelAndNameIdNoMd5(channel, accessBO.getNameIdNoMd5());
            uid = Optional.ofNullable(byChannelAndNameIdNoMd5).map(UserMapping::getUid).orElse(null);
        }
        return uid;
    }

    /**
     * 设置手机号明文,身份证明文,uid
     *
     * @param accessBO     撞库业务对象
     * @param accessConfig 撞库配置
     */
    @Tracking(trackingNode = TrackingNode.API_APPLY_ACCESS_MD5DECODE, respFunction = "fillTrackingByAccessBO")
    public AccessBO fillAccessUserInfo(@TrackingParam(method = "fillTrackingByAccessBO") AccessBO accessBO, AccessConfig accessConfig) {
        final AccessFactor accessFactor = accessConfig.getAccessFactor();
        switch (accessFactor) {
            case MOBILE_MD5:
                this.fillAccessUserInfoByMobileMd5(accessBO);
                break;
            case CERTIFICATE_NO_MD5:
                this.fillAccessUserInfoByIdNoMd5(accessBO);
                break;
            case NAME_CERTIFICATE_NO_MD5:
                this.fillAccessUserInfoByNameIdNoMd5(accessBO);
                break;
            case MOBILE_MD5_AND_CERTIFICATE_NO_MD5:
                this.fillAccessUserInfoByMobileMd5(accessBO);
                this.fillAccessUserInfoByIdNoMd5(accessBO);
                break;
            default:
                throw new ApiBizException(ResponseEnum.NOT_SUPPORT_ACCESS_FACTOR);
        }
        // 兼容只有明文没有md5场景
        if (StringUtils.isBlank(accessBO.getIdNoMd5()) && StringUtils.isNotBlank(accessBO.getIdNo())) {
            accessBO.setIdNoMd5(DigestUtils.md5Hex(accessBO.getIdNo()));
        }
        if (StringUtils.isBlank(accessBO.getMobileMd5()) && StringUtils.isNotBlank(accessBO.getMobile())) {
            accessBO.setMobileMd5(DigestUtils.md5Hex(accessBO.getMobile()));
        }
        // 保存撞库用户信息
        this.updateAccessRecord(accessBO);
        return accessBO;
    }

    /**
     * 撞库风险撞库扩展参数-通用
     * 其他by渠道的扩展参数 网关层直接转换
     *
     * @param accessBO 撞库业务对象
     */
    @Tracking(trackingNode = TrackingNode.API_APPLY_ACCESS_RISK_DATA, respFunction = "fillTrackingByAccessBO")
    public AccessBO fillRiskAccessExtendData(@TrackingParam(method = "fillTrackingByAccessBO") AccessBO accessBO) {
        // 通用扩展参数
        AccessExtendFacts accessRiskData = accessBO.getAccessExtendFacts();
        accessRiskData.setIdNoMd5(StringUtils.defaultIfBlank(accessBO.getIdNoMd5(), StringUtils.EMPTY));
        accessRiskData.setMobileMd5(StringUtils.defaultIfBlank(accessBO.getMobileMd5(), StringUtils.EMPTY));
        accessRiskData.setNameIdNoMd5(StringUtils.defaultIfBlank(accessBO.getNameIdNoMd5(), StringUtils.EMPTY));
        accessRiskData.setUserName(StringUtils.defaultIfBlank(accessBO.getName(), StringUtils.EMPTY));
        accessRiskData.setUserNameLength(StringUtils.isBlank(accessBO.getName()) ? "0" : String.valueOf(accessBO.getName().length()));
        accessRiskData.setChannelCheck("1");
        accessRiskData.setApiAppenAuditNewVersion("1");
//        accessRiskData.setMobile(StringUtils.defaultIfBlank(accessBO.getMobile(), StringUtils.EMPTY));
//        accessRiskData.setIdentificationNo(StringUtils.defaultIfBlank(accessBO.getIdNo(), StringUtils.EMPTY));
        // 30天准入数据
        final AccessRecord lastAdmitRecordInDays = queryLastRecordInDays(accessBO.getChannel(), accessBO.getIdNoMd5(), 30, AccessScene.ACCESS);
        if (lastAdmitRecordInDays != null) {
            accessRiskData.setAdminLastResult30days(AccessStatus.ACCEPTED.equals(lastAdmitRecordInDays.getAccessStatus()) ? "1" : "0");
            accessRiskData.setAdminLastTime30days(DateUtil.format(lastAdmitRecordInDays.getCreatedAt(), "yyyyMMdd"));
        } else {
            accessRiskData.setAdminLastResult30days(StringUtils.EMPTY);
            accessRiskData.setAdminLastTime30days(StringUtils.EMPTY);
        }
        // 30天进件数据
        final AccessRecord lastApplyRecordInDays = queryLastRecordInDays(accessBO.getChannel(), accessBO.getIdNoMd5(), 30, AccessScene.CREDIT_APPLY);
        if (lastApplyRecordInDays != null) {
            accessRiskData.setApplyLastTime30days(DateUtil.format(lastApplyRecordInDays.getCreatedAt(), "yyyyMMdd"));
        } else {
            accessRiskData.setApplyLastTime30days(StringUtils.EMPTY);
        }
        return accessBO;
    }

    /**
     * 风险撞库
     *
     * @param accessBO 撞库业务对象
     * @return RiskAccessBO
     */
    @Tracking(trackingNode = TrackingNode.API_APPLY_ACCESS_RISK_CHECK, respFunction = "fillTrackingByRiskAccessBO")
    public RiskAccessBO auditApiAccess(@TrackingParam(method = "fillTrackingByAccessBO") AccessBO accessBO) {
        return delegatorFactory.getDelegator(IRiskDelegator.class).auditApiAccess(accessBO);
    }

    /**
     * 按身份证md5设置撞库信息
     *
     * @param accessBO 撞库业务对象
     */
    private void fillAccessUserInfoByIdNoMd5(AccessBO accessBO) {
        final String idNoMd5 = accessBO.getIdNoMd5();
        if (StringUtils.isBlank(idNoMd5)) {
            return;
        }
        CustomerHashBO customerHashBO = delegatorFactory.getDelegator(ICustomerCenterDelegator.class).getUserHashByMd5(idNoMd5, HashType.CERTIFICATE_NO_MD5);
        if (customerHashBO != null) {
            accessBO.setUid(customerHashBO.getUid());
            if (StringUtils.isBlank(accessBO.getMobile())) {
                accessBO.setMobile(customerHashBO.getMobile());
            }
            if (StringUtils.isBlank(accessBO.getIdNo())) {
                accessBO.setIdNo(customerHashBO.getCertificateNo());
            }
        }
    }

    /**
     * 按姓名和身份证md5设置撞库信息
     * @param accessBO 撞库业务对象
     */
    private void fillAccessUserInfoByNameIdNoMd5(AccessBO accessBO) {
        final String nameIdNoMd5 = accessBO.getNameIdNoMd5();
        if (StringUtils.isBlank(nameIdNoMd5)) {
            return;
        }
        CustomerHashBO customerHashBO = delegatorFactory.getDelegator(ICustomerCenterDelegator.class)
                .getUserHashByMd5(nameIdNoMd5, HashType.NAME_CERTIFICATE_NO_MD5, accessBO.getUserHashFromHbCustomerCenter());
        if (customerHashBO == null) {
            return;
        }
        accessBO.setUid(customerHashBO.getUid());
        accessBO.setMobile(customerHashBO.getMobile());
        accessBO.setIdNo(customerHashBO.getCertificateNo());
        if (StringUtils.isBlank(accessBO.getIdNoMd5()) && StringUtils.isNotBlank(customerHashBO.getCertificateNoHash())) {
            accessBO.setIdNoMd5(customerHashBO.getCertificateNoHash());
        }
        if (StringUtils.isBlank(accessBO.getMobileMd5()) && StringUtils.isNotBlank(customerHashBO.getMobileHash())) {
            accessBO.setMobileMd5(customerHashBO.getMobileHash());
        }
        if (StringUtils.isBlank(accessBO.getName()) && StringUtils.isNotBlank(customerHashBO.getName())) {
            accessBO.setName(customerHashBO.getName());
        }
    }

    /**
     * 按手机号md5设置撞库信息
     *
     * @param accessBO 撞库业务对象
     */
    private void fillAccessUserInfoByMobileMd5(AccessBO accessBO) {
        final String mobileMd5 = accessBO.getMobileMd5();
        if (StringUtils.isBlank(mobileMd5)) {
            return;
        }
        // 大数据彩虹表撞手机号明文
        String mobile = this.getAccessMobile(accessBO.getChannel(), accessBO.getMobile(), mobileMd5);
        if (mobile != null) {
            accessBO.setMobile(mobile);
            // 拿手机号明文查询用户信息
            final IUserDelegator userDelegator = delegatorFactory.getDelegator(IUserDelegator.class);
            UserBO userBO = userDelegator.getUserByMobileAndChannel(mobile, accessBO.getChannel());
            if (userBO != null) {
                accessBO.setUid(userBO.getUid());
            }
        } else {
            // 拿手机号md5查询用户信息
            CustomerHashBO customerHashBO = delegatorFactory.getDelegator(ICustomerCenterDelegator.class).getUserHashByMd5(mobileMd5, HashType.MOBILE_MD5);
            if (customerHashBO != null) {
                accessBO.setUid(customerHashBO.getUid());
                accessBO.setMobile(customerHashBO.getMobile());
                accessBO.setIdNo(customerHashBO.getCertificateNo());
            }
        }
    }


    /**
     * 根据手机号md5查询用户
     *
     * @param channel   渠道
     * @param mobile    手机号
     * @param mobileMd5 手机号md5
     * @return 手机号明文
     */
    public String getAccessMobile(String channel, String mobile, String mobileMd5) {
        if (StringUtils.isNotBlank(mobile)) {
            return mobile;
        }
        if (StringUtils.isNotBlank(mobileMd5)) {
            // 先通过手机号md5获取明文
            return delegatorFactory.getDelegator(IEtunnelDelegator.class).getMobileFromEtunnel(channel, mobileMd5);
        }
        return null;
    }

}
