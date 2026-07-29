package cn.caijiajia.channelcore.service.common.account.impl;

import cn.caijiajia.assemblingengine.configclient.client.AssetAccountClient;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLightWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLight;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.enums.ApiBusinessTypeEnum;
import cn.caijiajia.channelcore.integration.http.feign.loan.LoanDelegator;
import cn.caijiajia.channelcore.service.bo.account.*;
import cn.caijiajia.channelcore.service.common.account.IAccountDetailStrategy;
import cn.caijiajia.channelcore.service.common.account.IAccountService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.loan.common.req.account.AccountQueryReq;
import cn.caijiajia.loan.common.resp.account.AccountQueryResp;
import cn.caijiajia.pricing.common.req.UserPricingGetReq;
import cn.caijiajia.pricing.common.vo.StagePricingBo;
import cn.caijiajia.pricing.common.vo.UserLevelPricingBo;
import cn.caijiajia.pricing.feignclient.PricingFeignClient;
import cn.caijiajia.riskaccountengine.common.req.GetLimitReq;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AccountServiceImpl implements IAccountService {
    protected final Logger logger = LoggerFactory.getLogger(getClass());
    @Resource
    private CreditAccountFeignClient creditAccountFeignClient;
    @Resource
    private LoanDelegator loanDelegator;
    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private AssetAccountClient assetAccountClient;
    @Autowired
    private PricingFeignClient pricingFeignClient;
    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private UserApplyLightWrapMapper userApplyLightWrapMapper;
    @Autowired
    private List<IAccountDetailStrategy> iAccountDetailStrategys;

    @Override
    public List<AccountsResp> getAccounts(String uid, List<String> businessTypes) {
        try {
            List<AccountsResp> accountsRespList = new ArrayList<>();
            //先调用riskaccountengine查询额度
            List<GetLimitResp> getLimitRespList = creditAccountFeignClient.listLimits(uid, businessTypes, false);
            //调用loan查询费率
            List<AccountQueryResp> accountQueryRespList = loanDelegator.queryAccounts(AccountQueryReq.builder().uid(uid).businessTypes(businessTypes).build());
            if (CollectionUtils.isNotEmpty(getLimitRespList)) {
                getLimitRespList.forEach(getLimitResp -> {
                    AccountsResp accountsResp = new AccountsResp();
                    accountsResp.setBusinessType(getLimitResp.getBusinessType());
                    accountsResp.setChannel(getLimitResp.getChannel());
                    accountsResp.setAvailableLimit(getLimitResp.getRiskAvailableAcl());
                    accountsResp.setLimit(getLimitResp.getRiskCreditAcl());
                    accountsResp.setUsedLimit(getLimitResp.getUsedLimit());
                    accountsResp.setLimitType(getLimitResp.getLimitType());
                    accountsResp.setAccountStatus(getLimitResp.getAccountStatus());
                    accountsResp.setCreatedAt(getLimitResp.getCreatedDate());
                    accountsResp.setParentBusinessType(getLimitResp.getParentBusinessType());
                    accountsRespList.add(accountsResp);
                    if (CollectionUtils.isNotEmpty(accountQueryRespList)) {
                        accountQueryRespList.forEach(accountQueryResp -> {
                            //由于一个businessType只可能有一个账户，所以只要比较类型就行了
                            if (getLimitResp.getBusinessType().equals(accountQueryResp.getBusinessType())) {
                                BeanUtils.copyProperties(accountQueryResp, accountsResp);
                                List<FeeRateResp> feeRateInfoList = JSON.parseArray(JSON.toJSONString(accountQueryResp.getFeeRateInfoList()), FeeRateResp.class);
                                feeRateInfoList =feeRateInfoList.stream().sorted((a,b)->{
                                    if(a.getStage()>b.getStage()){
                                        return 1;
                                    }else{
                                        return -1;
                                    }
                                }).collect(Collectors.toList());
                                accountsResp.setFeeRateInfoList(feeRateInfoList);
                            }
                        });
                    }

                });
            }
            return accountsRespList;
        } catch (Exception e) {
            logger.warn("获取账户信息错误：", e);
            return null;
        }
    } ;

    @Override
    public AccountsResp findAccountByProductCdAndChannel(String uid, String channel, String productCd , String businessType)
    {
    	//查询渠道业务类型
    	String channelBusinessType =  assetAccountClient.queryAssetAccount(productCd, channel);
        //查询额度
        GetLimitReq getLimitReq =GetLimitReq.builder()
                .uid(uid)
                .businessTypes(Lists.newArrayList(channelBusinessType))
                .build();
        List<GetLimitResp> getLimitRespList = creditAccountFeignClient.listLimitsV1(getLimitReq);
        //额度和账户任意为空则返回
        if( CollectionUtils.isEmpty(getLimitRespList)){
            return null;
        }
		//查询用户定价
		List<UserLevelPricingBo> pricing = pricingFeignClient.queryUserLevelPricing(UserPricingGetReq.builder()
				.uid(uid).channel(channel).productCd(productCd).build());

        AccountsResp account=getLimitRespList.stream()
                .filter(getLimmitResp -> StringUtils.equals(getLimmitResp.getBusinessType(),channelBusinessType))
		    .map(limitObject -> {
            AccountsResp accountsResp = new AccountsResp();
            accountsResp.setBusinessType(businessType);
            accountsResp.setChannel(limitObject.getChannel());
            accountsResp.setAvailableLimit(limitObject.getRiskAvailableAcl());
            accountsResp.setLimit(limitObject.getRiskCreditAcl());
            accountsResp.setUsedLimit(limitObject.getUsedLimit());
            accountsResp.setLimitType(limitObject.getLimitType());
            accountsResp.setAccountStatus(limitObject.getAccountStatus());
            accountsResp.setAccountNo(limitObject.getAccountNo());
            accountsResp.setCreatedAt(limitObject.getCreatedDate());
            accountsResp.setParentBusinessType(limitObject.getParentBusinessType());
            accountsResp.setLastNodeBusinessType(limitObject.getBusinessType());
            accountsResp.setExpiredAt(limitObject.getExpireDate());
            if(CollectionUtils.isNotEmpty(pricing)){
                pricing.stream().filter(pricings -> productCd.equals(pricings.getProductCd()))
                        .forEach(pricingObj -> {
                    List<StagePricingBo> stagePricingList = pricingObj.getStagePricingBoList() ;
                    //年费率
                    List<StagePricingBo> annualFeeRateList = stagePricingList.stream()
                            .filter(annualFeeRateLists -> "annualFeeRate".equals(annualFeeRateLists.getFeeType()))
                            .sorted(Comparator.comparing(StagePricingBo::getStageNo))
                            .collect(Collectors.toList());
                    //月费率
                    List<StagePricingBo> feeRateList = stagePricingList.stream()
                            .filter(feeRateLists -> "feeRate".equals(feeRateLists.getFeeType()))
                            .sorted(Comparator.comparing(StagePricingBo::getStageNo)).collect(Collectors.toList());
                    //所有期数
                    List<String> stageNoList = stagePricingList.stream()
                            .map(StagePricingBo::getStageNo)
                            .distinct()
                            .collect(Collectors.toList());

                    List<FeeRateResp> feeRateInfoList =Lists.newArrayList();
                    stageNoList.forEach(stageNo -> {
                        FeeRateResp resp = new FeeRateResp();
                        StagePricingBo annualFeeRateObj = annualFeeRateList.stream()
                                .filter(annualFeeObj -> stageNo.equals(annualFeeObj.getStageNo()))
                                .findFirst()
                                .orElse(null);
                        StagePricingBo feeRatevObj = feeRateList.stream()
                                .filter(feeRateObj -> stageNo.equals(feeRateObj.getStageNo()))
                                .findFirst()
                                .orElse(null);
                        if (null != annualFeeRateObj) {
                            Double feeVal = annualFeeRateObj.getFeeValue() ;
                            resp.setAnnualFeeRate(feeVal.floatValue());
                        }
                        if (null != feeRatevObj) {
                            Double feeRateVal = feeRatevObj.getFeeValue() ;
                            resp.setFeeRate(feeRateVal.floatValue());
                        }
                        resp.setStage(Integer.valueOf(stageNo));
                        feeRateInfoList.add(resp);
                    });
                    List<FeeRateResp> sortFeeRate =feeRateInfoList.stream().sorted((a,b)->{
                                if(a.getStage()>b.getStage()){
                                    return 1;
                                }else{
                                    return -1;
                                }
                            }).collect(Collectors.toList());
                    accountsResp.setFeeRateInfoList(sortFeeRate);
                });
            }
            return accountsResp;
		}).findFirst().orElse(null);

        // 重资产额度账户查询还会再查一次loan防腐层,部分渠道对响应时间敏感,不再调用
        final boolean queryRiskAccountSkipLoan = configsUtil.commonInGray(CommonGraySwitch.QUERY_RISK_ACCOUNT_SKIP_LOAN, channel, uid);
        if (account == null || !queryRiskAccountSkipLoan) {
            //查找账户信息
            AccountQueryReq accountQueryReq=AccountQueryReq.builder().uid(uid).businessTypes(Lists.newArrayList(businessType)).build();
            List<AccountQueryResp> accountQueryRespList = loanDelegator.queryAccounts(accountQueryReq);
            if(CollectionUtils.isNotEmpty(accountQueryRespList)){
                //查找账户中业务类型为businessType的
                Optional<AccountQueryResp> accountOptional= accountQueryRespList.stream()
                        .filter(loanAccount -> StringUtils.equals(businessType,loanAccount.getBusinessType()))
                        .findFirst();
                if(accountOptional.isPresent()){
                    AccountQueryResp accountQueryResp=accountOptional.get();
                    final String accountQueryRespJson = JSON.toJSONString(accountQueryResp);
                    logger.info("loanDelegator#queryAccounts返回结果:{}",accountQueryRespJson);
                    account=account==null?new AccountsResp():account;
                    BeanUtils.copyProperties(accountQueryResp, account,"accountNo","feeRateInfoList","businessType","expiredAt");
                }
            }
        }
        final String accountJson = JSON.toJSONString(account);
        logger.info("用户id:{}查询账户:{}",uid,accountJson);
    	return account;
    }

    @Override
    public AccountsResp getAccount(String uid, String channel) {
        String businessType = configsUtil.getChannelBusinessType(channel);
        String lendProduct = configsUtil.getChannelParam(channel).getString("lendProduct");// 借款产品
        AccountsResp accountsResp = null;
        ///// 20210526 新增加节点  产品+渠道获取账户信息
        if (StringUtils.isNotBlank(lendProduct)) {
        	accountsResp = findAccountByProductCdAndChannel (uid,channel,lendProduct,businessType);
        	return accountsResp;
        }
        List<AccountsResp> list = getAccounts(uid, Lists.newArrayList(businessType));
        if (CollectionUtils.isNotEmpty(list)) {
            accountsResp = list.get(0);
        }
        return accountsResp;
    }

    @Override
    public UserTradBusineTypeOutBo routeTradBusType(UserTradBusineTypeInBo routeUser) {
    	if (StringUtils.isBlank(routeUser.getUid()) || StringUtils.isBlank(routeUser.getChannel())) {
    		logger.error("参数不合法,uid 和  channel 必填");
    		return null ;
    	}

        UserApply ua;
        if(StringUtils.isNotBlank(routeUser.getSerial())){
            ua = userApplyWrapMapper.getUserApplyBySerial(routeUser.getSerial(), routeUser.getChannel());
        }else{
            ua = userApplyWrapMapper.getUserApply(routeUser.getUid(), routeUser.getChannel());
        }

    	if (ua == null || !(CreditStatusEnum.ACCEPTED.name().equals(ua.getStatus()))) {
    		String info = String.format("当前 uid:%s 不是审核通过的订单", routeUser.getUid());
    		logger.info(info);
    		return null ;
    	}
    	if (ua.getFirstBusType().equals(ApiBusinessTypeEnum.CASH.name())) {
    		String info = String.format("当前 uid:%s 业务类型是CASH 不支持", routeUser.getUid());
    		logger.error(info);
    		return null;
    	}
    	//////
    	Integer assetLi = ua.getAssetLimit(); // 重资产授信额度
    	Integer lightLi = ua.getLightLimit(); // 轻资产授信额度
    	ApiBusinessTypeEnum apiBusType = ApiBusinessTypeEnum.API_ASSET ;
    	if(lightLi > assetLi) apiBusType = ApiBusinessTypeEnum.API_LIGHT ;
    	UserTradBusineTypeOutBo busType = new UserTradBusineTypeOutBo();
    	if (apiBusType == ApiBusinessTypeEnum.API_LIGHT) {
    		List<UserApplyLight> lightList = userApplyLightWrapMapper.
    				findAllByChannelAndUidOrderBylimitDesc(routeUser.getChannel(), routeUser.getUid());
    		UserApplyLight light = lightList.get(0);
    		busType.setLightAssetChannel(light.getAccountChannel());
            busType.setAssetId(light.getAssetId());
    		busType.setCreditLimit(light.getAccountLimit());
    	} else {
            ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(routeUser.getChannel());
            String productCd = channelConfig.getLendConfig().getLendProduct();
    		busType.setProductCd(productCd);
    		String leafNodebusType =  assetAccountClient.queryAssetAccount(productCd, routeUser.getChannel());
    		busType.setLeafNodebusType(leafNodebusType);
    		busType.setCreditLimit(ua.getAssetLimit());
    	}
    	busType.setBusineType(apiBusType.name());
    	logger.info("用户交易业务类型路由结果:{}",JSON.toJSON(busType));
    	return busType;
    }

    @Override
    public UserApiAccountOutBo getAccount(String uid, String channel, String businessType, List<String> lightAssetChannel) {
        logger.info("导流 AccountServiceImpl getAccount uid={},channel={},businessType={},lightAssetChannel={}",uid,channel,businessType,lightAssetChannel);
    	UserApply ua = userApplyWrapMapper.getUserApply(uid, channel);
    	if (ua == null) {
    		String info = String.format("当前 uid:%s channel:%s 未获取到ua表记录", uid,channel);
    		logger.error(info);
    		return null ;
    	}
    	////// 默认 API_ASSET\API_LIGHT
        List<String> apiBusType = new ArrayList<>(Arrays.asList(ApiBusinessTypeEnum.API_ASSET.name()
        		,ApiBusinessTypeEnum.API_LIGHT.name())); // 资产对接所支持的账户交易类型
        //历史原因兼容哈啰出行CASH账户
        if (StringUtils.isNotBlank(ua.getFirstBusType())
        		&& ApiBusinessTypeEnum.CASH.name().equals(ua.getFirstBusType())) {
        	apiBusType.clear();
        	apiBusType.add(ApiBusinessTypeEnum.CASH.name());
        }
        ///// busType 不为空 ，获取入参的业务类型
        if (StringUtils.isNotBlank(businessType)) {
        	do {
        		ApiBusinessTypeEnum busTypeEnum = ApiBusinessTypeEnum.valueOf(businessType);
        		if (busTypeEnum == null) break ;
        		apiBusType.clear();
            	apiBusType.add(busTypeEnum.name());
			} while (false);
        }
        List<IAccountDetailStrategy> strategyList = iAccountDetailStrategys.stream()
        		.filter(strategys -> apiBusType.contains(strategys.getStrategyKey())).collect(Collectors.toList());
        List<AccountDetailOutBo> accountDetails = new ArrayList<>();
        for (IAccountDetailStrategy iAccountDetailStrategy : strategyList) {
        	if (ApiBusinessTypeEnum.API_LIGHT.name()
        			.equals(iAccountDetailStrategy.getStrategyKey())) {
        		List<?> strategyExeResut = iAccountDetailStrategy.strategyExe(uid, channel, lightAssetChannel);
        		for(int i = 0 ; i<strategyExeResut.size();accountDetails.add((AccountDetailOutBo)strategyExeResut.get(i)),i++);
        	} else {
        		List<?> strategyExeResut = iAccountDetailStrategy.strategyExe(uid, channel, Lists.newArrayList(channel));
        		for(int i = 0 ; i<strategyExeResut.size();accountDetails.add((AccountDetailOutBo)strategyExeResut.get(i)),i++);
        	}
		}
        if(CollectionUtils.isEmpty(accountDetails)){
            return null;
        }
    	return calculateAssig(uid, accountDetails);
    }

	private UserApiAccountOutBo calculateAssig(String uid, List<AccountDetailOutBo> accountDetails) {
		//// 倒序排序
        accountDetails = accountDetails.stream().sorted(Comparator.comparing(AccountDetailOutBo::getLimit)
        		.reversed()).collect(Collectors.toList());
        //// 轻资产倒排序
        List<AccountDetailOutBo> lightAccountList = accountDetails.stream().filter(apiLight -> ApiBusinessTypeEnum.API_LIGHT.name().equals(apiLight.getParentBusinessType()))
                                                      .sorted(Comparator.comparing(AccountDetailOutBo::getLimit).reversed()).collect(Collectors.toList());
        //// 重资产倒排序
        List<AccountDetailOutBo> assetAccountList = accountDetails.stream().filter(apiLight -> ApiBusinessTypeEnum.API_ASSET.name().equals(apiLight.getParentBusinessType()))
                                                      .collect(Collectors.toList());
        AccountDetailOutBo maxAccountLimit = accountDetails.get(0);
        UserApiAccountOutBo apiAccount = new UserApiAccountOutBo();
        apiAccount.setAccoCreatedDate(maxAccountLimit.getAccoCreatedDate());
        apiAccount.setAccoExpireDate(maxAccountLimit.getAccoExpireDate());
        apiAccount.setAclAvailableLimit(maxAccountLimit.getAvailableLimit());
        apiAccount.setAclLimit(maxAccountLimit.getLimit());
        apiAccount.setUsedLimit(maxAccountLimit.getUsedLimit());
        apiAccount.setBusinessType(maxAccountLimit.getBusinessType());
        apiAccount.setLastNodeBusinessType(maxAccountLimit.getLastNodeBusinessType());
        apiAccount.setCustomerNo(maxAccountLimit.getCustomerNo());
        apiAccount.setMobile(maxAccountLimit.getMobile());
        apiAccount.setIdentificationNo(maxAccountLimit.getIdentificationNo());
        apiAccount.setName(maxAccountLimit.getName());
        apiAccount.setUid(uid);
        apiAccount.setAccounts(accountDetails);
        apiAccount.setAclFeeRates(maxAccountLimit.getFeeRates());
        apiAccount.setAccountStatus(maxAccountLimit.getAccountStatus());
        if(!lightAccountList.isEmpty()) {
        	AccountDetailOutBo maxLihtAccount = lightAccountList.get(0);
        	apiAccount.setLightLimit(maxLihtAccount.getLimit());
        }
        if(!assetAccountList.isEmpty()) {
        	AccountDetailOutBo maxAssetAccount = assetAccountList.get(0);
        	apiAccount.setAssetLimit(maxAssetAccount.getLimit());
        }
        logger.info("AccountServiceImpl calculateAssig apiAccount ={}",JSON.toJSON(apiAccount));
		return apiAccount;
	}
}
