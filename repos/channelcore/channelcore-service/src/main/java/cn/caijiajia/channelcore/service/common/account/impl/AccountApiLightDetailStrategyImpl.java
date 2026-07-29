package cn.caijiajia.channelcore.service.common.account.impl;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import javax.annotation.Resource;

import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;

import cn.caijiajia.accountbalance.common.util.BusinessTypeBindUtil;
import cn.caijiajia.bankgateway.common.dto.CreditInfoDto;
import cn.caijiajia.bankgateway.common.dto.CreditInfoMsg;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLightWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLight;
import cn.caijiajia.channelcore.enums.ApiBusinessTypeEnum;
import cn.caijiajia.channelcore.integration.http.feign.loan.LoanDelegator;
import cn.caijiajia.channelcore.service.bo.account.AccountDetailOutBo;
import cn.caijiajia.channelcore.service.bo.account.FeeRateOutBo;
import cn.caijiajia.channelcore.service.common.account.IAccountDetailStrategy;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.loan.common.req.account.AccountQueryReq;
import cn.caijiajia.loan.common.resp.account.AccountQueryResp;
import cn.caijiajia.riskaccountengine.common.req.GetLimitReq;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.NumberUtil;

@Service
public class AccountApiLightDetailStrategyImpl implements IAccountDetailStrategy{
	protected final Logger logger = LoggerFactory.getLogger(getClass());
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private UserApplyLightWrapMapper userApplyLightWrapMapper;
    @Autowired
    private BusinessTypeBindUtil businessTypeBindUtil;
    @Resource
    private CreditAccountFeignClient creditAccountFeignClient;
    @Resource
    private LoanDelegator loanDelegator;
    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;
    
    
	@Override
	public String getStrategyKey() {
		return ApiBusinessTypeEnum.API_LIGHT.name();
	}

	@Override
	public List<AccountDetailOutBo> strategyExe(String uid, String channel,
			List<String> leafNodeChannel) {
		List<AccountDetailOutBo> accountDetails = new ArrayList<>();
		if (leafNodeChannel == null || leafNodeChannel.isEmpty()) {
			List<UserApplyLight> light = userApplyLightWrapMapper
					.findAllByChannelAndUidOrderBylimitDesc(channel, uid);
			List<String> uaLightList = new ArrayList<>();
			do {
				if (light.isEmpty()) break ;
				for (UserApplyLight uaLight : light) {
					uaLightList.add(uaLight.getAccountChannel());
				}
			} while (false);
			leafNodeChannel = uaLightList ;
		}
		if (leafNodeChannel.isEmpty()) {
			String str = String.format(" uid:%s,channel:%s 未关联对应轻资产账户", uid,channel);
			logger.warn(str);
			return accountDetails ;
		}
		List<String> lastNodeBusType = new ArrayList<>();
		///{"API_LIGHT_WD":"WD"}
		Map<String,String> assetNodeBusType = new HashMap<>();
		for (String assetnode : leafNodeChannel) {
			String assetNodeBusTypeVal = businessTypeBindUtil.bindLightBusinessType(
					ApiBusinessTypeEnum.API_LIGHT.name(),assetnode);
			lastNodeBusType.add(assetNodeBusTypeVal);
			assetNodeBusType.put(assetNodeBusTypeVal, assetnode);
		}
		//查询额度
        GetLimitReq getLimitReq = GetLimitReq.builder()
                .uid(uid)
                .businessTypes(lastNodeBusType)
                .build();
        List<GetLimitResp> getLimitRespList = creditAccountFeignClient.listLimitsV1(getLimitReq);
        AccountQueryReq accountQueryReq = AccountQueryReq.builder().
        		                        uid(uid).businessTypes(lastNodeBusType).build();
        List<AccountQueryResp> accountQueryRespList = loanDelegator.queryAccounts(accountQueryReq);
        //额度和账户任意为空则返回
        if(CollectionUtils.isEmpty(getLimitRespList) || CollectionUtils.isEmpty(accountQueryRespList)){
        	String str = String.format("警告,uid:%s API_LIGHT账户为空", uid);
        	logger.warn(str);
            return accountDetails;
        }
		accountDetails = evaluation(uid, channel, lastNodeBusType, assetNodeBusType, getLimitRespList, accountQueryRespList);
		String logStr = CharSequenceUtil.format("轻资产账户信息查询uid:{} 查询账户额度:{} 查询账户:{} 账户明细返回:{}", uid,JSON.toJSONString(getLimitRespList),
        		JSON.toJSONString(accountQueryRespList),JSON.toJSONString(accountDetails));
		logger.info(logStr);
		return accountDetails;
	}

