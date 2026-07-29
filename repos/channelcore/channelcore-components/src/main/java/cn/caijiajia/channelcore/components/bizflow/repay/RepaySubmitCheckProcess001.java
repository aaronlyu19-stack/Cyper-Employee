package cn.caijiajia.channelcore.components.bizflow.repay;


import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.components.bizflow.BaseProcess;
import cn.caijiajia.channelcore.components.domain.ChannelConfigBo;
import cn.caijiajia.channelcore.components.domain.repay.RepayApplyBo;
import cn.caijiajia.channelcore.components.domain.repay.RepayApplyContext;
import cn.caijiajia.channelcore.components.service.config.ConfigIntegrationService;
import cn.caijiajia.channelcore.components.service.repay.RepayCheckService;
import cn.caijiajia.channelcore.components.service.repay.RepayDbService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 功能描述：还款-还款业务校验
 */
@Service
@Slf4j
public class RepaySubmitCheckProcess001 extends BaseProcess<RepayApplyContext> {

    @Autowired
    private RepayCheckService repayCheckService;

    @Autowired
    private RepayDbService repayDbService;
    @Resource
    private ConfigIntegrationService configIntegrationService;
    @Override
    public String getName() {
        return "还款-提交检查";
    }

    @Override
    public ProcessResult process(ProcessContext<RepayApplyContext> processContext, RepayApplyContext repayApplyContext) {
        RepayApplyBo repayApplyBo = repayApplyContext.getRepayApplyBo();
        ChannelConfigBo channelConfigBo = configIntegrationService.getChannelConfigBo(repayApplyBo.getChannel());
        repayApplyContext.setConfigBo(channelConfigBo);
        repayCheckService.repaySubmit(repayApplyBo);

        return createSuccessProcessResult();
    }

}
