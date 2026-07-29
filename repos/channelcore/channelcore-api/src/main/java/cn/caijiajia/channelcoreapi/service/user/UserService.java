package cn.caijiajia.channelcoreapi.service.user;

import cn.caijiajia.channelcoreapi.aspect.tracking.Tracking;
import cn.caijiajia.channelcoreapi.aspect.tracking.TrackingParam;
import cn.caijiajia.channelcoreapi.config.ChannelApiConfigs;
import cn.caijiajia.channelcoreapi.constants.CommonGraySwitch;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.credit.RealNameStatus;
import cn.caijiajia.channelcoreapi.constants.customer.CustomerMainStatus;
import cn.caijiajia.channelcoreapi.constants.trackaction.UploadTdActionType;
import cn.caijiajia.channelcoreapi.constants.tracking.TrackingNode;
import cn.caijiajia.channelcoreapi.constants.user.CloseStatusEnum;
import cn.caijiajia.channelcoreapi.constants.user.UserStatus;
import cn.caijiajia.channelcoreapi.domain.applycenter.AuditStatusBO;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.domain.credit.UserBaseInfo;
import cn.caijiajia.channelcoreapi.domain.customer.CustomerMainBO;
import cn.caijiajia.channelcoreapi.domain.user.UserBO;
import cn.caijiajia.channelcoreapi.domain.user.UserCloseBo;
import cn.caijiajia.channelcoreapi.domain.user.UserCloseCheckInfoBo;
import cn.caijiajia.channelcoreapi.domain.user.UserRegistryBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.applycenter.IApplyCenterDelegator;
import cn.caijiajia.channelcoreapi.integration.customercenter.ICustomerCenterDelegator;
import cn.caijiajia.channelcoreapi.integration.rocketmq.IRocketMqProductDelegator;
import cn.caijiajia.channelcoreapi.integration.user.IUserDelegator;
import cn.caijiajia.channelcoreapi.repository.CreditApplyRepository;
import cn.caijiajia.channelcoreapi.repository.UserCloseRepo;
import cn.caijiajia.channelcoreapi.repository.UserRepository;
import cn.caijiajia.channelcoreapi.repository.po.CreditApplyRecord;
import cn.caijiajia.channelcoreapi.repository.po.UserCloseRecord;
import cn.caijiajia.channelcoreapi.repository.po.UserMapping;
import cn.caijiajia.channelcoreapi.service.customer.CustomerService;
import cn.caijiajia.channelcoreapi.util.ConfigUtil;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * <pre>
 * 用户相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/14
 */
@Slf4j
@Service("apiUserService")
public class UserService {
    @Autowired
    private DelegatorFactory delegatorFactory;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CreditApplyRepository creditApplyRepository;
    @Autowired
    private UserOperationService userOperationService;
    @Autowired
    private CustomerService customerService;
    @Autowired
    private UserCloseRepo userCloseRepo;

    @Autowired
    private ChannelApiConfigs channelApiConfigs;
    @Autowired
    private ConfigUtil configUtil;

    /**
     * 中禾信支持一证多号注册
     *
     * @param creditApplyBO 进件信息
     * @return 用户信息
     */
    @Tracking(trackingNode = TrackingNode.API_APPLY_APPLY_REGISTER)
    public UserBO zhxUserRegister(@TrackingParam(method = "fillTrackingByCreditApplyBO") CreditApplyBO creditApplyBO) {
        final String channel = creditApplyBO.getChannel();
        final String cuid = creditApplyBO.getCuid();
        final UserBaseInfo userBaseInfo = creditApplyBO.getUserBaseInfo();
        final String mobile = userBaseInfo.getMobile();

        final ICustomerCenterDelegator customerCenterDelegator = delegatorFactory.getDelegator(ICustomerCenterDelegator.class);
        final IUserDelegator userDelegator = delegatorFactory.getDelegator(IUserDelegator.class);

        //查询用户实名信息
        final CustomerMainBO customerMainBO = customerCenterDelegator.queryCustomerMainByIdNo(userBaseInfo.getIdentificationNo());
        final String realNameUid = Optional.ofNullable(customerMainBO).filter(CustomerMainBO::getRealname).map(CustomerMainBO::getUid).orElse(null);

        UserBO userBO = userDelegator.userRegistry(channel, mobile, realNameUid);
        ValidateUtil.checkArgument(userBO != null, ResponseEnum.USER_REGISTER_ERROR);
        final String uid = userBO.getUid();
        checkAndSaveUserMapping(channel, uid, cuid, mobile, userBaseInfo);
        return userBO;
    }

