package cn.caijiajia.fundcore.service.pipeline.v2.repay.singlerepay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * 单期还款试算，用去针对资方单期还款和结清是不同接口的情况
 *
 * Created by huangshimin on 2020-08-17.
 */
@Slf4j
@Service
public class SingleRepayTrialProcess extends AutoNameProcess<RepayTransBo> {

    @Autowired
    private CommonService commonService;
    @Autowired
    private Configs configs;


    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        BizSupportEnum bizSupportEnum = Optional.ofNullable(repayTransBo.getBizSupport()).orElse(BizSupportEnum.REPAY_TRIAL);
        List<String> supportBanks = configs.getNeedDardPeriodByScene().get(bizSupportEnum.toString());
        final boolean needDardPeriod = Optional.ofNullable(supportBanks).map(banks -> banks.contains(repayTransBo.getBank())).orElse(false);
        //黑暗期设定
        if (commonService.isDarkness(repayTransBo.getBank()) && needDardPeriod) {
            return pause(repayTransBo.getBank() + ":黑暗期拦截");
        }

        RepayTrialResp repayTrialResp = fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), TransCodeEnum.SINGLE_REPAY_TRIAL, JSONObject.toJSONString(repayTransBo), RepayTrialResp.class);

        return Optional.ofNullable(repayTrialResp).map(resp -> {
            if (StatusEnum.SUCCESS == resp.getStatus()) {
                processContext.getRequestParam().setRepayTrialResp(resp);
                return next();
            } else if (StatusEnum.FAIL == resp.getStatus() && "试算异常,此次还款失败".equals(resp.getRetMsg())) {
                RepayResult result = RepayResult.builder().status(StatusEnum.FAIL)
                        .retMsg("试算异常,此次还款失败")
                        .build();
                repayTransBo.setRepayResult(result);
                processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
                processContext.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.FAIL);
                return next();
            }
            return pause();
        }).orElseGet(() -> pause());
    }
}
