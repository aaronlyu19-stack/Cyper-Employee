package cn.caijiajia.fundcore.service.standard.creditportrait;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.service.fundcore.credit.ICreditApplyService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;

import static cn.caijiajia.fundcore.bo.config.CreditLimitConfig.HB_CREDIT_LIMIT_BY_RISK;

/**
 * 联合建模 征信准入取数
 *
 * @author zengxiaojie
 */
@Slf4j
@Service
public class FundStandardCreditPortraitFetchDataProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Resource(name = "commonCreditApplyService")
    private ICreditApplyService creditApplyService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        try {
            SparklingStrategyOutBo.DataFetchConfig creditDataFetch = lendTransBo.getSparklingStrategyOutBo().getCreditDataFetch();

            if (!CollectionUtils.isEmpty(creditDataFetch.getObtainDateExpressionBos())) {
                creditDataFetch.getObtainDateExpressionBos().removeIf(v -> v.getOutputKey().equals(HB_CREDIT_LIMIT_BY_RISK));
            }
            JSONObject dataJson = creditApplyService.obtainDataByStrategy(lendTransBo);
            if (dataJson == null) {
                log.warn("授信体系化取数失败,bizSerial={}", lendTransBo.getLendForm().getBizSerial());
                return createPausedProcessResult("授信体系化取数失败");
            }

            if (lendTransBo.getDataJson() != null) {
                lendTransBo.getDataJson().putAll(dataJson);
            } else {
                lendTransBo.setDataJson(dataJson);
            }

            if (lendTransBo.getLendProcess() == null) {
                lendTransBo.setLendProcess(new LendProcessParam());
            }
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("授信体系化取数失败,bizSerial={}", lendTransBo.getLendForm().getBizSerial(), e);
            return createPausedProcessResult("授信体系化取数失败");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
