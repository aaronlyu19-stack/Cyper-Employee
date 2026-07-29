package cn.caijiajia.lendengine.lendfront.util;

import cn.caijiajia.campaignconf.common.vo.PeriodVo;
import cn.caijiajia.campaignloan.common.resp.LoanPlanResp;
import cn.caijiajia.campaignloan.common.resp.RepaymentMethodResp;
import cn.caijiajia.lendengine.common.bo.LendRouteV2Bo;
import cn.caijiajia.lendengine.common.bo.PeriodBo;
import cn.caijiajia.lendengine.common.bo.RepaymentMethodBo;
import cn.caijiajia.lendengine.common.constant.RepaymentEnum;
import cn.caijiajia.lendengine.common.req.LendRouteV2Req;
import cn.caijiajia.lendengine.common.req.LendRouteV3Req;
import cn.caijiajia.repayengine.common.constant.BizTypeTag;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class BizFLowUtils {

	/**
	 * 转换自己的bo
	 *
	 * @param loanPlanResp  loanPlanResp
	 * @return List<RepaymentMethodBo>
	 */
	public static List<RepaymentMethodBo> transToRepayBoList(LoanPlanResp loanPlanResp) {
		List<RepaymentMethodResp> loanPlan = loanPlanResp.getLoanPlan().stream()
				.sorted(Comparator.comparing(RepaymentMethodResp::getPriority)).collect(Collectors.toList());
		List<RepaymentMethodBo> repaymentMethodBos = new ArrayList<>();
		for (RepaymentMethodResp repay : loanPlan) {
			RepaymentMethodBo repaymentMethodBo = new RepaymentMethodBo();
			repaymentMethodBo.setRepaymentMethodCode(repay.getRepaymentMethodCode());
			repaymentMethodBo.setRepaymentMethodName(repay.getRepaymentMethodName());
			repaymentMethodBo.setPriority(repay.getPriority());
			repaymentMethodBo.setCornerMark(repay.getCornerMark());
			repaymentMethodBo.setRemark(repay.getRemark());
			List<PeriodBo> listRecommend = new ArrayList<>();
			repay.getRecommendedPeriodList().stream()
					.sorted(Comparator.comparing(PeriodVo::getPriority)).forEach(period -> {
				listRecommend.add(transCustomerPeriodToBo(period));
			});
			repaymentMethodBo.setRecommendedPeriodList(listRecommend);
			List<PeriodBo> listOptional = new ArrayList<>();
			repay.getOptionalPeriodList().stream()
					.sorted(Comparator.comparing(PeriodVo::getPriority)).forEach(period -> {
				listOptional.add(transCustomerPeriodToBo(period));
			});
			// productCd 赋值
			repaymentMethodBo.setProductCd(repay.getProductCd());
			repaymentMethodBo.setOptionalPeriodList(listOptional);
			repaymentMethodBos.add(repaymentMethodBo);
		}
		return repaymentMethodBos;
	}

	public static PeriodBo transCustomerPeriodToBo(PeriodVo periodVo) {
		PeriodBo periodBo = new PeriodBo();
		periodBo.setPeriodCode(periodVo.getPeriodCode());
		periodBo.setPeriodName(periodVo.getPeriodName());
		periodBo.setPattern(periodVo.getPattern().intValue());
		periodBo.setPreferredMethod(periodVo.getPreferredMethod());
		periodBo.setCornerMark(periodVo.getCornerMark());
		periodBo.setRecommendRemark(periodVo.getRecommendRemark());
		periodBo.setLoanAmountLimitMax(periodVo.getLoanAmountLimitMax().intValue());
		periodBo.setLoanAmountLimitMin(periodVo.getLoanAmountLimitMin().intValue());
		periodBo.setPriority(periodVo.getPriority().intValue());
		return periodBo;
	}

	public static LendRouteV2Bo transLendReqToBo(LendRouteV2Req lendRouteV2Req) {
		LendRouteV2Bo lendRouteV2Bo = new LendRouteV2Bo();
		lendRouteV2Bo.setUid(lendRouteV2Req.getUid());
		lendRouteV2Bo.setBizType(lendRouteV2Req.getBizType());
		lendRouteV2Bo.setLendSource(lendRouteV2Req.getLendSource());
		lendRouteV2Bo.setLendAmount(lendRouteV2Req.getLendAmount());
		lendRouteV2Bo.setStage(lendRouteV2Req.getStage());
		lendRouteV2Bo.setRepayType(lendRouteV2Req.getRepayType());
		lendRouteV2Bo.setBizSerial(lendRouteV2Req.getBizSerial());
		lendRouteV2Bo.setAssetType(lendRouteV2Req.getAssetType());
		lendRouteV2Bo.setBank(lendRouteV2Req.getBank());
		lendRouteV2Bo.setAssetId(lendRouteV2Req.getAssetId());
		lendRouteV2Bo.setReqBizType(lendRouteV2Req.getBizType());
		lendRouteV2Bo.setExcludeBanks(lendRouteV2Req.getExcludeBanks());
		return lendRouteV2Bo;

	}
}
