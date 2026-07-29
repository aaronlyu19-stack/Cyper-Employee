package cn.caijiajia.fundcore.service.pipeline.lend.jsbank;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * 江苏银行前置校验必填信息
 *
 * @author huchen
 * @date 2025/04/08
 */
@Slf4j
@Service
public class FundStandardOutJSBANKCheckLendInfoProcess extends AutoNameProcess<LendTransBo> {

    private static final String ERROR_MESSAGE = "江苏银行必填参数校验不通过";
    private static final String EF_ADDRESS_ILLEGAL = "江苏银行有效地址为空！";
    private static final String COMUSETYPE_ILLEGAL = "江苏银行贷款用途为空！";

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        if (checkFiledIllegal(lendTransBo)) {
            context.addFact(DecisionInputConstant.FUNDSTANDARD_LEND_PERSONALIZED_STATUS, StatusEnum.FAIL);
            context.addFact(DecisionInputConstant.FACT_LEND_STATUS, StatusEnum.FAIL);
            QuotaHandleResult result = QuotaHandleResult.builder()
                    .status(StatusEnum.FAIL)
                    .retMsg(ERROR_MESSAGE)
                    .build();
            lendTransBo.getLendProcess().setLendResult(result);
        }
        return createSuccessProcessResult();
    }

    /**
     * 校验字段是否合法
     *
     * @param lendTransBo lendTransBo
     * @return boolean
     */
    private boolean checkFiledIllegal(LendTransBo lendTransBo) {
        JSONObject dataJson = lendTransBo.getDataJson();
        LendForm lendForm = lendTransBo.getLendForm();
        if (dataJson == null || lendForm == null) {
            return true;
        }
        // 校验有效地址
        if (StringUtils.isBlank(dataJson.getString("province"))
                || StringUtils.isBlank(dataJson.getString("city"))) {
            log.warn(EF_ADDRESS_ILLEGAL);
            return true;
        }
        // 贷款用途
        if (StringUtils.isBlank(lendForm.getComUseType())) {
            log.warn(COMUSETYPE_ILLEGAL);
            return true;
        }
        return false;
    }
}

