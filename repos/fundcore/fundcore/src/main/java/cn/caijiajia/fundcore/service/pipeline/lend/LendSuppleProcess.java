package cn.caijiajia.fundcore.service.pipeline.lend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;

/**
 * 借款推送补充资料信息
 */
@Slf4j
public class LendSuppleProcess extends AutoNameProcess<LendTransBo> {
    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        QuotaHandleResult quotaHandleResult;
        try {
            JSONObject dataJson = new JSONObject();
            dataJson.put(GwParamKeyConstant.LEND_FORM, lendTransBo.getLendForm());
            dataJson.put(GwParamKeyConstant.APPLY_NO, lendTransBo.getLendProcess().getApplyNo());
            dataJson.put(GwParamKeyConstant.DATA, lendTransBo.getDataJson());
            dataJson.put(GwParamKeyConstant.CREDIT_RESULT, lendTransBo.getLendProcess().getCreditResult() != null ? lendTransBo.getLendProcess().getCreditResult() : "");
            quotaHandleResult = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), TransCodeEnum.LEND_SUPPLE,
                    JSONObject.toJSONString(dataJson), QuotaHandleResult.class);
            return Optional.ofNullable(quotaHandleResult).map(result -> {
                if (StatusEnum.SUCCESS == result.getStatus()) {
                    processContext.addFact(DecisionInputConstant.FACT_PRE_LEND_CHECK_STATUS, StatusEnum.SUCCESS);
                    return next();
                } else if (StatusEnum.FAIL == result.getStatus()) {
                    processContext.addFact(DecisionInputConstant.FACT_PRE_LEND_CHECK_STATUS, StatusEnum.FAIL);
                    lendTransBo.getLendProcess().setLendResult(result);
                    return next();
                }
                return pause();
            }).orElseGet(() -> pause());
        } catch (CjjClientException ex) {
            log.warn(String.format("用户%s借款补推信息异常", lendTransBo.getLendForm().getUid()), ex);
        } catch (Exception e) {
            log.warn(String.format("用户%s借款补推信息异常", lendTransBo.getLendForm().getUid()), e);
        }
        return pause();
    }
}
