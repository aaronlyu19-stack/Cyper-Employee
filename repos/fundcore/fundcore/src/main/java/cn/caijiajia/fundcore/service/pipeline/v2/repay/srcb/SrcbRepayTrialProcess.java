package cn.caijiajia.fundcore.service.pipeline.v2.repay.srcb;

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
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Created by zhanghao on 2019/6/27.
 */
@Slf4j
@Service
public class SrcbRepayTrialProcess extends AutoNameProcess<RepayTransBo> {

    @Autowired
    private CommonService commonService;
    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private Configs configs;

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
        RepayTrialResp repayTrialResp = fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), TransCodeEnum.REPAY_TRIAL_V2, JSONObject.toJSONString(repayTransBo), RepayTrialResp.class);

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
