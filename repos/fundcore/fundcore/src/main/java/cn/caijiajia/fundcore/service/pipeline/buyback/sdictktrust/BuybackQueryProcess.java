package cn.caijiajia.fundcore.service.pipeline.buyback.sdictktrust;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.BuybackResult;
import cn.caijiajia.fundcore.bo.fundcorebo.BuybackBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.buyback.BuybackService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class BuybackQueryProcess extends AutoNameProcess<BuybackBo> {

    @Autowired
    private BuybackService buybackService;


    @Override
    protected ProcessResult doProcess(ProcessContext<BuybackBo> context, BuybackBo buybackBo) {

        try {
            BuybackResult buybackResult = buybackService.buybackQuery(buybackBo);
            buybackBo.setBuybackResult(buybackResult);

            if (StatusEnum.FAIL.equals(buybackResult.getStatus())) {
                context.addFact(DecisionInputConstant.FACT_BUYBACK_STATUS, StatusEnum.FAIL);
                return createSuccessProcessResult();
            } else if (StatusEnum.SUCCESS.equals(buybackResult.getStatus())) {
                context.addFact(DecisionInputConstant.FACT_BUYBACK_STATUS, StatusEnum.SUCCESS);
                return createSuccessProcessResult();
            } else {
                context.addFact(DecisionInputConstant.FACT_BUYBACK_STATUS, StatusEnum.PROCESS);
                return createPausedProcessResult("paused to query buyback");
            }
        } catch (Exception e) {
            log.warn("{}:回购查询异常,",buybackBo.getBank(),e);
            context.addFact(DecisionInputConstant.FACT_BUYBACK_STATUS, StatusEnum.PROCESS);
            return createPausedProcessResult("fail to query buyback:" + e.getMessage());
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
