package cn.caijiajia.channelcore.difference.defaults.bizflow.process.lend.trial;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.BaseChannelProcess;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialPlanResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeOutBo;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialReq;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialResp;
import cn.caijiajia.channelcore.service.common.lend.ILendTrialService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2022/10/28 15:25
 */
@Slf4j
@Component("lendTrialProcess003")
public class LendTrialProcess003 extends BaseChannelProcess {

    @Resource
    private ILendTrialService lendTrialService;

    @Autowired
    private Configs configs;

    @Resource
    private ConfigsUtil configsUtil;

    @Override
    protected ProcessResult process(ProcessContext<BizContext> processContext, BizContext bizContext) {
        LendTrialRequest request = bizContext.getLendTrialRequest();
        UserTradBusineTypeOutBo userTradBusType = bizContext.getUserTradBusineTypeOutBo();
        String channel = FactsUtils.getFactsString(processContext.getFacts(), BizFact.CHANNEL.getCode());
        String uid =  FactsUtils.getFactsString(processContext.getFacts(),BizFact.UID.getCode());
        //调用公共试算逻辑
        LendTrialReq lendTrialReq = new LendTrialReq();
        lendTrialReq.setUid(uid);
        lendTrialReq.setCuid(request.getUserId());
        lendTrialReq.setSerial(request.getRequestNo());
        lendTrialReq.setAmount(request.getAmount());
        lendTrialReq.setPrePayType(userTradBusType.getBusineType());
        lendTrialReq.setStage(request.getStage());
        lendTrialReq.setChannel(channel);
        lendTrialReq.setExtInfo(request.getExtInfo());
        lendTrialReq.setLoanLifeToken(request.getLoanLifeToken());
        lendTrialReq.setChannelSupportEquityLend(request.getChannelSupportEquityLend());
        LendTrialResp lendTrialResp = lendTrialService.lendTrial(lendTrialReq,userTradBusType);
        bizContext.setLendTrialResp(lendTrialResp);

        LendTrialResponse lendTrialResponse = new LendTrialResponse();
        lendTrialResponse.setUserId(request.getUserId());
        lendTrialResponse.setUid(uid);
        lendTrialResponse.setRequestNo(request.getRequestNo());
        lendTrialResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
        bizContext.setLendTrialResponse(convertResult(lendTrialResponse, lendTrialResp));
        return createSuccessProcessResult();
    }

    @Override
    protected ProcessResult exceptionCaught(ProcessContext<BizContext> processContext, BizContext bizContext, Exception e) {
        String errorMsg = ChannelBusinessErrorEnum.LEND_TRIAL_FAIL.getMsg();
        if (e instanceof BizException) {
            errorMsg = ((BizException) e).getErrorMessage();
        }
        if (e instanceof ServiceException) {
            errorMsg = e.getMessage();
        }
        processContext.addFact(BizFact.ERROR_MSG.getCode(), errorMsg);
        return super.exceptionCaught(processContext, bizContext, e);
    }

    private LendTrialResponse convertResult(LendTrialResponse lendTrialResponse, LendTrialResp lendTrialResp) {
        List<LendTrialPlanResponse> repayPlans = getRepaymentPlans(lendTrialResp);
        lendTrialResponse.setRepayPlans(repayPlans);
        lendTrialResponse.setBank(lendTrialResp.getAssetBank());
        lendTrialResponse.setActualAmount(lendTrialResp.getTotalLendAmount());
        lendTrialResponse.setRepayAmount(lendTrialResp.getTotalRepayAmount());
        lendTrialResponse.setAssetBank(lendTrialResp.getAssetBank());
        lendTrialResponse.setRemark("本金" + lendTrialResp.getTotalLendAmount() / 100.0 + "元，利息" + lendTrialResp.getFee() / 100.0 + "元");
        lendTrialResponse.setRateDesc("您的核批月利率为" + (float) Math.round(lendTrialResp.getFeeRate() * 10000) / 100 + "%，每月等额本息还款。");
        lendTrialResponse.setBankAreas(configsUtil.getBankAreas(HttpReqContextLocal.getChannel(),lendTrialResp.getAssetBank(),CommonConsts.HTBANK));
        lendTrialResponse.setCustomerIRR(lendTrialResp.getCustomerIRR());
        lendTrialResponse.setPrincipal(lendTrialResp.getTotalPrincipal());
        lendTrialResponse.setWarrantyFee(lendTrialResp.getTotalWarrantyFee());
        lendTrialResponse.setFee(lendTrialResp.getTotalFee());
        lendTrialResponse.setTotalStage(lendTrialResp.getTotalStage());
        lendTrialResponse.setEquityLendTrialInfo(lendTrialResp.getEquityLendTrialInfo());
        lendTrialResponse.setTotalAmcFee(lendTrialResp.getTotalAmcFee());
        return lendTrialResponse;
    }

    private static List<LendTrialPlanResponse> getRepaymentPlans(LendTrialResp lendTrialResp) {
        List<LendTrialResp.PlanResp> plans = lendTrialResp.getPlanResps();
        List<LendTrialPlanResponse> repaymentPlans = Lists.newArrayList();
        for (LendTrialResp.PlanResp plan : plans) {
            LendTrialPlanResponse repaymentPlan = new LendTrialPlanResponse();
            /// 期数
            repaymentPlan.setPeriodNo(plan.getPeriod());
            /// 还款日
            repaymentPlan.setDueTime(plan.getRepaymentDate());
            /// 当前还款总金额
            repaymentPlan.setAmount(plan.getAmount());
            /// 本金
            repaymentPlan.setPrincipal(plan.getPrincipal());
            /// 利息
            repaymentPlan.setFee(plan.getFee());
            /// 担保费
            repaymentPlan.setWarrantyFee(plan.getWarrantyFee());
            // 资产管理咨询费
            repaymentPlan.setAmcFee(plan.getAmcFee());
            // 原始资产管理咨询费
            repaymentPlan.setOriginalAmcFee(plan.getOriginalAmcFee());
            // 优惠券减免资产管理咨询费
            repaymentPlan.setCouponAmcFee(plan.getCouponAmcFee());
            repaymentPlans.add(repaymentPlan);
        }
        return repaymentPlans;
    }

    @Override
    public String getName() {
        return "试算执行";
    }
}
