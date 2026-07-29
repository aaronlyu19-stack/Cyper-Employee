package cn.caijiajia.fundcore.service.pipeline.lend;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.PreLendCheckResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

/**
 * 借款推送补充资料信息
 */
@Slf4j
public class LendIdcardImageSuppleProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        QuotaHandleResult quotaHandleResult;
        try {
            LendForm lendForm = lendTransBo.getLendForm();
            JSONObject params = new JSONObject();
            params.put(GwParamKeyConstant.UID,lendForm.getUid());
            params.put(GwParamKeyConstant.DATA, lendTransBo.getDataJson());
            params.put(GwParamKeyConstant.LEND_FORM, lendTransBo.getLendForm());
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
            params.put(GwParamKeyConstant.APPLY_NO, creditInfo.getRsv1());
            params.put(GwParamKeyConstant.CREDIT_INFO, JSONObject.toJSONString(creditInfo));
            PreLendCheckResult preLendCheckResult = fundGatewayAdaptor.sendMsg(lendForm.getBank(), TransCodeEnum.PRE_LEND_CHECK, JSONObject.toJSONString(params), PreLendCheckResult.class);
            boolean isNeedOcr = false;
            if (preLendCheckResult != null && preLendCheckResult.getStatus() == StatusEnum.SUCCESS){
                String reason = preLendCheckResult.getRetMsg();
                //如果原因是9-身份证已过期,则需要补件
                if ("身份证已过期".equals(reason)){
                    isNeedOcr = true;
                }
            }
            if (!isNeedOcr){
                processContext.addFact(DecisionInputConstant.FACT_CHECK_FILE_UPLOAD_STATUS, StatusEnum.SUCCESS);
                return next();
            }
            JSONObject dataJson = new JSONObject();
            dataJson.put(GwParamKeyConstant.LEND_FORM, lendTransBo.getLendForm());
            dataJson.put(GwParamKeyConstant.APPLY_NO, lendTransBo.getLendProcess().getApplyNo());
            dataJson.put(GwParamKeyConstant.DATA, lendTransBo.getDataJson());
            dataJson.put(GwParamKeyConstant.CREDIT_INFO, creditInfo);
            quotaHandleResult = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), TransCodeEnum.UPLOAD_DATA,
                    JSONObject.toJSONString(dataJson), QuotaHandleResult.class);
            return Optional.ofNullable(quotaHandleResult).map(result -> {
                if (StatusEnum.SUCCESS == result.getStatus()) {
                    processContext.addFact(DecisionInputConstant.FACT_CHECK_FILE_UPLOAD_STATUS, StatusEnum.SUCCESS);
                    return next();
                } else if (StatusEnum.FAIL == result.getStatus()) {
                    processContext.addFact(DecisionInputConstant.FACT_CHECK_FILE_UPLOAD_STATUS, StatusEnum.FAIL);
                    lendTransBo.getLendProcess().setLendResult(result);
                    return next();
                }
                return pause();
            }).orElseGet(() -> pause());
        } catch (CjjClientException ex) {
            log.warn(String.format("用户%s增验补件信息异常", lendTransBo.getLendForm().getUid()), ex);
        } catch (Exception e) {
            log.warn(String.format("用户%s增验补件信息异常", lendTransBo.getLendForm().getUid()), e);
        }
        return pause();
    }
}
