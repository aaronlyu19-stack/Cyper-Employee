package cn.caijiajia.channelcore.service.common.user.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;


import cn.caijiajia.channelcore.service.common.user.UserInfoHelper;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcoreapi.repository.UserProductInfoRepository;
import cn.caijiajia.channelcoreapi.repository.po.UserProductInfo;
import cn.caijiajia.customercenter.sdk.CustomerFeignClientProxy;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import cn.caijiajia.applycenter.common.resp.audit.AuditStatusResp;
import cn.caijiajia.applycenter.feignclient.ApplycenterFeignClient;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.cardengine.common.constant.BizTypeCode;
import cn.caijiajia.cardengine.common.constant.SystemNoCode;
import cn.caijiajia.cardengine.common.req.BindDefaultDebitCardReq;
import cn.caijiajia.cardengine.feign.SignDebitCardFeignClient;
import cn.caijiajia.channelcore.constants.FlowNodeConstants;
import cn.caijiajia.channelcore.constants.enums.UserStatusEnum;
import cn.caijiajia.channelcore.dal.mybatis.dao.UserInfoMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoClosedWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfoClosed;
import cn.caijiajia.channelcore.dal.mybatis.model.proce.UserProductInfoResp;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.mqdto.UploadTdActionData;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.payment.PaymentDelegator;
import cn.caijiajia.channelcore.integration.http.feign.user.UserFeignClient;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.user.UserBO;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.track.action.TrackActionUploadService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.customercenter.base.req.customer.CustomerBatchQueryReq;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.customer.CustomerInfoDto;
import cn.caijiajia.customercenter.base.resp.customer.CustomerMainDto;
import cn.caijiajia.customercenter.feignclient.CustomerFeignClient;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.paymentengine.common.enums.TransTypeEnum;
import cn.caijiajia.paymentengine.common.request.BindDefaultCardReq;
import cn.caijiajia.user.common.resp.UserRegistryResp;
import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.common.resp.UserVo;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;

/**
 * @author
 * @description 用户相关的服务
 * @date 2020/6/3 5:18 下午
 */
@Slf4j
@Service
public class UserServiceImpl implements IUserService {

    @Autowired
    private UserInfoWrapMapper userInfoWrapMapper;
    @Autowired
    private UserInfoMapper userInfoMapper;
    @Autowired
    private UserFeignClient userFeignClient;
    @Autowired
    private cn.caijiajia.user.feignclient.UserFeignClient userFeignClientOrig;
    @Autowired
    private CustomerFeignClient customerFeignClient;
    @Autowired
    private SignDebitCardFeignClient signDebitCardFeignClient;
    @Autowired
    private ApplycenterFeignClient applycenterFeignClient;
    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private ILendBasicService lendBasicService;
    @Autowired
    private TrackActionUploadService trackActionUpload;
    @Autowired
    private Configs configs;
    @Autowired
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;
    @Autowired
    private PaymentDelegator paymentDelegator;
    @Autowired
    private UserInfoClosedWrapMapper userInfoClosedWrapMapper;
    @Autowired
    private UserProductInfoRepository userProductInfoRepository;
    @Autowired
    private CustomerFeignClientProxy customerFeignClientProxy;
    @Autowired
    private UserInfoHelper userInfoHelper;

    /*
     * 根据cuid查询注册用户信息
     * */
    @Override
    public UserInfo queryByCuid(String cuid) {
        return userInfoWrapMapper.queryByCuid(cuid);
    }

    /*
     * 根据cuid和channel查询注册用户信息
     * */
    @Override
    public UserInfo queryByCuidAndChannel(String cuid, String channel) {
        return userInfoWrapMapper.queryByCuidAndChannel(cuid, channel);
    }

