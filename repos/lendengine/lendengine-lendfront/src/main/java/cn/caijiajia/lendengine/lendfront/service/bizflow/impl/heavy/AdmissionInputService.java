package cn.caijiajia.lendengine.lendfront.service.bizflow.impl.heavy;


import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.coupon.common.constants.CouponType;
import cn.caijiajia.coupon.common.domain.vo.CouponVo;
import cn.caijiajia.coupon.feignclient.CouponFeignClient;
import cn.caijiajia.customercenter.sdk.CustomerCardFeignClientProxy;
import cn.caijiajia.customercenter.sdk.GrayUtil;
import cn.caijiajia.lendengine.common.req.QueryStageOrdersReq;
import cn.caijiajia.lendengine.lendcommonservice.service.input.MetricPlusService;
import cn.caijiajia.lendengine.lendcommonservice.service.loanwrapper.LoanWrapperService;
import cn.caijiajia.lendengine.lendfront.configuration.LFConfigs;
import cn.caijiajia.lendengine.lendfront.domain.LendRouteContext;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.req.GetItemValueReq;
import cn.caijiajia.loan.common.req.account.AccountQueryReq;
import cn.caijiajia.loan.common.resp.account.AccountQueryResp;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import org.assertj.core.util.Sets;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.util.*;

/**
 * @author caochen
 * 代码从lendengine copy过来
 * 从 FrontAdmissionService 拆分出来
 */
@Service
public class AdmissionInputService {

	Logger logger = LoggerFactory.getLogger(this.getClass());


	@Autowired
	private LoanWrapperService loanWrapperService;

	@Autowired
	private CouponFeignClient couponFeignClient;

	@Autowired
	private CardFeignClient cardFeignClient;

	@Autowired
	private CustomerCardFeignClientProxy customerCardFeignClientProxy;

	@Autowired
	private LFConfigs configs;

	@Autowired
	private MetricPlusService metricPlusService;


	/**
	 * 临时逻辑 部分逻辑替loan取 后期要删除
	 *
	 * @param facts
	 * @param context
	 */
	public void getRouteInputKeys(Map<String, Object> facts, LendRouteContext context) {
		String uid = context.getLendRouteV2Bo().getUid();
		// annualFeeRateMax
		setAnnualFeeRateMax(facts, context);
		// 获取费率 annualFeeRate
		setAnnualFeeRate(facts, context);
		// firstLend
		setFirstLend(facts, uid);
		// cardBin cardBank
		setCardInfo(facts, context);
		// repayCardNo
		setRepayCardNo(facts, context);
		// hasLendCouponTypes
		setHasLendCoupons(facts, context);
		//维纳计划自产输入项
		addWeNaInput(facts);
	}

	/**
	 * 获取轮询使用的优惠券
	 * @param context
	 * @return
	 */
	public String getUseCouponType(LendRouteContext context) {
		if (!Strings.isNullOrEmpty(context.getLendRouteV2Bo().getCouponId())) {
			CouponVo couponDetails = couponFeignClient.getCouponDetails(context.getLendRouteV2Bo().getCouponId());
			if (couponDetails != null) {
				return couponDetails.getType();
			}
		}
		return null;
	}

	private void setRepayCardNo(Map<String, Object> facts, LendRouteContext context) {
		if (!Strings.isNullOrEmpty(context.getLendRouteV2Bo().getRepayCardId())) {
			CardWrapper cardWrapper;
			String uid = context.getLendRouteV2Bo().getUid();
			if (GrayUtil.inGray(uid)) {
				cardWrapper = customerCardFeignClientProxy.getCardByCardId(uid, context.getLendRouteV2Bo().getRepayCardId());
			} else {
				cardWrapper = cardFeignClient.getCard(context.getLendRouteV2Bo().getRepayCardId());
			}
			if (cardWrapper != null && cardWrapper.getCard() != null) {
				CardVo cardVo = cardWrapper.getCard();
				facts.put("repayCardNo", cardVo.getCardNo());
			}
		}
	}

