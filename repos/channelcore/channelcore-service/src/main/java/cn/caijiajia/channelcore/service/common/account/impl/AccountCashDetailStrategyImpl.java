package cn.caijiajia.channelcore.service.common.account.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.Resource;

import org.apache.commons.lang3.time.DateUtils;
import org.assertj.core.util.Lists;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.caijiajia.channelcore.enums.ApiBusinessTypeEnum;
import cn.caijiajia.channelcore.service.bo.account.AccountDetailOutBo;
import cn.caijiajia.channelcore.service.bo.account.AccountsResp;
import cn.caijiajia.channelcore.service.bo.account.FeeRateOutBo;
import cn.caijiajia.channelcore.service.bo.account.FeeRateResp;
import cn.caijiajia.channelcore.service.common.account.IAccountDetailStrategy;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.hutool.core.util.NumberUtil;

@Service
public class AccountCashDetailStrategyImpl implements IAccountDetailStrategy{
	protected final Logger logger = LoggerFactory.getLogger(getClass());
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private AccountServiceImpl accountServiceImpl;
    
	@Override
	public String getStrategyKey() {
		return ApiBusinessTypeEnum.CASH.name();
	}

	@Override
	public List<AccountDetailOutBo> strategyExe(String uid, String channel, List<String> leafNodeChannel) {
		List<AccountDetailOutBo> accountDetails = new ArrayList<>();
		List<AccountsResp> accounts = accountServiceImpl
				.getAccounts(uid,  Lists.newArrayList(ApiBusinessTypeEnum.CASH.name()));
		if (accounts.isEmpty()) return  accountDetails;
		AccountsResp accountResp = accounts.get(0);
		setAccountDetail(accountDetails, accountResp);
		return accountDetails;
	}

	private void setAccountDetail(List<AccountDetailOutBo> accountDetails, AccountsResp accountResp) {
		AccountDetailOutBo detailAccount = new AccountDetailOutBo();
		detailAccount.setAccountNo(accountResp.getAccountNo());
		detailAccount.setAccountStatus(accountResp.getAccountStatus());
		detailAccount.setAvailableLimit(accountResp.getAvailableLimit());
		detailAccount.setBusinessType(ApiBusinessTypeEnum.CASH.name());
		detailAccount.setParentBusinessType(accountResp.getParentBusinessType());
		detailAccount.setChannel(accountResp.getChannel());
		detailAccount.setLastNodeChannel(accountResp.getChannel());
		detailAccount.setAccoCreatedDate(accountResp.getCreatedAt());
		detailAccount.setCustomerNo(accountResp.getCustomerNo());
		detailAccount.setLimit(accountResp.getLimit());
		detailAccount.setUserLevel(accountResp.getUserLevel());
		detailAccount.setAccountExceedStatus(accountResp.getCurrentStatus());
		/// 账户过期时间 默认为 创建时间+100年
		detailAccount.setAccoExpireDate(DateUtils.addYears(accountResp.getCreatedAt(), 100));
		List<FeeRateResp> feerates = accountResp.getFeeRateInfoList() ;
		for (int i = 0 ; (feerates != null && i < feerates.size()); i++) {
			FeeRateResp feerate = feerates.get(i);
			double feeRateV = NumberUtil.mul(feerate.getFeeRate() , 100);
			BigDecimal feeRate = BigDecimal.valueOf(feeRateV)
					.setScale(4,BigDecimal.ROUND_DOWN);///pricing 系统返回的月费率值多除了100
			double dayFeeRateV = NumberUtil.div(feeRateV, 30);// 实际日费率
			BigDecimal dayFeeRate = BigDecimal.valueOf(dayFeeRateV)
					.setScale(4,BigDecimal.ROUND_DOWN);
			detailAccount.getFeeRates().add(new FeeRateOutBo(feerate.getStage(),feerate.getAnnualFeeRate()
					,feeRate.floatValue(),dayFeeRate.floatValue()));
		}
		accountDetails.add(detailAccount);
	}
}