    /**
     * 根据用户ID（cuid）和渠道（channel）查询正常或注销状态的用户信息
     * 该方法首先尝试查询正常状态的用户信息，如果未找到，则尝试查询关闭状态的用户信息
     * 如果找到了关闭状态的用户信息，则将其转换为UserInfo对象并返回
     *
     * @param cuid 用户ID，用于查询用户信息
     * @param channel 渠道，用于查询用户信息
     * @return UserInfo对象，包含查询到的用户信息，如果没有找到则返回null
     */
    @Override
    public UserInfo queryNormalAndColseByCuidAndChannel(String cuid, String channel) {
        // 查询正常状态的用户信息
        UserInfo userInfo = userInfoWrapMapper.queryByCuidAndChannel(cuid, channel);
        if(Objects.isNull(userInfo)){
            // 如果没有找到正常状态的用户信息，则查询注销状态的用户信息
            UserInfoClosed userInfoClosed = userInfoClosedWrapMapper.queryByCuidAndChannel(cuid, channel);
            if(Objects.nonNull(userInfoClosed)){
                // 找到了注销状态的用户信息，将其转换为UserInfo对象
                userInfo = new UserInfo();
                BeanUtils.copyProperties(userInfoClosed, userInfo);
            }
        }
        // 返回用户信息对象
        return userInfo;
    }

    /*
     * 根据uid和channel查询注册用户信息
     * */
    @Override
    public UserInfo queryByUidAndChannel(String uid, String channel) {
        return userInfoWrapMapper.queryByUidAndChannel(uid, channel);
    }

    /*
     * 根据uid查询注册用户信息
     * */
    @Override
    public UserInfo queryByUid(String uid) {
        return userInfoWrapMapper.queryByUid(uid);
    }

    @Override
    public List<UserInfo> queryListByUid(String uid) {
        return userInfoWrapMapper.queryListByUid(uid);
    }

    /*
     * 根据渠道用户号和channel更新默认卡
     * */
    @Override
    public void updateDefaultCard(String cuid, String channel, BindCard bindCard, String bank, String assetId) {
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);
        userInfoWrapMapper.updateDefaultCard(cuid, channel, bindCard.getBankCardNo());
        //根据资金方调用cardEngine设置默认卡
        BindDefaultDebitCardReq bindDefaultDebitCardReq = new BindDefaultDebitCardReq();
        bindDefaultDebitCardReq.setUid(bindCard.getUid());
        bindDefaultDebitCardReq.setRequestSource(HttpReqContextLocal.getChannel());
        bindDefaultDebitCardReq.setCardId(bindCard.getCardId());
        bindDefaultDebitCardReq.setAssetBank(bank);
        bindDefaultDebitCardReq.setAssetProductId(assetId);
        bindDefaultDebitCardReq.setBizType(BizTypeCode.valueOf(channelConfig.getChannelBaseConfig().getBusinessType()));

