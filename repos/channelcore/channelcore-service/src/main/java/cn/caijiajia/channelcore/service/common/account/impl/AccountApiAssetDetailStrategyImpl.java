package cn.caijiajia.channelcore.service.common.account.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.annotation.Resource;

import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSON;

import cn.caijiajia.channelcore.enums.ApiBusinessTypeEnum;
import cn.caijiajia.channelcore.service.bo.account.AccountDetailOutBo;
import cn.caijiajia.channelcore.service.bo.account.AccountsResp;
import cn.caijiajia.channelcore.service.bo.account.FeeRateOutBo;
import cn.caijiajia.channelcore.service.bo.account.FeeRateResp;
import cn.caijiajia.channelcore.service.common.account.IAccountDetailStrategy;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;

@Service
public class AccountApiAssetDetailStrategyImpl implements IAccountDetailStrategy {
	protected final Logger logger = LoggerFactory.getLogger(getClass());
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private AccountServiceImpl accountServiceImpl;
    
	@Override
	public String getStrategyKey() {
		return ApiBusinessTypeEnum.API_ASSET.name();
	}

	@Override
	public List<AccountDetailOutBo> strategyExe(String uid, String channel, List<String> leafNodeChannel) {
		List<AccountDetailOutBo> accountDetails = new ArrayList<>();
		final ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);
		final String productCd = channelConfig.getLendConfig().getLendProduct();
		AccountsResp accountResp = accountServiceImpl
				        .findAccountByProductCdAndChannel(uid, channel, productCd, 
				        		ApiBusinessTypeEnum.API_ASSET.name());
		if(accountResp!=null){
			setAccountDetail(accountDetails, accountResp);
			String infoStr = StrUtil.format("重资产账户信息查询.uid={},channel={},leafNodeChannel={},accountDetails={},accountResp={}",
					uid, channel,leafNodeChannel,JSON.toJSONString(accountDetails),JSON.toJSONString(accountResp));
			logger.info(infoStr);
		}
		return accountDetails;
	}

	private void setAccountDetail(List<AccountDetailOutBo> accountDetails, AccountsResp accountResp) {
		AccountDetailOutBo detailAccount = new AccountDetailOutBo();
		detailAccount.setAccountNo(accountResp.getAccountNo());
		detailAccount.setAccountStatus(accountResp.getAccountStatus());
		detailAccount.setAvailableLimit(accountResp.getAvailableLimit());
		detailAccount.setUsedLimit(accountResp.getUsedLimit());
		detailAccount.setBusinessType(ApiBusinessTypeEnum.API_ASSET.name());
		detailAccount.setParentBusinessType(accountResp.getParentBusinessType());
		detailAccount.setLastNodeBusinessType(accountResp.getLastNodeBusinessType());
		detailAccount.setChannel(accountResp.getChannel());
		detailAccount.setLastNodeChannel(accountResp.getChannel());
		detailAccount.setAccoCreatedDate(accountResp.getCreatedAt());
		detailAccount.setCustomerNo(accountResp.getCustomerNo());
		detailAccount.setLimit(accountResp.getLimit());
		detailAccount.setUserLevel(accountResp.getUserLevel());
		detailAccount.setAccountExceedStatus(accountResp.getCurrentStatus());
		/// 账户过期时间 默认为 创建时间+100年
		detailAccount.setAccoExpireDate(Optional.ofNullable(accountResp.getExpiredAt()).orElse(DateUtils.addYears(accountResp.getCreatedAt(), 100)));
		detailAccount.setMobile(accountResp.getMobile());
		detailAccount.setIdentificationNo(accountResp.getIdentificationNo());
		detailAccount.setName(accountResp.getName());
		List<FeeRateResp> feerates = accountResp.getFeeRateInfoList() ;
		for (int i = 0 ; (feerates != null && i < feerates.size()); i++) {
			FeeRateResp feerate = feerates.get(i);
			double feeRateV = NumberUtil.mul(feerate.getFeeRate() , 100);
			BigDecimal feeRate = BigDecimal.valueOf(feeRateV)
					.setScale(4,BigDecimal.ROUND_DOWN);///pricing 系统返回的月费率值多除了100
			double dayFeeRateV = NumberUtil.div(feeRateV, 30);// 实际日费率
			BigDecimal dayFeeRate = BigDecimal.valueOf(dayFeeRateV)
					.setScale(4,BigDecimal.ROUND_DOWN);
			detailAccount.getFeeRates().add(new FeeRateOutBo(feerate.getStage(),feeRate.floatValue()
					,dayFeeRate.floatValue(),feerate.getAnnualFeeRate()));
		}
		accountDetails.add(detailAccount);
	}

}