	private void setCardInfo(Map<String, Object> facts, LendRouteContext context) {
		if (!Strings.isNullOrEmpty(context.getLendRouteV2Bo().getLendCardId())) {
			CardWrapper cardWrapper;
			String uid = context.getLendRouteV2Bo().getUid();
			if (GrayUtil.inGray(uid)) {
				cardWrapper = customerCardFeignClientProxy.getCardByCardId(uid, context.getLendRouteV2Bo().getLendCardId());
			} else {
				cardWrapper = cardFeignClient.getCard(context.getLendRouteV2Bo().getLendCardId());
			}
			if (cardWrapper != null && cardWrapper.getCard() != null) {
				CardVo cardVo = cardWrapper.getCard();
				facts.put("cardBank", cardVo.getBankName());
				facts.put("cardBin", cardVo.getCardBin());
			}
		}
	}

	private void setFirstLend(Map<String, Object> facts, String uid) {
		List<String> orderStatus = new ArrayList<>();
		if (configs.getFirstLendOptimize() != null && configs.getFirstLendOptimize() == 1) {
			orderStatus.addAll(Lists.newArrayList(StageOrderStatus.LENDING.name(),
					StageOrderStatus.EXCEED.name(),
					StageOrderStatus.PAY_OFF.name(),
					StageOrderStatus.THIRD_PAYING.name()));
		}

		QueryStageOrdersReq queryStageOrdersReq = QueryStageOrdersReq.builder()
				.uid(uid)
				.statusList(orderStatus)
				.includePlan(false)
				.queryArchivedData(false)
				.build();
		StageOrdersResp stageOrdersResp = loanWrapperService.getOrdersInfo(queryStageOrdersReq);
		if (stageOrdersResp != null && !CollectionUtils.isEmpty(stageOrdersResp.getOrdersInfoList())) {
			facts.put("firstLend", Boolean.FALSE);
		} else {
			facts.put("firstLend", Boolean.TRUE);
		}
	}

	private void setAnnualFeeRate(Map<String, Object> facts, LendRouteContext context) {
		AccountQueryReq accountQueryReq = AccountQueryReq.builder()
				.uid(context.getLendRouteV2Bo().getUid())
				.businessTypes(Lists.newArrayList(context.getLendRouteV2Bo().getBizType()))
				.build();
		List<AccountQueryResp> accountQueryResps = loanWrapperService.queryAccounts(accountQueryReq);
		if (!CollectionUtils.isEmpty(accountQueryResps)) {
			List<JSONObject> feeRateInfoList = accountQueryResps.get(0).getFeeRateInfoList();
			if (!CollectionUtils.isEmpty(feeRateInfoList)) {
				for (JSONObject feeRateInfo : feeRateInfoList) {
					Integer stage = feeRateInfo.getInteger("stage");
					Float annualFeeRate = feeRateInfo.getFloat("annualFeeRate");
					if(stage == null) {
						continue;
					}

					switch (stage) {
						case 3:
							facts.put("IRR3", annualFeeRate);
							break;
						case 6:
							facts.put("IRR6", annualFeeRate);
							break;
						case 12:
							facts.put("IRR12", annualFeeRate);
							break;
						default:
							break;
						}
				}

				if (context.getLendRouteV2Bo().getStage() != null && context.getLendRouteV2Bo().getStage() > 0) {
					feeRateInfoList.stream()
							.filter(feeRateInfo -> context.getLendRouteV2Bo().getStage().equals(Integer.valueOf(feeRateInfo.get("stage").toString())))
							.findFirst().ifPresent(feeRateInfo -> facts.put("annualFeeRate", feeRateInfo.get("annualFeeRate")));
				}
			}
		}
	}