        try {
            this.bindDefaultCard(channel, bindCard, bindDefaultDebitCardReq);
        } catch (Exception e) {
            log.warn("借款设置默认卡失败", e);
            throw new ServiceException(ChannelBusinessErrorEnum.SET_DEFAULT_CARD_ERROR.getCode(), ChannelBusinessErrorEnum.SET_DEFAULT_CARD_ERROR.getMsg());
        }

    }

    /*
     * 还款根据放款资方信息重新设置默认卡
     * */
    @Override
    public void repayUpdateDefaultCard(LendOrder lendOrder, BindCard bindCard) {
        LendOrderExt lendOrderExt = lendOrderExtWrapMapper.queryExtByOrderNo(lendOrder.getOrderNo());
        userInfoWrapMapper.updateDefaultCard(lendOrder.getCuid(), lendOrder.getChannel(), bindCard.getBankCardNo());
        //根据资金方调用cardEngine设置默认卡
        BindDefaultDebitCardReq bindDefaultDebitCardReq = new BindDefaultDebitCardReq();
        bindDefaultDebitCardReq.setUid(bindCard.getUid());
        bindDefaultDebitCardReq.setRequestSource(ParameterThreadLocal.getRequestChannel());
        bindDefaultDebitCardReq.setCardId(bindCard.getCardId());
        bindDefaultDebitCardReq.setAssetBank(lendOrderExt.getBank());
        bindDefaultDebitCardReq.setAssetProductId(lendOrderExt.getAssetId());
        bindDefaultDebitCardReq.setBizType(BizTypeCode.valueOf(configsUtil.getChannelBusinessType(lendOrder.getChannel())));

        try {
            this.bindDefaultCard(lendOrder.getChannel(), bindCard, bindDefaultDebitCardReq);
        } catch (Exception e) {
            log.warn("还款设置默认卡失败", e);
            throw new ServiceException(ChannelBusinessErrorEnum.SET_DEFAULT_CARD_ERROR.getCode(), ChannelBusinessErrorEnum.SET_DEFAULT_CARD_ERROR.getMsg());
        }
    }

    @Override
    public UserProductInfoResp getUserProductInfo(String uid) {
        // 从迁移表查询
        UserProductInfoResp userProductInfoResp = this.getUserProductInfoFromMigration(uid);
        if (userProductInfoResp != null) {
            return userProductInfoResp;
        }
        userProductInfoResp = userInfoWrapMapper.getUserProductInfo(uid);
        if (userProductInfoResp != null) {
            //如果归因需要转换渠道，则替换渠道名称
            Map<String, String> channelTrackNameMapping = configs.getChannelTrackNameMapping();
            if (channelTrackNameMapping.get(userProductInfoResp.getChannel()) != null) {
                userProductInfoResp.setChannel(channelTrackNameMapping.get(userProductInfoResp.getChannel()));
            }
        }
        return userProductInfoResp;
    }

    /**
     * 从新表 user_product_info 查询用户信息
     *
     * @param uid 用户uid
     * @return 用户信息
     */
    private UserProductInfoResp getUserProductInfoFromMigration(String uid) {
        final UserProductInfo userProductInfo = userProductInfoRepository.findOneByUid(uid);
        if (userProductInfo == null) {
            return null;
        }

        UserProductInfoResp userProductInfoResp = new UserProductInfoResp();
        BeanUtils.copyProperties(userProductInfo, userProductInfoResp);

        // 设置注册时间(需要判空避免NPE)
        if (userProductInfo.getCreatedAt() != null) {
            userProductInfoResp.setRegisterAt(DateUtil.localDateTimeToDate(userProductInfo.getCreatedAt()));
        }
        if (userProductInfo.getAuditAt() != null) {
            userProductInfoResp.setAuditAt(DateUtil.localDateTimeToDate(userProductInfo.getAuditAt()));
        }
        userProductInfoResp.setAuditStatus(userProductInfo.getAuditStatus());

        // 查询客户中心获取手机号和申完时间
        enrichUserInfoFromCustomerCenter(uid, userProductInfoResp);

        return userProductInfoResp;
    }

    /**
     * 从客户中心补充用户信息
     *
     * @param uid 用户uid
     * @param userProductInfoResp 用户信息响应对象
     */
    private void enrichUserInfoFromCustomerCenter(String uid, UserProductInfoResp userProductInfoResp) {
        try {
            List<UserApplyInfoResp> userApplyInfoRespList =
                    customerFeignClientProxy.getUserApplyInfo(UserApplyInfoReq.builder().uid(uid).build());
            if (CollectionUtils.isNotEmpty(userApplyInfoRespList)) {
                UserApplyInfoResp infoResp = userApplyInfoRespList.get(0);
                userProductInfoResp.setMobile(infoResp.getMobile());
                userProductInfoResp.setApplyAt(infoResp.getCreatedAt());
            }
        } catch (Exception e) {
            log.error("查询客户中心用户申请信息失败,uid: {}", uid, e);
            // 不阻断主流程,继续返回基本信息
        }
    }

    /**
     * 注册新用户
     * @param channel channel
     * @param cuid cuid
     * @param mobile mobile
     * @param md5 md5
     * @return UserInfo
     */
    @Override
    @FlowNode(nodeId = FlowNodeConstants.CREDIT_REGISTER_USER, contextSourceType = ContextSourceType.METHOD_PARAM)
    public UserInfo registerUser(String channel, String cuid, String mobile, String md5) {
        if (StringUtils.isBlank(mobile) || StringUtils.isBlank(cuid)) {
            throw new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR);
        }
        UserVo userVo = null;
        try {
            //新户调用中台生成uid
            userVo = userFeignClient.openLogin(mobile);
        } catch (Exception e) {
            log.error("【注册】调用user系统/openLogin/{" + mobile + "}服务异常.", e);
        }
        if (userVo == null || StringUtils.isBlank(userVo.getUid())) {
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR);
        }
        log.info("注册用户->渠道:{}手机号:{} uid:{}..", channel, mobile, userVo.getUid());
        UserInfo userInfo = userInfoWrapMapper.getUserByMobile(channel, cuid, mobile);
        if (null == userInfo) {
            userInfo = insertUserInfo(channel, cuid, userVo, md5);
            //插入注册用户，发送注册信息
            trackActionUpload.uploadAction(userInfo.getUid(), mobile, UploadTdActionData.Type.FIRST_LOGIN_COUNTS);
        }
        return userInfo;
    }

    /////////////// 一个身份证多手机号注册
    @Override
    public UserBO newUserRegiByRealNameCheck(String channel, String cuid, String idNumber, String mobile,
    		String md5) {
    	if (StringUtils.isBlank(mobile) || StringUtils.isBlank(cuid) 
    			|| StringUtils.isBlank(idNumber)) {
            throw new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR);
        } ;
        UserRegistryResp mobileSta = null;
        try {
        	mobileSta = userFeignClientOrig.getUserRegistryByMobile(mobile);
		} catch (Exception e) {
			throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode()
					,ChannelBusinessErrorEnum.SERVICE_ERROR.getMsg(),e);
		}
        ResponseData<List<CustomerInfoDto>> customerIDnumber = null;
        try {
        	customerIDnumber = customerFeignClient.queryInfoBatch(CustomerBatchQueryReq.builder()
            		.certificateNos(Arrays.asList(idNumber))
            		.build());
        	Assert.isTrue(customerIDnumber.isSuccess(),"[用户注册节点]根据身份证号查询实名信息失败");
		} catch (Exception e) {
			throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode()
					,ChannelBusinessErrorEnum.SERVICE_ERROR.getMsg(),e);
		}
        List<CustomerInfoDto> customerInfo = this.idNumberMultipleRealNameCheck(customerIDnumber);
        CustomerInfoDto customerIDnumberInfo = customerInfo.isEmpty()?null:customerInfo.get(0);
        boolean isNewUser = this.isNewUserDissatRealName(mobileSta,customerIDnumberInfo);
        UserBO.UserBOBuilder userBOBuilder = UserBO.builder();
        if (isNewUser) {
        	UserVo userVo = null;
            try {
                userVo = userFeignClient.openLogin(mobile);
            } catch (Exception e) {
            	String errStr = StrUtil.format("[用户注册节点][根据手机号获取UID] 接口调用异常! {}", mobile) ;
                log.error(errStr, e);
            }
            if (userVo == null || StringUtils.isBlank(userVo.getUid())) {
                throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR);
            }
            userBOBuilder.uid(userVo.getUid()).mobile(mobile);
        } else {
        	this.mobileRealNameCheck(mobileSta,customerIDnumberInfo);
        	String customerIDnumberUID = Optional.ofNullable(customerIDnumberInfo).map(CustomerInfoDto::getCustomerMainDto)
        			.map(CustomerMainDto::getUid).get();
        	// AC需要查询审核中的记录
        	AuditStatusResp auditSta = null;
        	try {
        		auditSta = applycenterFeignClient.auditStatus(customerIDnumberUID);
			} catch (Exception e) {
				throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode()
						,ChannelBusinessErrorEnum.SERVICE_ERROR.getMsg(),e);
			}
        	if (Optional.ofNullable(auditSta).map(p -> 
        	                UserStatusEnum.AUDITING.name().equals(p.getHeavyStatus()) 
        	                || UserStatusEnum.AUDITING.name().equals(p.getLightStatus())).orElse(false)) {
        		String errStr = "进件身份证号正在审核中";
		    	throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_CREDIT_APPLY_REAL_NAME_OCCUPY.getCode()
						,errStr, new RuntimeException(errStr));
        	}
        	userBOBuilder.uid(customerIDnumberUID).mobile(mobile).realNameMobileChannge(true);
        }
        UserBO userBO = userBOBuilder.build();
        log.info("[用户注册节点] 注册手机号操作 渠道:{} 手机号:{} uid:{} cuid:{} ",channel,mobile,userBO.getUid(),cuid);
        UserInfo userInfo = userInfoWrapMapper.getUserByMobile(channel, cuid, mobile);
                 // 渠道用户换了手机号码进件场景
                 userInfo = (userInfo == null) ? userInfoWrapMapper.getUserByCuid(channel, cuid) : userInfo;
        if (null == userInfo) {
        	UserVo userVo = new UserVo();
        	userVo.setUid(userBO.getUid());
        	userVo.setMobile(userBO.getMobile());
        	try {
        		 userInfo = insertUserInfo(channel, cuid, userVo, md5);
			} catch (Exception e) {
				String errStr = "渠道不能有多个注册手机号";
		    	throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_CREDIT_APPLY_REAL_NAME_OCCUPY.getCode()
						,errStr, new RuntimeException(errStr));
			}
            //插入注册用户，发送注册信息
            trackActionUpload.uploadAction(userInfo.getUid(), mobile, UploadTdActionData.Type.FIRST_LOGIN_COUNTS);
        } else {
        	if (!userBO.getUid().equals(userInfo.getUid())) {
        		log.info("[用户注册节点] 检测到UID不一致!需要修改本地数据。其它信息：是否执行实名修改手机号:{} ",userBO.getRealNameMobileChannge());
        		UserInfo poUserinfp = new UserInfo();
        		         poUserinfp.setId(userInfo.getId());
        		         poUserinfp.setUid(userBO.getUid());
        		         poUserinfp.setMobile(userBO.getMobile());
        		         poUserinfp.setUpdatedAt(new Date());
        		userInfoWrapMapper.updateByPrimaryKeySelective(poUserinfp);
        	}
        }
        return userBO;
    }
    /**
     * <strong>进件手机号实名校验</strong>
     * 
     * @param mobileSta
     * @param customerIDnumber
     */
	private void mobileRealNameCheck(UserRegistryResp mobileSta,CustomerInfoDto customerIDnumber) {
		// 进件手机号被其它身份证实名校验
		if (StrUtil.isNotBlank(Optional.ofNullable(mobileSta).map(UserRegistryResp::getUid).orElse(""))) {
			List<CustomerInfoDto> customerMobileObj = null;
		    try {
		    	ResponseData<List<CustomerInfoDto>> customerMobile = customerFeignClient.queryInfoBatch(CustomerBatchQueryReq.builder()
		        		.uids(Arrays.asList(mobileSta.getUid()))
		        		.build());
		    	Assert.isTrue(customerMobile.isSuccess(),"[用户注册节点]根据进件手机号UID查询实名信息失败");
		    	customerMobileObj = customerMobile.getData().stream().filter(customerInfoDto -> {
		    		if (customerInfoDto.getCustomerMainDto() == null) return false;
		    		return Boolean.TRUE == customerInfoDto.getCustomerMainDto().getRealname();
		    	}).collect(Collectors.toList());
			} catch (Exception e) {
				throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode()
						,ChannelBusinessErrorEnum.SERVICE_ERROR.getMsg(),e);
			}
		    if (customerMobileObj != null && !customerMobileObj.isEmpty() ) {
		    	CustomerMainDto customerMainDto = customerMobileObj.get(0).getCustomerMainDto();
		    	String customerIDnumberUid = Optional.ofNullable(customerIDnumber).map(CustomerInfoDto::getCustomerMainDto).map(CustomerMainDto::getUid).orElse(null);
		    	// 兜底校验，进件手机号实名关联的UID是否等于进件身份证实名关联的UID
		    	if (customerMainDto.getUid().equals(customerIDnumberUid)) {
		    		return ;
		    	}
		    	String errStr = "进件手机号已经被其他身份证实名";
		    	throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_CREDIT_APPLY_REAL_NAME_OCCUPY.getCode()
						,errStr, new RuntimeException(errStr));
		    }
		}
	}
    /**
     * <strong>进件身份证号多条实名校验</strong>
     * @param customerIDnumber 进件身份证实名信息
     * @return
     */
	private List<CustomerInfoDto> idNumberMultipleRealNameCheck(ResponseData<List<CustomerInfoDto>> customerIDnumber) {
		List<String> statucInvalid = Arrays.asList(UserStatusEnum.CLOSED.name(),UserStatusEnum.CHANGE_MOBILE.name(),UserStatusEnum.BLOCKED.name());
        List<CustomerInfoDto> customerInfo = new ArrayList<CustomerInfoDto>();
        // 如果有实名记录，需要过滤掉已注销和JXD数据
        if (!customerIDnumber.getData().isEmpty()) {
        	customerInfo = customerIDnumber.getData().stream().filter(customerInfoDto -> {
        		CustomerMainDto customMain = customerInfoDto.getCustomerMainDto();
        		if (customMain == null) {
        			return false ;
        		}
        		//过滤 已注销和JXD数据
        		if (statucInvalid.contains(customMain.getStatus()) 
        				|| org.apache.commons.lang3.StringUtils.startsWithIgnoreCase(customMain.getUid(), "JXD")) {
        			return false;
        		}
        		return Boolean.TRUE == customMain.getRealname(); // 已实名
        	}).collect(Collectors.toList());
        }
        // 有多条实名数据异常拦截
        if (customerInfo.size() > 1) {
        	String errStr = "身份证有多条实名记录拦截";
        	throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_CREDIT_APPLY_REAL_NAME_OCCUPY.getCode()
					,errStr, new RuntimeException(errStr));
        }
		return customerInfo;
	}
    /**
     * <strong>新户逻辑判断</strong>
     * 方法描述：不满足实名逻辑如下：
     * 1、进件手机号新户、进件身份证号新户 
     * 2、进件手机号新户、进件身份证号已实名但是实名关联的UID已注销 
     * 3、进件手机号新户、进件身份证号已实名但是实名关联的UID是JXD
     * 4、进件手机号老户、进件身份证号已实名但是实名关联的UID等于进件手机号UID
     * @param mobileSta
     * @param customerIDnumber
     * @return
     */
    private boolean isNewUserDissatRealName (UserRegistryResp mobileSta, CustomerInfoDto customerIDnumber) {
    	Boolean customerIDnumberRealname = Optional.ofNullable(customerIDnumber).map(CustomerInfoDto::getCustomerMainDto).map(CustomerMainDto::getRealname)
		    	.orElse(false);
    	String userRegistryUid = Optional.ofNullable(mobileSta).map(UserRegistryResp::getUid).orElse("");
    	// 进件手机号未查询到UID 、进件身份证号未实名
    	if (StringUtils.isBlank(userRegistryUid) && 
    			Boolean.FALSE == customerIDnumberRealname) return true;
    	// 如果进件身份证已实名
    	if (Boolean.TRUE == customerIDnumberRealname) {
    		Optional<String> optional =  Optional.ofNullable(customerIDnumber).map(CustomerInfoDto::getCustomerMainDto).map(CustomerMainDto::getUid);
    		Assert.isTrue(optional.isPresent(),StrUtil.format("实名数据异常,UID不能为空! 客户号:{} ", customerIDnumber.getCustomerNo()));
    		String idNumUID = optional.get();
    		// 已经实名 UID是JXD
    		if (org.apache.commons.lang3.StringUtils.startsWithIgnoreCase(idNumUID, "JXD")) return true;
    		// 已实名 但是关联到的UID等于进件手机号UID
		    return idNumUID.equals(userRegistryUid);
    	} else {
    		return true ;
    	}
    }
    /////////////一个身份证多手机号注册 结束
    
    /**
     * 查询用户是否被注销
     *
     * @param uid 用户id
     * @return 是否注销
     */
    @Override
    public boolean isClosed(String uid) {
        try {
            UserVo userVo = userFeignClient.getUserInfo(uid);
            return userInfoHelper.isUserCancelled(userVo);
        } catch (Exception e) {
            log.error("getUserInfo error", e);
            return false;
        }
    }

    /**
     * 设置默认卡
     * 灰度内绑定paymentengine
     * 灰度外绑定cardengine
     *
     * @param channel
     * @param bindCard
     * @param bindDefaultDebitCardReq
     */
    private void bindDefaultCard(String channel, BindCard bindCard, BindDefaultDebitCardReq bindDefaultDebitCardReq) {
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);
        final boolean inGray = configsUtil.commonInGray(CommonGraySwitch.BIND_DEFAULT_CARD_GRAY, channel, bindCard.getUid());
        if (inGray || SystemChannel.contain(channel)) {
            BindDefaultCardReq bindDefaultCardReq = BindDefaultCardReq.builder()
                    .assetBank(StringUtils.isBlank(bindDefaultDebitCardReq.getAssetBank()) ? null : BankEnum.valueOf(bindDefaultDebitCardReq.getAssetBank()))
                    .assetId(bindDefaultDebitCardReq.getAssetProductId())
                    .busiType(bindDefaultDebitCardReq.getBizType() == null ? null : BusinessTypeEnum.valueOf(bindDefaultDebitCardReq.getBizType().name()))
                    .cardId(bindDefaultDebitCardReq.getCardId())
                    .uid(bindDefaultDebitCardReq.getUid())
                    .requestSource(bindDefaultDebitCardReq.getRequestSource())
                    .transType(TransTypeEnum.DEFAULT_CARD).build();
            String cardFunction = channelConfig.getCardConfig().getCardFunction();
            if (StringUtils.isNotBlank(channelConfig.getCardConfig().getCardSystemCode())) {
                String cardSystemCode = channelConfig.getCardConfig().getCardSystemCode();
                bindDefaultCardReq.setCardChannel(Function.valueOf(cardSystemCode));
            } else if (StringUtils.isNotBlank(cardFunction)) {
                bindDefaultCardReq.setCardChannel(Function.valueOf(cardFunction));
            }else {
                bindDefaultCardReq.setCardChannel(Function.BALANCE_TRANSFER);
            }
            PreconditionUtil.checkArgument(StringUtils.isNotBlank(bindDefaultCardReq.getAssetId()),
                    () -> new ServiceException(ChannelBusinessErrorEnum.SET_DEFAULT_CARD_ERROR.getCode(), "assetId 为空"));
            paymentDelegator.bindDefaultCard(bindDefaultCardReq);
        } else {
            //2020-5-14 默认卡隔离新增systemNocode参数
            if (StringUtils.isNotBlank(channelConfig.getCardConfig().getCardSystemCode())) {
                String cardSystemCode = channelConfig.getCardConfig().getCardSystemCode();
                bindDefaultDebitCardReq.setSystemNo(SystemNoCode.valueOf(cardSystemCode));
            }
            signDebitCardFeignClient.bindDefaultDebitCard(bindDefaultDebitCardReq);
        }
    }

    private UserInfo insertUserInfo(String channel, String cuid, UserVo userVo, String md5) {
        UserInfo user = new UserInfo();
        user.setCuid(StringUtils.isNotBlank(cuid) ? cuid : UUID.randomUUID().toString());
        user.setUid(userVo.getUid());
        user.setChannel(channel);
        user.setName((String) HttpReqContextLocal.getArgs().get("userName"));
        String mobile = userVo.getMobile();
        user.setMobile(mobile);
        user.setMd5(md5);
        Date cur = new Date();
        user.setCreatedAt(cur);
        user.setUpdatedAt(cur);
        userInfoMapper.insert(user);
        return user;
    }

    /**
     * 更新 用户姓名
     * @param id 主键id
     * @param name 姓名
     */
    @Override
    public void upateNameById(Long id, String name) {
        userInfoWrapMapper.upateNameById(id,name);
    }
}