    /**
     * 按手机号注册用户
     *
     * @param creditApplyBO 进件信息
     * @return 用户信息
     */
    @Tracking(trackingNode = TrackingNode.API_APPLY_APPLY_REGISTER)
    public UserBO userRegister(@TrackingParam(method = "fillTrackingByCreditApplyBO") CreditApplyBO creditApplyBO) {
        final String channel = creditApplyBO.getChannel();
        final String cuid = creditApplyBO.getCuid();
        final UserBaseInfo userBaseInfo = creditApplyBO.getUserBaseInfo();
        final String mobile = userBaseInfo.getMobile();
        // 查询或注册user
        final IUserDelegator userDelegator = delegatorFactory.getDelegator(IUserDelegator.class);
        UserBO userBO = userDelegator.getUserByMobileAndChannel(mobile, channel);
        if (userBO == null) {
            userBO = userDelegator.userRegistry(channel, mobile, null);
        }
        ValidateUtil.checkArgument(userBO != null, ResponseEnum.USER_REGISTER_ERROR);
        final String uid = userBO.getUid();
        checkAndSaveUserMapping(channel, uid, cuid, mobile, userBaseInfo);
        return userBO;
    }

    /**
     * 检查并保存用户映射关系
     *
     * @param channel      渠道
     * @param uid          用户uid
     * @param cuid         cuid
     * @param mobile       手机号
     * @param userBaseInfo 用户信息
     */
    private void checkAndSaveUserMapping(String channel, String uid, String cuid, String mobile, UserBaseInfo userBaseInfo) {
        final IUserDelegator userDelegator = delegatorFactory.getDelegator(IUserDelegator.class);
        // 检查uid是否已存在映射
        final UserMapping userMappingByChannelAndUid = userRepository.findByChannelAndUid(channel, uid);
        if (userMappingByChannelAndUid != null && !userMappingByChannelAndUid.getCuid().equals(cuid)) {
            throw new ApiBizException(ResponseEnum.USER_MAPPING_ERROR, "手机号已注册其他cuid");
        }
        // 检查cuid是否已存在映射
        UserMapping userMapping = userRepository.findByChannelAndCuidAndMobile(channel, cuid, mobile);
        if (userMapping != null && !userMapping.getUid().equals(uid)) {
            // 检查cuid已存在映射的uid是否已注销
            final UserBO userInfoByUid = userDelegator.getUserByUidAndChannel(userMapping.getUid(), userMapping.getChannel());
            if (userInfoByUid == null || this.isUserUnavailable(userInfoByUid)) {
                // 注销可以重新进件,需要把原映射关系删除
                userOperationService.closeAccount(userMapping);
            } else {
                throw new ApiBizException(ResponseEnum.USER_MAPPING_ERROR, "cuid已注册其他手机号");
            }
        }
        // 保存用户映射
        if (userMapping == null && userMappingByChannelAndUid == null) {
            saveUserMapping(channel, cuid, uid, userBaseInfo);
        }
    }

    private void saveUserMapping(String channel, String cuid, String uid, UserBaseInfo userBaseInfo) {
        final String mobile = userBaseInfo.getMobile();
        final String name = userBaseInfo.getName();
        final String identificationNo = userBaseInfo.getIdentificationNo();
        userRepository.save(new UserMapping()
                .setChannel(channel)
                .setCuid(cuid)
                .setUid(uid)
                .setName(name)
                .setMobile(mobile)
                .setIdNo(identificationNo)
                .setIdNoMd5(Optional.ofNullable(identificationNo).map(DigestUtils::md5Hex).orElse(null))
                .setMobileMd5(Optional.ofNullable(mobile).map(DigestUtils::md5Hex).orElse(null))
                .setNameIdNoMd5(getNameIdNoMd5(userBaseInfo)));
        final IRocketMqProductDelegator productDelegator = delegatorFactory.getDelegator(IRocketMqProductDelegator.class);
        // API用户注册行为归因消息
        productDelegator.uploadAction(channel, uid, mobile, UploadTdActionType.FIRST_LOGIN_COUNTS);
    }

