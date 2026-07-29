package cn.caijiajia.fundcore.service.standard.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import com.google.common.base.Strings;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

import static cn.caijiajia.fundcore.constant.CommonConstant.SYN_AFTER_REPAY_NOTIFY_SUCCESS;
import static cn.caijiajia.pointcore.constans.TradeStatusEnum.SUCCESS;

/**
 * 还款信息流推送入账成功后异步操作
 *
 * @author liuchenglong
 * @date 2023/08/02/18:29
 */
@Slf4j
@Service
public class FundStandardSynAfterRepayNotifySuccessProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {

    @Autowired
    private CommonConfigs commonConfigs;

    @Autowired
    private BizFlowFactory bizFlowFactory;


    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        // 开启一个新的业务流，异步上送还款计划给资方
        String syncRepayPlanBizKey = Optional.ofNullable(commonConfigs.getSyncBizFlowKeyConfig())
                .map(entry -> entry.get(SYN_AFTER_REPAY_NOTIFY_SUCCESS))
                .orElse(null);
        if (Strings.isNullOrEmpty(syncRepayPlanBizKey)) {
            return createPausedProcessResult("还款信息流推送入账成功后异步操作业务流未配置");
        }

        String bizSerial = String.join("_", repayTransBo.getBizSerial(), repayTransBo.getBizSupport().name(), SUCCESS.name(), "SYNC");
        bizFlowFactory.createBizFlow(syncRepayPlanBizKey, bizSerial, processContext.getFacts(), repayTransBo);

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
