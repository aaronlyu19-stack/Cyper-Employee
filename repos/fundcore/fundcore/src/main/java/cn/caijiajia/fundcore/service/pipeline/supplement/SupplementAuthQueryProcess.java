package cn.caijiajia.fundcore.service.pipeline.supplement;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.CommonRespCode;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CertValidLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.CertValidLogService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * 补件认证查询
 */
@Slf4j
@Component
public class SupplementAuthQueryProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private BfFlowService bfFlowService;
    @Autowired
    private Configs configs;
    @Autowired
    private CertValidLogService certValidLogService;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        // 支持的银行
        String bankSupport = lendForm.getBank();
        // 用户ID
        String uid = lendForm.getUid();
        // 订单号
        String orderNo = lendForm.getStageOrderNo();
        String applyNo = lendTransBo.getDataJson().getString("retryRealNameNo");
        String cardValidDateEnd = lendTransBo.getDataJson().getString("cardValidDateEnd");
        //减轻资方系统压力，给他们一点反应时间，先等待两分钟
        if (!bfFlowService.checkCurrentProcessExecuteTime(context.getBizSerial(), getName(), context.getFacts(), 2)) {
            return createPausedProcessResult("等待一会再查询补件结果");
        }

        boolean isOverTimeLimit = bfFlowService.checkCurrentProcessExecuteTime(context.getBizSerial(), getName(), context.getFacts(), null);
        // 超过两个小时，该流程置为失败
        if (configs.getQueryTimeOutConfig().containsKey(lendForm.getBank()) && isOverTimeLimit) {
            CreditApplyResult creditResult = Optional.ofNullable(lendTransBo.getLendProcess().getCreditResult()).orElse(new CreditApplyResult());
            creditResult.setStatus(StatusEnum.FAIL);
            creditResult.setRetCode(String.valueOf(CommonRespCode.FLOW_ERROR.getCode()));
            creditResult.setRetMsg("补件认证超2小时失败！");
            lendTransBo.getLendProcess().setCreditResult(creditResult);
        }

        if (lendTransBo.getLendProcess().getCreditResult() != null && lendTransBo.getLendProcess().getCreditResult().getStatus() == StatusEnum.FAIL) {
            log.info("补件认证查询开始，认证请求返回失败：{}", lendTransBo.getLendProcess().getCreditResult());
            certValidLogService.updateCertValidLog(lendForm.getUid(), buildCertValid(lendTransBo.getLendProcess().getCreditResult(),applyNo,cardValidDateEnd));
            // 补件失败则放款结果为失败
            QuotaHandleResult quotaHandleResult = QuotaHandleResult.builder()
                    .status(StatusEnum.FAIL).orderNo(orderNo)
                    .retCode(lendTransBo.getLendProcess().getCreditResult().getRetCode())
                    .retMsg(lendTransBo.getLendProcess().getCreditResult().getRetMsg())
                    .build();
            lendTransBo.getLendProcess().setLendResult(quotaHandleResult);
            context.addFact(DecisionInputConstant.FACT_SUPPLEMENT_STATUS, StatusEnum.FAIL);
            return next();
        }
        CreditApplyResult result;

        try {
            JSONObject dataJson = new JSONObject();
            dataJson.put(GwParamKeyConstant.BANK, bankSupport);
            dataJson.put(GwParamKeyConstant.CHANNEL, configs.getChannel().get(bankSupport));
            dataJson.put(GwParamKeyConstant.MERCHANT_NO, configs.getBankMerchantNoConfig().get(bankSupport));
            dataJson.put(GwParamKeyConstant.LEND_PROCESS_PARAM, lendTransBo.getLendProcess());
            dataJson.put(GwParamKeyConstant.APPLY_NO, applyNo);
            // 通过网关进行授信申请
            result = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), TransCodeEnum.SUPPLE_AUTH_QUERY,
                    JSONObject.toJSONString(dataJson), CreditApplyResult.class);
            if (result == null) {
                return pause();
            }

            if (result.getStatus() == StatusEnum.SUCCESS
                    || result.getStatus() == StatusEnum.FAIL) {
                // 将授信结果存储到上下文中
                lendTransBo.getLendProcess().setCreditResult(result);
                if(result.getStatus() == StatusEnum.FAIL){
                    // 补件失败则放款结果为失败
                    QuotaHandleResult quotaHandleResult = QuotaHandleResult.builder()
                            .status(StatusEnum.FAIL).orderNo(orderNo)
                            .retCode(result.getRetCode())
                            .retMsg(!Strings.isNullOrEmpty(result.getReason()) ? result.getReason() : result.getRetMsg())
                            .build();
                    lendTransBo.getLendProcess().setLendResult(quotaHandleResult);
                }
                // 设置输入项，进入成功或失败路线
                context.addFact(DecisionInputConstant.FACT_SUPPLEMENT_STATUS, result.getStatus());
                certValidLogService.updateCertValidLog(lendForm.getUid(), buildCertValid(result, applyNo,cardValidDateEnd));
                return next();
            }

        } catch (CjjClientException ex) {
            log.warn(String.format("用户%s的放款订单%s补单查询异常", uid, orderNo), ex);
            return pause();
        } catch (Exception e) {
            log.warn(String.format("用户%s的放款订单%s补单查询异常", uid, orderNo), e);
            return pause();
        }
        return pause();
    }

    private CertValidLog buildCertValid(CreditApplyResult result, String applyNo,String valid) {
        CertValidLog certValidLog = new CertValidLog();
        certValidLog.setResult(result.getStatus().toString());
        certValidLog.setMessage(result.getRetMsg());
        certValidLog.setRsv3(applyNo);
        if(result.getStatus() == StatusEnum.SUCCESS) {
            certValidLog.setValid(valid);
        }
        return certValidLog;
    }
}