    private String getNameIdNoMd5(UserBaseInfo userBaseInfo) {
        if (StringUtils.isBlank(userBaseInfo.getName()) || StringUtils.isBlank(userBaseInfo.getIdentificationNo())) {
            return null;
        }
        // 姓名+身份证MD5
        return DigestUtils.md5Hex(userBaseInfo.getName() + userBaseInfo.getIdentificationNo());
    }

    /**
     * 一证多手机号注册用户
     *
     * @param creditApplyBO 进件信息
     * @return 用户信息
     */
    @Tracking(trackingNode = TrackingNode.API_APPLY_APPLY_REGISTER)
    public UserBO oneIdCardMultiMobileUserRegister(@TrackingParam(method = "fillTrackingByCreditApplyBO") CreditApplyBO creditApplyBO) {
        final UserBaseInfo userBaseInfo = creditApplyBO.getUserBaseInfo();
        final String mobile = userBaseInfo.getMobile();
        final String idCardNo = userBaseInfo.getIdentificationNo();
        if (StringUtils.isAnyBlank(mobile, idCardNo)) {
            throw new ApiBizException(ResponseEnum.USER_REAL_NAME_ERROR, "手机号和身份证号不能为空");
        }

        // 根据进件身份证号查询客户信息
        List<CustomerMainBO> idCardCustomerMainBOList = customerService.queryCustomerMainByIdNos(Collections.singletonList(idCardNo));
        // 身份证实名数据校验
        CustomerMainBO idCardRealNameCustomerMainBO = customerService.idCardRealNameCheck(idCardCustomerMainBOList);

        // 根据手机号获取用户注册信息
        final IUserDelegator userDelegator = delegatorFactory.getDelegator(IUserDelegator.class);
        UserRegistryBO mobileUserRegistryBO = userDelegator.getUserRegistryByMobile(mobile);

        // 判断是否为“新户或不满足实名条件”
        boolean isNewUserOrNotMeetRealName = isNewUserOrNotMeetRealName(idCardRealNameCustomerMainBO, mobileUserRegistryBO);
        if (isNewUserOrNotMeetRealName) {
            // 不满足实名条件的新户，走正常注册流程
            return userRegister(creditApplyBO);
        }

        // 判断进件手机号是否被其他身份证实名
        mobileRealNameCheck(idCardRealNameCustomerMainBO, mobileUserRegistryBO);

        // 身份证实名 uid
        String idCardRealNameUid = Optional.ofNullable(idCardRealNameCustomerMainBO).map(CustomerMainBO::getUid).orElse("");
        ValidateUtil.checkArgument(StringUtils.isNotBlank(idCardRealNameUid), ResponseEnum.USER_REAL_NAME_ERROR, "实名数据异常,UID不能为空");

        // 身份证实名uid，对应AC用户授信审核状态检验
        applyCenterAuditStatusCheck(idCardRealNameUid);

        // 设置需要实名
        creditApplyBO.setRealNameStatus(RealNameStatus.NEED);
        // 查询用户映射
        final String channel = creditApplyBO.getChannel();
        final String cuid = creditApplyBO.getCuid();
        UserMapping userMapping = userRepository.findByChannelAndCuidAndMobile(channel, cuid, mobile);
        if (userMapping == null) {
            userMapping = userRepository.findByChannelAndCuid(channel, cuid);
        }
        UserBO userBO = new UserBO().setUid(idCardRealNameUid).setMobile(mobile);
        if (userMapping == null) {
            saveUserMapping(channel, cuid, userBO.getUid(), userBaseInfo);
            return userBO;
        }
        if (!Objects.equals(userBO.getUid(), userMapping.getUid())) {
            log.warn("检测到UID不一致!需要修改用户映射数据。UserBO:{}", JSON.toJSONString(userBO));
            UserMapping updateMapping = new UserMapping()
                    .setId(userMapping.getId())
                    .setUid(userBO.getUid())
                    .setMobile(mobile)
                    .setMobileMd5(Optional.ofNullable(mobile).map(DigestUtils::md5Hex).orElse(null))
                    .setUpdatedAt(LocalDateTime.now());
            userRepository.updateByPrimaryKey(updateMapping);
        }
        return userBO;
    }

