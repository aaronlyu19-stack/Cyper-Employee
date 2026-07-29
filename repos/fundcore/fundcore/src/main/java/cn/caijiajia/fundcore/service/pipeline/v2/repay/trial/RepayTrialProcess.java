package cn.caijiajia.fundcore.service.pipeline.v2.repay.trial;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.*;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.repayTrial.FundConfigRepayTrialCheckService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Created by zhanghao on 2019/6/27.
 */
@Slf4j
@Service
public class RepayTrialProcess extends AutoNameProcess<RepayTransBo> {

    @Autowired
    private CommonService commonService;
    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private Configs configs;
    @Autowired
    private FundConfigRepayTrialCheckService fundConfigRepayTrialCheckService;
    @Autowired
    private StandardGrayChecker standardGrayChecker;

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        BizSupportEnum bizSupportEnum = Optional.ofNullable(repayTransBo.getBizSupport()).orElse(BizSupportEnum.REPAY_TRIAL);
        String bank = repayTransBo.getBank();
        List<String> supportBanks = configs.getNeedDardPeriodByScene().get(bizSupportEnum.toString());
        final boolean needDardPeriod = Optional.ofNullable(supportBanks).map(banks -> banks.contains(repayTransBo.getBank())).orElse(false);
        //黑暗期设定
        if (commonService.isDarkness(repayTransBo.getBank()) && needDardPeriod) {
            return pause(bank + ":黑暗期拦截");
        }
        // 根据业务场景特定黑暗期拦截请求
        if (commonService.inSpecificDarkPeriod(repayTransBo.getBank(), bizSupportEnum.toString())) {
            return pause("特定黑暗期拦截");
        }

        if(BankEnum.ZBANK.name().equals(repayTransBo.getBank())){
            repayTransBo.setRequestNo(sequenceUtil.getSeqNo(repayTransBo.getBank(), BizSupportEnum.REPAY_TRIAL));
            repayTransBo.getDataJson().put("channel",configs.getChannel().get(repayTransBo.getBank()));
        }
        if (configs.getGetBankTokenInfo().containsKey(bank)) {
            String accessToken = commonService.getAccessToken(bank);
            if (StringUtils.isNotBlank(accessToken)) {
                repayTransBo.setAccessToken(accessToken);
            } else {
                return createPausedProcessResult("Token not obtained");
            }
        }

        RepayTrialResp repayTrialResp = fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), TransCodeEnum.REPAY_TRIAL, JSONObject.toJSONString(repayTransBo), RepayTrialResp.class);


        return Optional.ofNullable(repayTrialResp).map(resp -> {
            try {
                repayTransBo.setRepayTrialResp(resp);
                // 只有扣款，并且在灰度内才走校验
                if (Objects.equals(repayTransBo.getTransType(), TransType.REPAY.name())
                        && (repayTransBo.isRepayCheckGrayFlag() || standardGrayChecker.support(StandardBusinessTypeEnum.REPAY_CHECK.name(), repayTransBo.getBank(), repayTransBo.getUid(), repayTransBo.getAssetId()))) {
                    // 试算后，走试算校验的处理类
                    fundConfigRepayTrialCheckService.repayTrialCheck(repayTransBo);
                }
            } catch (CjjClientException e) {
                buildRepayTrialResult(processContext, repayTransBo, e.getMessage());
                return next();
            }
            if (StatusEnum.SUCCESS == resp.getStatus()) {
                processContext.getRequestParam().setRepayTrialResp(resp);
                return next();
            } else if (StatusEnum.FAIL == resp.getStatus() && "试算异常,此次还款失败".equals(resp.getRetMsg())) {
                buildRepayTrialResult(processContext, repayTransBo, "试算异常,此次还款失败");
                return next();
            }
            return pause();
        }).orElseGet(() -> pause());
    }

    private void buildRepayTrialResult(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo, String retMsg) {
        RepayResult result = RepayResult.builder().status(StatusEnum.FAIL)
                .retMsg(retMsg)
                .build();
        repayTransBo.setRepayResult(result);
        processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
        processContext.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.FAIL);
    }
}
