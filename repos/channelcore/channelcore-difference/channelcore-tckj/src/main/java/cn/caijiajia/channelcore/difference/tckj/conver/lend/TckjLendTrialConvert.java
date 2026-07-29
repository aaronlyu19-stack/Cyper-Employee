package cn.caijiajia.channelcore.difference.tckj.conver.lend;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.tckj.conver.TckjGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.tckj.entity.vo.PayPlan;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.lend.TckjLendTrialRequest;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.lend.TckjLendTrialResponse;
import cn.caijiajia.channelcore.difference.tckj.exception.ParamConvertException;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialResp;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;

import javax.validation.Validator;
import java.util.List;

import static cn.caijiajia.channelcore.difference.tckj.constants.http.InterestRateEnum.COMPREHENSIVE_YEAR_INTEREST_RATE;
import static cn.caijiajia.channelcore.difference.tckj.constants.http.InterestRateEnum.DAY_INTEREST_RATE;

/**
 * @author wuxiaoxing
 * @date 2022/10/26 18:19
 */
@HttpHandlerConvertor(routeName = SystemConstant.TCKJ_ROUTENAME, routeKey = "lendTrial")
public class TckjLendTrialConvert extends TckjGroovyHttpConvertor {

    @Autowired
    private Validator validator;

    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;

    @Override
    public Request convertorToRequest(Object obj) {
        TckjLendTrialRequest tckjLendTrialRequest = JSON
                .parseObject(obj.toString(), TckjLendTrialRequest.class);
        ValidateUtil.validate(validator, tckjLendTrialRequest);
        String channel = HttpReqContextLocal.getChannel();
        UserApply ua = userApplyWrapMapper.getUserApplyPassByCuid(tckjLendTrialRequest.getOpenId(), channel);
        if (ua == null) {
            throw new ParamConvertException("平台授信流水号参数不合法");
        }
        return LendTrialRequest.builder()
                .amount(tckjLendTrialRequest.getAmount())
                .requestNo(tckjLendTrialRequest.getOrderId().toString())
                .stage(tckjLendTrialRequest.getTerm())
                .userId(ua.getCuid())
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof LendTrialResponse, () -> new ParamConvertException("LendTrialResponse Illegal"));
        LendTrialResponse lendTrialResponse = (LendTrialResponse) obj;
        LendTrialResp trialResp = (LendTrialResp) HttpReqContextLocal.getArgs().get("serviceData");
        List<PayPlan> repayPlanList = Lists.newArrayList();
        Integer totalPrincipal = 0;
        Integer totalFee = 0;
        Integer totalWarrantyFee = 0;
        for (LendTrialResp.PlanResp planResp : trialResp.getPlanResps()) {
            totalPrincipal = totalPrincipal + planResp.getPrincipal();
            totalFee = totalFee + planResp.getFee();
            totalWarrantyFee = totalWarrantyFee + planResp.getWarrantyFee();
            JSONObject serviceFeeDetail = new JSONObject();
            serviceFeeDetail.put("担保费",planResp.getWarrantyFee());
            repayPlanList.add(PayPlan.builder()
                    .interest(planResp.getFee())
                    .periodNo(planResp.getPeriod())
                    .principal(planResp.getPrincipal())
                    .repayDate(planResp.getRepaymentDate())
                    .serviceFee(planResp.getWarrantyFee())
                    .serviceFeeDetail(serviceFeeDetail)
                    .serviceFeeName("担保费")
                    .amount(planResp.getAmount())
                    .build());
        }

        JSONObject serviceFeeDetail = new JSONObject();
        serviceFeeDetail.put("担保费",totalWarrantyFee);
        return TckjLendTrialResponse.builder()
                .annualInterestRateName(COMPREHENSIVE_YEAR_INTEREST_RATE.getDesc())
                .annualInterestRateValue(String.format("%.4f", trialResp.getRealAnnualFeeRate().doubleValue() * 100)+"%")
                .interestRateName(DAY_INTEREST_RATE.getDesc())
                .interestRateValue(String.format("%.4f", trialResp.getRealAnnualFeeRate().doubleValue() * 100 / 365)+"%")
                .needFee(0)
                .needLoanUsage(1)
                .payAmount(totalPrincipal)
                .repayPlanList(repayPlanList)
                .totalAmount(trialResp.getTotalRepayAmount())
                .totalInterest(totalFee)
                .totalPrincipal(totalPrincipal)
                .totalServiceFee(totalWarrantyFee)
                .totalServiceFeeDetail(serviceFeeDetail)
                .totalServiceFeeName("担保费")
                .bankAreas(lendTrialResponse.getBankAreas())
                .build();
    }
}