    /**
     * 判断是否为“新户或不满足实名条件”
     *
     * @param idCardRealNameCustomerMainBO 进件身份证号实名客户数据
     * @param mobileUserRegistryBO         进件手机号注册用户信息
     * @return true-是；false-否
     */
    private boolean isNewUserOrNotMeetRealName(CustomerMainBO idCardRealNameCustomerMainBO,
                                               UserRegistryBO mobileUserRegistryBO) {
        // 获取进件手机号注册用户uid
        String mobileUserRegistryUid = Optional.ofNullable(mobileUserRegistryBO).map(UserRegistryBO::getUid).orElse("");
        Boolean idCardRealName = Optional.ofNullable(idCardRealNameCustomerMainBO).map(CustomerMainBO::getRealname).orElse(false);
        // 进件手机号为新户、进件身份证号为新户
        if (StringUtils.isBlank(mobileUserRegistryUid) && Objects.equals(Boolean.FALSE, idCardRealName)) {
            return true;
        }
        if (Objects.equals(Boolean.TRUE, idCardRealName)) {
            // 身份证实名 uid
            String idCardRealNameUid = Optional.ofNullable(idCardRealNameCustomerMainBO).map(CustomerMainBO::getUid).orElse("");
            if (StringUtils.isBlank(idCardRealNameUid)) {
                throw new ApiBizException(ResponseEnum.USER_REAL_NAME_ERROR, "实名数据异常,UID不能为空");
            }
            // 身份证实名uid 与 手机号注册用户uid 是否一致，一致则为新户
            return Objects.equals(idCardRealNameUid, mobileUserRegistryUid);
        }

        return true;
    }


    /**
     * 手机号实名校验
     * 判断进件手机号是否被其他身份证实名
     *
     * @param idCardRealNameCustomerMainBO 进件身份证号实名客户数据
     * @param mobileUserRegistryBO         进件手机号注册用户信息
     */
    private void mobileRealNameCheck(CustomerMainBO idCardRealNameCustomerMainBO,
                                     UserRegistryBO mobileUserRegistryBO) {
        // 获取进件手机号注册用户uid
        String mobileUserRegistryUid = Optional.ofNullable(mobileUserRegistryBO).map(UserRegistryBO::getUid).orElse("");
        if (StringUtils.isBlank(mobileUserRegistryUid)) {
            return;
        }
        // 根据手机号注册用户uid，查询客户信息
        CustomerMainBO mobileCustomerMainBO = customerService.queryMainInfo(mobileUserRegistryUid);
        // 手机号注册用户已实名
        if (mobileCustomerMainBO != null && Objects.equals(Boolean.TRUE, mobileCustomerMainBO.getRealname())) {
            // 身份证实名 uid
            String idCardRealNameUid = Optional.ofNullable(idCardRealNameCustomerMainBO).map(CustomerMainBO::getUid).orElse(null);
            // 判断手机号注册用户实名 uid 与 身份证实名 uid 是否一致
            if (!Objects.equals(mobileCustomerMainBO.getUid(), idCardRealNameUid)) {
                throw new ApiBizException(ResponseEnum.USER_REAL_NAME_ERROR, "进件手机号已经被其他身份证实名");
            }
        }
    }

    /**
     * 身份证实名uid，对应AC用户授信审核状态检验
     *
     * @param idCardRealNameUid 进件身份证实名uid
     */
    private void applyCenterAuditStatusCheck(String idCardRealNameUid) {
        // 根据身份证实名uid，查询AC用户授信审核状态
        final IApplyCenterDelegator applyCenterDelegator = delegatorFactory.getDelegator(IApplyCenterDelegator.class);
        AuditStatusBO auditStatusBO = applyCenterDelegator.auditStatus(idCardRealNameUid);
        if (auditStatusBO == null) {
            return;
        }
        if (Objects.equals(CustomerMainStatus.AUDITING.name(), auditStatusBO.getHeavyStatus())
                || Objects.equals(CustomerMainStatus.AUDITING.name(), auditStatusBO.getLightStatus())) {
            throw new ApiBizException(ResponseEnum.USER_REAL_NAME_ERROR, "进件身份证号正在审核中");
        }
    }

