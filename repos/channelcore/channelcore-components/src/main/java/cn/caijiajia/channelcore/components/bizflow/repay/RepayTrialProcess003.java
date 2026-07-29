package cn.caijiajia.channelcore.components.bizflow.repay;


import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.components.bizflow.BaseProcess;
import cn.caijiajia.channelcore.components.domain.repay.RepayApplyBo;
import cn.caijiajia.channelcore.components.domain.repay.RepayApplyContext;
import cn.caijiajia.channelcore.components.domain.repay.RepayTrialBo;
import cn.caijiajia.channelcore.components.service.repay.RepayCheckService;
import cn.caijiajia.channelcore.components.service.repay.RepayDbService;
import cn.caijiajia.channelcore.components.service.repay.RepayService;
import cn.caijiajia.channelcore.components.service.repay.RepayTrialBoConvert;
import cn.caijiajia.channelcore.constants.enums.Indicator;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * 功能描述：还款-还款试算
 * 异常处理策略：重试
 */
@Service
@Slf4j
public class RepayTrialProcess003 extends BaseProcess<RepayApplyContext> {

    @Autowired
    private RepayService repayService;

    @Autowired
    private RepayCheckService repayCheckService;

    @Autowired
    private RepayDbService repayDbService;

    @Autowired
    private RepayTrialBoConvert repayTrialBoConvert;

    @Override
    public String getName() {
        return "还款-还款试算";
    }

    @Override
    public ProcessResult process(ProcessContext<RepayApplyContext> processContext, RepayApplyContext repayApplyContext) {

        // 试算bo 初始化
        RepayApplyBo repayApplyBo = repayApplyContext.getRepayApplyBo();
        if (Indicator.Y.equals(repayApplyBo.getRepaySync())) {
            log.info("还款同步，不执行试算");
            return createSuccessProcessResult();
        }

        RepayTrialBo repayTrialBo = repayTrialBoConvert.bo2RepayTrialBo(repayApplyBo);
        repayTrialBo.setBizSerial(UUID.randomUUID().toString());
        repayApplyContext.fullParamRepayTrialBo(repayTrialBo);

        // 还款试算
        repayService.repayTrial(repayTrialBo);
        // 刷新还款总金额
        repayApplyBo.refreshRepayTotalAmount(repayTrialBo.getRepayTotalAmount());

        // 还款试算结果校验
        repayCheckService.repayTrialResult(repayApplyContext.getRepayApplyBo(), repayTrialBo);
        return createSuccessProcessResult();
    }

    @Override
    protected void handCjjServerExceptionBizStatus(RepayApplyContext bizData, CjjServerException exception) {
        RepayApplyBo repayApplyBo = bizData.getRepayApplyBo();
        repayApplyBo.setErrorEnum(ChannelBusinessErrorEnum.instance(exception.getCode()));
        repayApplyBo.setErrorMessage(exception.getMessage());
        repayDbService.repaySubmitFailed(repayApplyBo);
    }
}