	private List<AccountDetailOutBo> evaluation(String uid, String channel, List<String> lastNodeBusType,
			Map<String, String> assetNodeBusType, List<GetLimitResp> getLimitRespList,
			List<AccountQueryResp> accountQueryRespList) {
		List<AccountDetailOutBo> accountDetails=new ArrayList<>();
		getLimitRespList = getLimitRespList.stream().filter(creditLimit -> lastNodeBusType.contains(creditLimit.getBusinessType()))
        		.sorted(Comparator.comparing(GetLimitResp::getRiskCreditAcl).reversed()).collect(Collectors.toList());
        Map<String,AccountQueryResp> mapAccount = accountQueryRespList.stream()
        		                  .collect(Collectors.toMap(AccountQueryResp::getBusinessType, AccountQueryResp -> AccountQueryResp));
		for (GetLimitResp getLimitResp : getLimitRespList) {
			String assetChannel = assetNodeBusType.get(getLimitResp.getBusinessType());
			AccountQueryResp accountQuery = mapAccount.get(getLimitResp.getBusinessType());
			AccountDetailOutBo detailAccount = new AccountDetailOutBo();
			detailAccount.setAccountNo(accountQuery.getAccountNo());
			detailAccount.setAccountStatus(getLimitResp.getAccountStatus());
			detailAccount.setAvailableLimit(getLimitResp.getAvailableLimit());
			detailAccount.setUsedLimit(getLimitResp.getUsedLimit());
			detailAccount.setBusinessType(ApiBusinessTypeEnum.API_LIGHT.name());
			detailAccount.setParentBusinessType(getLimitResp.getParentBusinessType());
			detailAccount.setLastNodeBusinessType(getLimitResp.getBusinessType());
			detailAccount.setChannel(getLimitResp.getChannel());
			detailAccount.setLastNodeChannel(assetChannel);
			detailAccount.setAccoCreatedDate(getLimitResp.getCreatedDate());
			detailAccount.setCustomerNo(accountQuery.getCustomerNo());
			detailAccount.setLimit(getLimitResp.getLimit());
			detailAccount.setUserLevel(null);
			detailAccount.setAccountExceedStatus(accountQuery.getCurrentStatus());
			/// 账户过期时间 默认为 创建时间+100年
			detailAccount.setAccoExpireDate(DateUtils.addYears(getLimitResp.getCreatedDate(), 100));
			detailAccount.setMobile(accountQuery.getMobile());
			detailAccount.setIdentificationNo(accountQuery.getIdentificationNo());
			detailAccount.setName(accountQuery.getName());
			CreditInfoMsg lightPricing = bankGatewayProxyService.queryCreditInfo(CreditInfoDto.builder()
					                             .uid(uid).channel(assetChannel)
					                             .assetId(assetChannel).build());
			BigDecimal fundInterestRate=BigDecimal.ZERO;
			if(lightPricing!=null && lightPricing.getFundInterestRate()!=null){
				fundInterestRate=lightPricing.getFundInterestRate();
			}else {
				logger.warn("轻资产账户 bankGatewayProxyService.queryCreditInfo 未获取到定价内容");
			}
			final ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);
			List<Integer> stages = channelConfig.getLendConfig().getStageList();
			for (Integer stage : stages) {
				FeeRateOutBo feeRate = new FeeRateOutBo();
				feeRate.setAnnualFeeRate(fundInterestRate.floatValue());
				feeRate.setFeeRate(NumberUtil.div(fundInterestRate, 12)
						.setScale(4,BigDecimal.ROUND_DOWN).floatValue());//20220616产品未提供公式,默认 除以12
				feeRate.setDayFeeRate(BigDecimal.valueOf(NumberUtil.div(feeRate.getFeeRate(), 30))
						.setScale(4,BigDecimal.ROUND_DOWN).floatValue());//20220616产品未提供公式,默认 实际月利率除以30
				feeRate.setStage(stage);
				detailAccount.getFeeRates().add(feeRate);
			}
			accountDetails.add(detailAccount);
		}
		return accountDetails;
	}

}