    /**
     * 根据渠道和cuid和applySerial获取uid
     *
     * @param channel     channel
     * @param cuid        cuid
     * @param applySerial applySerial
     * @return uid
     */
    public Optional<String> getUid(String channel, String cuid, String applySerial) {
        Optional<String> uid = Optional.empty();
        if (StringUtils.isNotBlank(cuid)) {
            uid = this.getUid(channel, cuid);
        }
        if (!uid.isPresent() && StringUtils.isNotBlank(applySerial)) {
            uid = this.getUidByApplySerial(channel, applySerial);
        }
        return uid;

    }

    /**
     * 根据渠道和cuid和applySerial获取uid
     *
     * @param channel     channel
     * @param cuid        cuid
     * @param applySerial applySerial
     * @return uid
     */
    public Optional<String> getUidWithClosed(String channel, String cuid, String applySerial) {
        Optional<String> uid = Optional.empty();
        if (StringUtils.isNotBlank(cuid)) {
            uid = this.getUidWithClosed(channel, cuid);
        }
        if (!uid.isPresent() && StringUtils.isNotBlank(applySerial)) {
            uid = this.getUidByApplySerial(channel, applySerial);
        }
        return uid;

    }

    /**
     * 根据applySerial获取uid
     *
     * @param channel     channel
     * @param applySerial 授信流水号
     * @return uid
     */
    private Optional<String> getUidByApplySerial(String channel, String applySerial) {
        CreditApplyRecord creditApplyRecord = creditApplyRepository.findByChannelAndRequestSerial(channel, applySerial);
        return Optional.ofNullable(creditApplyRecord).map(CreditApplyRecord::getUid);

    }

    /**
     * 根据渠道和cuid获取uid
     *
     * @param channel 渠道
     * @param cuid    cuid
     * @return uid
     */
    public Optional<String> getUid(String channel, String cuid) {
        UserMapping userMapping = userRepository.findByChannelAndCuid(channel, cuid);
        return Optional.ofNullable(userMapping).map(UserMapping::getUid);

    }

    /**
     * 根据渠道和cuid获取uid
     *
     * @param channel 渠道
     * @param cuid    cuid
     * @return uid
     */
    public Optional<String> getUidWithClosed(String channel, String cuid) {
        UserMapping userMapping = userRepository.findByChannelAndCuidWithClosed(channel, cuid);
        return Optional.ofNullable(userMapping).map(UserMapping::getUid);

    }

    /**
     * 判断用户是否注销
     *
     * @param uid     uid
     * @param channel 渠道
     * @return true:已注销 ，false:未注销
     */
    public boolean isClosed(String uid, String channel) {
        final IUserDelegator userDelegator = delegatorFactory.getDelegator(IUserDelegator.class);
        UserBO userInfo = userDelegator.getUserByUidAndChannel(uid, channel);
        return userInfo == null || this.isUserUnavailable(userInfo);
    }

    /**
     * 根据uid和渠道获取用户信息
     *
     * @param uid     uid
     * @param channel 渠道
     * @return 用户信息
     */
    public UserBO getUserInfoUidAndChannel(String uid, String channel) {
        final IUserDelegator userDelegator = delegatorFactory.getDelegator(IUserDelegator.class);
        return userDelegator.getUserByUidAndChannel(uid, channel);
    }

    /**
     * 根据渠道，渠道流水号或cuid获取内部uid，获取不到时抛出 ApiBizException 异常
     * 1.渠道流水号不为空时，根据渠道和渠道流水号获取uid，获取不到时抛出异常
     * 2.渠道cuid不为空时，根据渠道和cuid获取uid，获取不到时抛出异常
     *
     * @param channel     渠道
     * @param applySerial 渠道申请流水号
     * @param cuid        渠道用户ID
     * @return 内部uid
     */
    public String getUidOrThrow(String channel, String cuid, String applySerial) {
        final Optional<String> uid = this.getUid(channel, cuid, applySerial);
        return uid.orElseThrow(() -> new ApiBizException(ResponseEnum.USER_NOT_EXIST));
    }