	private void setAnnualFeeRateMax(Map<String, Object> facts, LendRouteContext context) {
		String[] keys = new String[]{"annualFeeRateMax"};
		GetItemValueReq getItemValueReq = GetItemValueReq.builder()
				.uid(context.getLendRouteV2Bo().getUid())
				.itemKeyList(Arrays.asList(keys))
				.build();

		Map<String, Object> itemValues = loanWrapperService.getLendItemValues(getItemValueReq);
		if (itemValues != null) {
			facts.putAll(itemValues);
		}
	}

	private void addWeNaInput(Map<String, Object> facts) {
		try {
			return;
//			Map<String, Object> map = metricPlusService.getWeiNaInputByAssetBankAndAssetId();
//			if (MapUtils.isNotEmpty(map)) {
//				facts.putAll(map);
//			}
		} catch (Exception e) {
			logger.warn("借款2.0添加维纳输入项异常",e);
		}
	}



	private void setHasLendCoupons(Map<String, Object> facts, LendRouteContext context) {
		try {
			String uid = context.getLendRouteV2Bo().getUid();
			StringBuilder stringBuilder = new StringBuilder();
			String couponType = stringBuilder.append(CouponType.INTEREST.name())
					.append(",")
					.append(CouponType.FIXED_FEE_RATE_COUPON.name())
					.append(",")
					.append(CouponType.LEND_CASH_REWARD.name())
					.append(",")
					.append(CouponType.INTEREST_DISCOUNT_COUPON.name())
					.append(",")
					.append(CouponType.FIXED_RATE_COUPON.name())
					.toString();

			Map<String, Object> couponResult = couponFeignClient.getRpcUserAvailableCoupons(uid, couponType, null, null);
			if (couponResult != null && couponResult.size() >= 1 && couponResult.containsKey("coupons")) {
				List<CouponVo> coupons = null;
				if(!ObjectUtils.isEmpty(couponResult.get("coupons"))){
					 String arrayStr = JSONObject.toJSONString(couponResult.get("coupons"));
					 coupons = JSONObject.parseArray(arrayStr, CouponVo.class);
				}
				if (!CollectionUtils.isEmpty(coupons)) {
					facts.put("hasLendCouponTypes", getHasLendCouponTypes(coupons, context.getBizType()));
				} else {
					facts.put("hasLendCouponTypes", "EMPTY");
				}
			}
		} catch (Exception e) {
			logger.warn("解析优惠券异常", e);
			facts.put("hasLendCouponTypes", "EX");
		}
	}


	private String getHasLendCouponTypes(List<CouponVo> couponList, String businessType) {
		Set<String> set = Sets.newHashSet();
		StringBuilder resBuild = new StringBuilder();
		businessType = Strings.isNullOrEmpty(businessType) ? BusinessTypeEnum.BALANCE_TRANSFER.name() : businessType;

		outLoop:
		for (CouponVo coupon : couponList) {
			if (coupon.getType().equals(CouponType.LEND_CASH_REWARD.name())) {
				continue;
			}

			String useConditions = coupon.getUseConditions();
			if (Strings.isNullOrEmpty(useConditions)) {
				set.add(coupon.getType() == null ? null : coupon.getType());
				continue;
			}

			JSONArray useConditionArr = JSON.parseArray(useConditions);
			for (Object cond : useConditionArr) {
				if (resBuild.length() > 0) {
					resBuild.append(",");
				}
				Map<String, Object> useCondition = JSON.parseObject(cond.toString());
				List<String> applyToBizTypes = (List) useCondition.get("applyToBizTypes");
				if (org.apache.commons.collections4.CollectionUtils.isEmpty(applyToBizTypes)) {
					set.add(coupon.getType() == null ? null : coupon.getType());
					continue outLoop;
				}
				if (applyToBizTypes.contains(businessType)) {
					set.add(coupon.getType() == null ? null : coupon.getType());
					continue outLoop;
				}
			}
		}

		for (String type : set) {
			if (resBuild.length() > 0) {
				resBuild.append(",");
			}
			resBuild.append(type);
		}
		String res = resBuild.toString();
		if (org.apache.commons.lang3.StringUtils.isBlank(res)) {
			res = "EMPTY";
		}
		return res;
	}
}
