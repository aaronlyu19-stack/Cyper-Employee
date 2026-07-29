package cn.caijiajia.channelcore.openapi.convert.xykd;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.entity.EquityInfoVO;
import cn.caijiajia.channelcore.entity.entity.EquityLendTrialVO;
import cn.caijiajia.channelcore.entity.entity.LendTrialVO;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialPlanResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.openapi.constant.xykd.LoanFundMode;
import cn.caijiajia.channelcore.openapi.entity.xykd.XykdLendTrialData;
import cn.caijiajia.channelcore.openapi.entity.xykd.XykdLendTrialData.BenefitInfo;
import cn.caijiajia.channelcore.openapi.entity.xykd.XykdLendTrialData.RepayPlan;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.date.DateUtil;
import com.xiaoleilu.hutool.convert.Convert;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 试算接口转换服务
 *
 * @author shaowei.duan
 * @date 2025-07-28
 */
@Service("xykdLendTrialConvertServiceImpl")
public class LendTrialConvertServiceImpl extends BaseConvertService implements IConvertService {

    @Override
    public String channel() {
        return SystemConstant.XYKD_ROUTENAME;
    }

    @Override
    public String scene() {
        return RouteKey.LEND_TRIAL;
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        return requestBody;
    }
    
    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        LendTrialResponse lendTrialResponse = (LendTrialResponse) responseBody;
        /// 分期信息
        List<RepayPlan> replayPlan = 
        Optional.ofNullable(lendTrialResponse).map(lendtrial -> {
            List<LendTrialPlanResponse> repayPlans = lendtrial.getRepayPlans();
            if (CollectionUtils.isEmpty(repayPlans)) {
                return new ArrayList<RepayPlan>();
            }
            return repayPlans.stream().map(plan -> RepayPlan.builder()
                    .period(plan.getPeriodNo())
                    .repayDate(DateUtil.format(DateUtil.date(plan.getDueTime()), "yyyyMMdd"))
                    .planRepayAmount(plan.getAmount())
                    .planRepayPrincipal(plan.getPrincipal())
                    .planRepayInterest(plan.getFee())
                    .planRepayOtherFeeTotal(plan.getWarrantyFee())
                    .planRepayAmcServiceFee(plan.getAmcFee())
                    .build()).collect(Collectors.toList());
        }).orElse(ListUtil.empty());
        /// 权益信息
        BenefitInfo benefitInfo = 
        Optional.ofNullable(lendTrialResponse).map(lendtrial -> {
            EquityLendTrialVO equityLendTrial = lendtrial.getEquityLendTrialInfo();
            if (equityLendTrial == null) {
                return null;
            }
            EquityInfoVO vo = equityLendTrial.getEquityInfo();
            if (vo == null) {
                return null;
            }
            return BenefitInfo.builder().benefitId(lendtrial.getRequestNo())
                    .benefitName(vo.getProductName())
                    .benefitPrice(Convert.toLong(vo.getAmount()))
                    .benefitExplainPage(Optional.ofNullable(vo.getEquityUrlList()).map(equit -> CollectionUtils.isEmpty(equit) ? null : equit.get(0)).orElse(null))
                    .benefitFaceValue(Convert.toLong(vo.getProductAmount()))
                    .benefitSaveAmount(Convert.toLong(vo.getSavingAmount()))
                    .build();
        }).orElse(null);
        /// 分期信息
        List<RepayPlan> benefitRepayPlanList = 
        Optional.ofNullable(lendTrialResponse).map(lendtrial -> {
            EquityLendTrialVO trialVo = lendtrial.getEquityLendTrialInfo();
            List<cn.caijiajia.channelcore.entity.entity.LendTrialVO.RepayPlan> repayPlans = 
                    Optional.ofNullable(trialVo).map(EquityLendTrialVO::getLendTrialInfo)
                    .map(LendTrialVO::getRepayPlanList).orElse(ListUtil.empty());
            if (CollectionUtils.isEmpty(repayPlans)) {
                return new ArrayList<RepayPlan>();
            }
            return repayPlans.stream().map(plan -> RepayPlan.builder()
                    .period(plan.getStageNo())
                    .repayDate(DateUtil.format(DateUtil.date(plan.getDueDate()), "yyyyMMdd"))
                    .planRepayAmount(plan.getAmount())
                    .planRepayPrincipal(plan.getPrincipal())
                    .planRepayInterest(plan.getFee())
                    .planRepayOtherFeeTotal(plan.getWarrantyFee())
                    .planRepayAmcServiceFee(0)
                    .build()).collect(Collectors.toList());
        }).orElse(ListUtil.empty());
        final XykdLendTrialData trialData = XykdLendTrialData.builder()
                .shouldRepayAmount(Optional.ofNullable(lendTrialResponse).map(LendTrialResponse::getRepayAmount).orElse(null))
                .shouldRepayPrincipal(Optional.ofNullable(lendTrialResponse).map(LendTrialResponse::getPrincipal).orElse(null))
                .shouldRepayInterest(Optional.ofNullable(lendTrialResponse).map(LendTrialResponse::getFee).orElse(null))
                .shouldRepayOtherFee(Optional.ofNullable(lendTrialResponse).map(LendTrialResponse::getWarrantyFee).orElse(null))
                .repayPlanItems(replayPlan)
                .benefitInfo(benefitInfo)
                .benefitRepayPlanList(benefitRepayPlanList)
                .build();
        int totalAmcFee = Optional.ofNullable(lendTrialResponse).map(LendTrialResponse::getTotalAmcFee).orElse(0);
        if (totalAmcFee > 0) {
            trialData.setLoanFundMode(LoanFundMode.AMC.name());
        }
        return super.success(trialData);
    }

}