    /**
     * 根据渠道，渠道流水号或cuid获取内部uid(包含已注销)，获取不到时抛出 ApiBizException 异常
     * 1.渠道流水号不为空时，根据渠道和渠道流水号获取uid，获取不到时抛出异常
     * 2.渠道cuid不为空时，根据渠道和cuid获取uid，获取不到时抛出异常
     *
     * @param channel     渠道
     * @param applySerial 渠道申请流水号
     * @param cuid        渠道用户ID
     * @return 内部uid
     */
    public String getUidWithClosedOrThrow(String channel, String cuid, String applySerial) {
        final Optional<String> uid = this.getUidWithClosed(channel, cuid, applySerial);
        return uid.orElseThrow(() -> new ApiBizException(ResponseEnum.USER_NOT_EXIST));
    }

    /**
     * 根据渠道，渠道流水号或cuid获取内部uid，获取不到时抛出 ApiBizException 异常
     * 1.渠道流水号不为空时，根据渠道和渠道流水号获取uid，获取不到时抛出异常
     * 2.渠道cuid不为空时，根据渠道和cuid获取uid，获取不到时抛出异常
     *
     * @param channel     渠道
     * @param applySerial 渠道申请流水号
     * @param cuid        渠道用户ID
     * @return 内部uid
     */
    public UserMapping getUserMappingOrThrow(String channel, String cuid, String applySerial) {
        final UserMapping userMapping = this.getUserMapping(channel, cuid, applySerial);
        ValidateUtil.checkArgument(userMapping != null, ResponseEnum.USER_NOT_EXIST);
        return userMapping;
    }

    /**
     * 根据渠道和cuid和applySerial获取uid
     *
     * @param channel     channel
     * @param cuid        cuid
     * @param applySerial applySerial
     * @return uid
     */
    public UserMapping getUserMapping(String channel, String cuid, String applySerial) {
        UserMapping userMapping = null;
        if (StringUtils.isNotBlank(cuid)) {
            userMapping = userRepository.findByChannelAndCuid(channel, cuid);
        }
        if (userMapping == null && StringUtils.isNotBlank(applySerial)) {
            CreditApplyRecord creditApplyRecord = creditApplyRepository.findByChannelAndRequestSerial(channel, applySerial);
            if (creditApplyRecord != null) {
                userMapping = userRepository.findByChannelAndCuid(channel, creditApplyRecord.getCuid());
            }
        }
        return userMapping;
    }

    /**
     * 根据渠道和uid获取用户映射
     *
     * @param channel channel
     * @param uid     用户id
     * @return UserMapping
     */
    public UserMapping getUserMappingOrThrow(String channel, String uid) {
        final UserMapping userMapping = userRepository.findByChannelAndUid(channel, uid);
        ValidateUtil.checkArgument(userMapping != null, ResponseEnum.USER_NOT_EXIST);
        return userMapping;
    }

    /**
     * 根据渠道和uid获取用户映射
     *
     * @param channel channel
     * @param uid     用户id
     * @return UserMapping
     */
    public UserMapping getUserMapping(String channel, String uid) {
        return userRepository.findByChannelAndUid(channel, uid);
    }

    /**
     * 根据渠道和cuid获取用户信息
     *
     * @param channel 渠道
     * @param cuid    cuid
     * @return 用户信息
     */
    public UserMapping getUserByCuidAndChannel(String channel, String cuid) {
        return userRepository.findByChannelAndCuid(channel, cuid);
    }

    /**
     * 根据用户id获取用户信息
     *
     * @param uid 用户id
     * @return 用户信息
     */
    public List<UserMapping> getListByUid(String uid) {
        return userRepository.findListByUid(uid);
    }

