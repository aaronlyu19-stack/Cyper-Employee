package cn.caijiajia.lendengine.lendfront.service.bizflow;

import cn.caijiajia.cardengine.common.constant.BizTypeCode;
import cn.caijiajia.lendengine.common.constant.BizTypeEnum;
import cn.caijiajia.lendengine.lendcommonservice.service.common.FundConfigUtilService;
import cn.caijiajia.lendengine.lendfront.configuration.LFConfigs;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.loanutil.enums.PayBusinessTypeEnum;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service("lfFunctionService")
@Slf4j
public class LFunctionService {

	@Autowired
	LFConfigs configs;

	@Autowired
	private CreditAccountFeignClient creditAccountFeignClient;

	@Autowired
	private FundConfigUtilService fundConfigUtilService;

	/**
	 * 计算真实的账户类型
	 *
	 * @param uid
	 * @param bizType
	 * @param assetBank
	 * @param assetProductId
	 * @return
	 */
	public String calcActualAccType(String uid, String bizType, String assetBank, String assetProductId) {
		String accType;
		if (isEnjoyPay(bizType)) {
			return BusinessTypeEnum.ENJOY_PAY.name();
		}
		if (isLightAsset(assetBank)) {
			accType = calcLightAssetActualAccType(uid, assetProductId);
			if (accType == null)
				accType = getAccountBusinessType(bizType, assetBank);
		} else
			accType = bizType;
		if (BizTypeEnum.isLargeLoan(accType))
			accType = PayBusinessTypeEnum.CASH.name();
		return accType;
	}

	/**
	 * 是不是还享花业务
	 * 闪付 商城都归于此业务
	 *
	 * @param bizType
	 * @return
	 */
	public boolean isEnjoyPay(String bizType) {
		return BizTypeCode.isEnjoyPay(bizType) || BizTypeEnum.isFLASH_PAY(bizType) || BizTypeEnum.isFLASH_PAY_EMPLOYEE(bizType);
	}

	public boolean isLightAsset(String assetBank) {
		if (org.apache.commons.lang3.StringUtils.isBlank(assetBank))
			return false;
		return fundConfigUtilService.isLightAssetBank(assetBank);
	}

	/**
	 * 计算轻资产的真实的账户
	 * assetId的应为轻资产，由调用者保证
	 * 如果找不到就返回空
	 *
	 * @param uid
	 * @param assetId
	 * @return {@code null} || TRAFFIC_TRANSFER || TT_CASH
	 */
	private String calcLightAssetActualAccType(String uid, String assetId) {
		try {
			return calcLightAssetActualAccTypeV2(uid, assetId);
		} catch (Exception e) {
			log.warn("uid {} query user credit limit error.", uid, e);
		}

		return null;
	}

	public String calcLightAssetActualAccTypeV2(String uid, String assetId){
		//排除jxd用户
		if(uid.startsWith("jxd")){
			return null;
		}
		List<GetLimitResp> limitResps = creditAccountFeignClient.listLimits(uid, null, null);
		if(CollectionUtils.isEmpty(limitResps)){
			return null;
		}
		if(StringUtils.isNotEmpty(getLimitRespByType(limitResps, PayBusinessTypeEnum.TT_CASH.name(), assetId))){
			return PayBusinessTypeEnum.TT_CASH.name();
		} else if(StringUtils.isNotEmpty(getLimitRespByType(limitResps, PayBusinessTypeEnum.TRAFFIC_TRANSFER.name(), assetId))){
			return PayBusinessTypeEnum.TRAFFIC_TRANSFER.name();
		}

		return null;
	}

	private String getLimitRespByType(List<GetLimitResp> limitResps, String businessType, String assetId){
		Optional<GetLimitResp> optional = limitResps.stream()
				.filter(limitResp -> businessType.concat("&" + assetId).equals(limitResp.getBusinessType()))
				.findFirst();

		GetLimitResp getLimitResp = optional.orElse(null);
		if(getLimitResp != null && getLimitResp.getRiskAvailableAcl() > 0){
			return businessType;
		}
		return null;
	}


	/**
	 * 客户端businessType转成account的businessType
	 *
	 * @param clientBusinessType
	 * @param bank
	 * @return
	 */
	private String getAccountBusinessType(String clientBusinessType, String bank) {
		if (isLightAsset(bank)) {
			if (BizTypeCode.isBalanceTransfer(clientBusinessType)) {
				return PayBusinessTypeEnum.TRAFFIC_TRANSFER.name();
			} else if (BizTypeCode.isCash(clientBusinessType) || BizTypeCode.isLargeLoan(clientBusinessType)) {
				return PayBusinessTypeEnum.TT_CASH.toString();
			}
		}
		return clientBusinessType;
	}
}
