package cn.caijiajia.fundcore.service.standard.lend;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

/**
 * payment放款校验
 *
 * @author zengxiaojie
 */
@Slf4j
@Service
public class FundStandardPaymentLendCheckProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private Configs configs;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        Map<String, JSONObject> feeRateLimitMap = configs.getFocusLoanLendAnnualFeeRateLimitMap();
        LendForm lendForm = lendTransBo.getLendForm();
        if (MapUtils.isNotEmpty(feeRateLimitMap) && MapUtils.isNotEmpty(feeRateLimitMap.get(lendForm.getBank()))) {
            JSONObject limitMap = feeRateLimitMap.get(lendForm.getBank());
            String feeRate = (String) limitMap.get(lendForm.getAssetId());
            if (StringUtils.isNotBlank(feeRate) && lendForm.getAnnualFeeRate().compareTo(new BigDecimal(feeRate)) > 0) {
                log.warn("{}小贷当前放款利率{}大于该资金包配置利率上限{}放款失败！", lendForm.getBizSerial(), lendForm.getAnnualFeeRate(), feeRate);
                return createSuccessProcessResult();
            }
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