    /**
     * 关闭用户
     *
     * @param userCloseBo 关闭用户参数
     */
    public void checkAndCloseUser(UserCloseBo userCloseBo) {
        // 初始化关闭记录
        saveUserCloseRecord(userCloseBo);
        if (CloseStatusEnum.SUCCESS == userCloseBo.getStatus()) {
            log.info("【用户注销】用户注销幂等成功，uid:{}", userCloseBo.getUid());
            return;
        }
        Indicator checkCloseStatus = channelApiConfigs.getCheckCloseStatus().get(userCloseBo.getChannel());
        // 校验是否能注销
        if (Indicator.Y.equals(checkCloseStatus)) {
            checkCloseUser(userCloseBo);
            if (CloseStatusEnum.FAIL == userCloseBo.getStatus()) {
                log.info("【用户注销】用户注销校验失败，uid:{}， reason[{}]", userCloseBo.getUid(), userCloseBo.getErrorMessage());
                return;
            }
        }
        boolean isGray = configUtil.commonInGray(CommonGraySwitch.ZHX_ONE_ID_MULTI_MOBILE, userCloseBo.getChannel(), userCloseBo.getMobile());
        if (isGray) {
            closeUserV2(userCloseBo);
        } else {
            closeUser(userCloseBo);
        }
    }

    private void saveUserCloseRecord(UserCloseBo userCloseBo) {
        UserCloseRecord userCloseRecord = userCloseRepo.findOneBySerialAndChannel(userCloseBo.getChannel(), userCloseBo.getRequestSerial());
        if (userCloseRecord != null) {
            ValidateUtil.checkArgument(StringUtils.equals(userCloseRecord.getUid(), userCloseBo.getUid()), ResponseEnum.ACCOUNT_CLOSE_ERROR, "流水号存在，且uid不一致");
            if (CloseStatusEnum.SUCCESS.name().equals(userCloseRecord.getStatus())) {
                userCloseBo.setStatus(CloseStatusEnum.SUCCESS);
                return;
            }
            userCloseRepo.updateUserCloseStatus(userCloseBo.getChannel(), userCloseBo.getRequestSerial(), CloseStatusEnum.FAIL.name(), CloseStatusEnum.PROCESSING.name(), null, null);
        } else {
            userCloseRepo.insertUserCloseRecord(userCloseBo.getChannel(), userCloseBo.getRequestSerial(), userCloseBo.getUid(), userCloseBo.getCuid(), CloseStatusEnum.PROCESSING.name());
        }
        userCloseBo.setStatus(CloseStatusEnum.PROCESSING);
    }

    private void checkCloseUser(UserCloseBo userCloseBo) {
        final ICustomerCenterDelegator customerCenterDelegator = delegatorFactory.getDelegator(ICustomerCenterDelegator.class);
        UserCloseCheckInfoBo userCloseCheckInfoBo = customerCenterDelegator.checkCloseUser(userCloseBo.getUid());
        if (!Indicator.isTrue(userCloseCheckInfoBo.getCheckResult())) {
            userCloseBo.setStatus(CloseStatusEnum.FAIL);
            userCloseBo.setErrorEnum(ResponseEnum.ACCOUNT_CLOSE_CHECK_FAIL);
            userCloseBo.setErrorMessage(userCloseCheckInfoBo.getMsg());
            userCloseRepo.updateUserCloseStatus(userCloseBo.getChannel(), userCloseBo.getRequestSerial(), CloseStatusEnum.PROCESSING.name(), CloseStatusEnum.FAIL.name(), String.valueOf(userCloseBo.getErrorEnum().getCode()), userCloseBo.getErrorMessage());
        }
    }

    private void closeUser(UserCloseBo userCloseBo) {
        try {
            final IUserDelegator userDelegator = delegatorFactory.getDelegator(IUserDelegator.class);
            userDelegator.closeUser(userCloseBo.getUid());
            final ICustomerCenterDelegator customerCenterDelegator = delegatorFactory.getDelegator(ICustomerCenterDelegator.class);
            customerCenterDelegator.closeUser(userCloseBo.getUid());
            userRepository.closed(userCloseBo.getChannel(), userCloseBo.getUid());
            userCloseBo.setStatus(CloseStatusEnum.SUCCESS);
            userCloseRepo.updateUserCloseStatus(userCloseBo.getChannel(), userCloseBo.getRequestSerial(), CloseStatusEnum.PROCESSING.name(), CloseStatusEnum.SUCCESS.name(), null, null);
        } catch (Exception e) {
            log.error("【用户注销】调用异常，uid[{}]", userCloseBo.getUid(), e);
            userCloseBo.setStatus(CloseStatusEnum.FAIL);
            userCloseBo.setErrorEnum(ResponseEnum.ACCOUNT_CLOSE_ERROR);
            userCloseBo.setErrorMessage(ResponseEnum.ACCOUNT_CLOSE_ERROR.getMsg());
            userCloseRepo.updateUserCloseStatus(userCloseBo.getChannel(), userCloseBo.getRequestSerial(), CloseStatusEnum.PROCESSING.name(), CloseStatusEnum.FAIL.name(), String.valueOf(userCloseBo.getErrorEnum().getCode()), ResponseEnum.ACCOUNT_CLOSE_ERROR.getMsg());
        }
    }


