package cn.caijiajia.fundcore.service.standard.repay.multiple_orders;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayListTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.repay.result.impl.CommonRepayResultService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;


/**
 * @author huchen
 */
@Slf4j
@Service
public class FundStandardRepayListSuccessProcess extends AbstractStandardBizFlowProcess<RepayListTransBo> {

    @Autowired
    private CommonRepayResultService repayResultService;

    private static final String PARTNER_BANK_HANDLE_FAIL = "还款资方结果处理失败";

    private static final String BS_KEY = "PF-fundaccount-fundcore_standard_repay_list_syn_plan";

    private static final String SUFFIX = "-sync_repay_plan";

    @Autowired
    private BizFlowFactory bizFlowFactory;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayListTransBo> processContext, RepayListTransBo repayListTransBo) {
        try {
            RepayResult successResult = repayListTransBo.getRepayResult();
            String repayAdvance = RepayCheckEnum.REPAY_ADVANCE.toString();
            if (successResult == null) {
                log.warn("还款成功结果为空,bizSerial={}", repayListTransBo.getBizSerial());
                return createPausedProcessResult("还款成功结果为空");
            }

            repayListTransBo.getRepayTransBoList().forEach(repayTransBo -> {
                repayTransBo.setRepayResult(successResult);
                if (StatusEnum.SUCCESS.equals(repayResultService.fundStandardHandleFundSuccess(successResult, repayTransBo))) {
                    // 纪录还款日志
                    repayResultService.recordRepayListLog(processContext, repayTransBo);
                }
            });
            boolean existRepayAdvance = repayListTransBo.getRepayTransBoList().stream().anyMatch(repayTransBo -> {
                Map<String, Integer> resultMap = repayTransBo.getResultMap();
                return resultMap.containsKey(repayAdvance)
                        && resultMap.get(repayAdvance) == 1;
            });
            // 存在提前还当期 则异步创建业务流同步资方还款计划
            if (existRepayAdvance) {
                String bizSerial = repayListTransBo.getBizSerial() + SUFFIX;
                bizFlowFactory.createBizFlow(BS_KEY, bizSerial, Maps.newHashMap(), repayListTransBo);
            }
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn(PARTNER_BANK_HANDLE_FAIL, e);
        }
        return createPausedProcessResult(PARTNER_BANK_HANDLE_FAIL);
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
