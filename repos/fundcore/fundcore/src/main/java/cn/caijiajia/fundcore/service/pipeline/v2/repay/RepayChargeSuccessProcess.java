package cn.caijiajia.fundcore.service.pipeline.v2.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.service.fundcore.common.factory.OperatorDataBaseFactory;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 还款入账入口-资方
 */
@Slf4j
@Service
public class RepayChargeSuccessProcess extends AutoNameProcess<RepayTransBo> {
    @Autowired
    private OperatorDataBaseFactory operatorDataBaseFactory;

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> context, RepayTransBo repayTransBo) {
        try {
            RepayResult successResult = repayTransBo.getRepayResult();
            if (successResult == null) {
                log.warn("还款入账成功结果为空");
                return createPausedProcessResult("请求参数为空");
            }

            // 执行入账资方结果处理
            operatorDataBaseFactory.findConcreteService(repayTransBo.getBank()).doAfterRepayChargeSuccess(context);
        } catch (Exception e) {
            log.warn("还款入账结果处理失败", e);
            return createPausedProcessResult("还款资方结果处理失败");
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
