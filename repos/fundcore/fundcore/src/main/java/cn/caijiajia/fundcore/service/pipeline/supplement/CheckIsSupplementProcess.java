package cn.caijiajia.fundcore.service.pipeline.supplement;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.CertValidLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CertValidLogService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_CHECK_IS_SUPPLEMENT;

/**
 * 检查是否需要补件
 */
@Slf4j
@Component
public class CheckIsSupplementProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private CertValidLogService certValidLogService;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        JSONObject dataJson = lendTransBo.getDataJson();
        String cardValidDateEnd = dataJson.getString("cardValidDateEnd");
        if (dataJson != null && dataJson.containsKey("suppleType")) {
            if (dataJson.getString("suppleType").equals("job")) {
                log.info("job 补件：{}", lendForm.getUid());
                certValidLogService.insertOrUpdateCertValidLog(lendForm.getUid(),buildCertVaild(lendForm,dataJson));
                context.addFact(FACT_CHECK_IS_SUPPLEMENT, YesNoEnum.YES);
                return next();
            }
        }
        CertValidLog certValidLog = certValidLogService.selectCertValidLogByUid(lendForm.getUid());
        if (certValidLog != null && !cardValidDateEnd.equals(certValidLog.getValid())) {
            context.addFact(FACT_CHECK_IS_SUPPLEMENT, YesNoEnum.YES);
            return next();
        }
        Map<String, Object> factMap=new HashMap<>();
        factMap.put(DecisionInputConstant.FACT_SUPPLEMENT_STATUS, StatusEnum.SUCCESS);
        factMap.put(FACT_CHECK_IS_SUPPLEMENT, YesNoEnum.NO);
        context.addFacts(factMap);
        return next();
    }

    private CertValidLog buildCertVaild(LendForm lendForm, JSONObject dataJson) {
        CertValidLog certValidLog=new CertValidLog();
        certValidLog.setResult(StatusEnum.INIT.toString());
        certValidLog.setValid(dataJson.getString("cardValidDateEnd"));
        certValidLog.setCertNo(dataJson.getString("idNo"));
        certValidLog.setChannel(lendForm.getBank());
        certValidLog.setRsv1(lendForm.getBizSerial());
        return certValidLog;
    }
}