    /**
     * 用户注销 支持一证多号
     * 注销流程：
     * 1. 按渠道注销用户
     * 2. 注销用户映射关系
     * 3. 检查该 uid 在所有渠道是否都已注销
     * 4. 如果所有渠道都已注销，则注销客户中心的用户数据
     *
     * @param userCloseBo 用户注销参数
     */
    private void closeUserV2(UserCloseBo userCloseBo) {
        try {
            final IUserDelegator userDelegator = delegatorFactory.getDelegator(IUserDelegator.class);
            final ICustomerCenterDelegator customerCenterDelegator = delegatorFactory.getDelegator(ICustomerCenterDelegator.class);

            userDelegator.close(userCloseBo.getChannel(), userCloseBo.getUid());
            userRepository.closed(userCloseBo.getChannel(), userCloseBo.getUid());

            List<UserMapping> userMappingList = userRepository.findListByUid(userCloseBo.getUid());
            if (CollectionUtils.isEmpty(userMappingList)) {
                log.info("【用户注销】用户所有渠道都已注销，注销客户中心, uid:[{}]", userCloseBo.getUid());
                customerCenterDelegator.closeUser(userCloseBo.getUid());
            }
            userCloseBo.setStatus(CloseStatusEnum.SUCCESS);
            userCloseRepo.updateUserCloseStatus(userCloseBo.getChannel(), userCloseBo.getRequestSerial(), CloseStatusEnum.PROCESSING.name(), CloseStatusEnum.SUCCESS.name(), null, null);
        } catch (Exception e) {
            log.error("【用户注销】调用异常，uid[{}]", userCloseBo.getUid(), e);
            userCloseBo.setStatus(CloseStatusEnum.FAIL);
            userCloseBo.setErrorEnum(ResponseEnum.ACCOUNT_CLOSE_ERROR);
            userCloseBo.setErrorMessage(ResponseEnum.ACCOUNT_CLOSE_ERROR.getMsg());
            userCloseRepo.updateUserCloseStatus(userCloseBo.getChannel(), userCloseBo.getRequestSerial(), CloseStatusEnum.PROCESSING.name(), CloseStatusEnum.FAIL.name(), String.valueOf(userCloseBo.getErrorEnum().getCode()), ResponseEnum.ACCOUNT_CLOSE_ERROR.getMsg());
        }
    }

    /**
     * 用户中心用户状态优化，channelcores是否启用适配
     *
     * @return true-启用 false-未启用
     */
    private boolean isUserStatusAdaptedEnabled() {
        return configUtil.commonInGray(CommonGraySwitch.USER_STATUS_ADAPTED, null, null);
    }

    /**
     * 用户状态是否注销
     *
     * @param userStatus    用户状态
     * @param userAvailable 用户是否可用
     * @return true-注销 false-非注销
     */
    public boolean isUserCancelled(UserStatus userStatus, Boolean userAvailable) {
        // 用户中心用户状态优化，channelcore进行适配
        if (isUserStatusAdaptedEnabled()) {
            return Boolean.FALSE.equals(userAvailable);
        }
        // 适配前的逻辑
        return UserStatus.isClosed(userStatus);
    }


    /**
     * 用户是否不可用
     *
     * @param userBO 用户信息
     * @return true-不可用 false-可用
     */
    public boolean isUserUnavailable(UserBO userBO) {
        // 用户中心用户状态优化，channelcore进行适配
        if (isUserStatusAdaptedEnabled()) {
            // 用户不可用
            return userBO != null && Boolean.FALSE.equals(userBO.getUserAvailable());
        }
        // 适配前的逻辑
        return userBO != null && UserStatus.isClosed(userBO.getStatus());
    }
}