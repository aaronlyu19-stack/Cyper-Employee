package cn.caijiajia.channelcore.difference.defaults.handle.lend;

import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialPlanResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialReq;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialResp;
import cn.caijiajia.channelcore.service.common.lend.ILendTrialService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import com.google.common.collect.Lists;

import javax.annotation.Resource;
import java.util.List;

/**
 * 借款试算服务-无uid
 *
 * @author wangtaotao
 * @date 2025/5/21
 */
@RestFulHandler(name = "lendTrialWithoutUid", describe = "【接口】借款试算服务-无uid")
public class LendTrialWithoutUidHandlerService extends AbsRestFulHandlerService<LendTrialRequest, LendTrialResponse> {

    @Resource
    private ILendTrialService lendTrialService;
    @Resource
    private ConfigsUtil configsUtil;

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
            repaymentPlans.add(repaymentPlan);
        }
        return repaymentPlans;
    }

    @Override
    public LendTrialResponse handle(LendTrialRequest request) {
        LendTrialReq lendTrialReq = new LendTrialReq();
        lendTrialReq.setCuid(request.getUserId());
        lendTrialReq.setSerial(request.getRequestNo());
        lendTrialReq.setAmount(request.getAmount());
        lendTrialReq.setStage(request.getStage());
        lendTrialReq.setChannel(HttpReqContextLocal.getChannel());
        lendTrialReq.setAnnualFeeRate(request.getAnnualFeeRate());
        final LendTrialResp lendTrialResp = lendTrialService.lendTrialWithoutUid(lendTrialReq);
        LendTrialResponse lendTrialResponse = new LendTrialResponse();
        lendTrialResponse.setUserId(request.getUserId());
        lendTrialResponse.setRequestNo(request.getRequestNo());
        lendTrialResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
        lendTrialResponse.setPrincipal(lendTrialResp.getTotalPrincipal());
        lendTrialResponse.setFee(lendTrialResp.getTotalFee());
        lendTrialResponse.setRepayAmount(lendTrialResp.getTotalRepayAmount());
        return convertResult(lendTrialResponse, lendTrialResp);
    }

    private LendTrialResponse convertResult(LendTrialResponse lendTrialResponse, LendTrialResp lendTrialResp) {
        List<LendTrialPlanResponse> repayPlans = getRepaymentPlans(lendTrialResp);
        lendTrialResponse.setRepayPlans(repayPlans);
        lendTrialResponse.setBank(lendTrialResp.getAssetBank());
        lendTrialResponse.setActualAmount(lendTrialResp.getTotalLendAmount());
        lendTrialResponse.setRepayAmount(lendTrialResp.getTotalRepayAmount());
        lendTrialResponse.setAssetBank(lendTrialResp.getAssetBank());
        lendTrialResponse.setCustomerIRR(lendTrialResp.getCustomerIRR());
        lendTrialResponse.setRemark("本金" + lendTrialResp.getTotalLendAmount() / 100.0 + "元，利息" + lendTrialResp.getFee() / 100.0 + "元");
        lendTrialResponse.setRateDesc("您的核批月利率为" + (float) Math.round(lendTrialResp.getFeeRate() * 10000) / 100 + "%，每月等额本息还款。");
        lendTrialResponse.setBankAreas(configsUtil.getBankAreas(HttpReqContextLocal.getChannel(), lendTrialResp.getAssetBank(), CommonConsts.HTBANK));
        return lendTrialResponse;
    }

    @Override
    public void verifyParameter(LendTrialRequest request) {
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return null;
    }
}
