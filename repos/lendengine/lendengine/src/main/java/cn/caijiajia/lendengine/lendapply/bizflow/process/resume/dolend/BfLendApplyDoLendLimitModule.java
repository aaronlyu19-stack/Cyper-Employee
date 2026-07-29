package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.dolend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.service.lend.ILimitService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Random;

/**
 * 放款前限流处理
 * 
 * @author 付晓飞
 * @date 2025/8/25 16:34
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_DO_LEND_LIMIT)
public class BfLendApplyDoLendLimitModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private ILimitService limitService;

    @Autowired
    private Configs configs;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        boolean flag = limitService.saveOrUpdateRateLimiterAndAcquire(lendApplyBo);
        Random random = new Random();
        int i = 0;
        while (!flag && i++ < configs.getLendLimitTokenRetryTimes()) {
            // 随机休眠 0 到 3000 毫秒
            int sleepTime = random.nextInt(3000);
            try {
                Thread.sleep(sleepTime);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.info("", e);
            }
            flag = limitService.saveOrUpdateRateLimiterAndAcquire(lendApplyBo);

        }
        if (!flag) {
            return createPausedProcessResult("放款限流new");
        }
        return createSuccessProcessResult();
    }
}
