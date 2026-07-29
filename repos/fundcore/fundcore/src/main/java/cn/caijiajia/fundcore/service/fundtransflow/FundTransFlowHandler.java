package cn.caijiajia.fundcore.service.fundtransflow;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.FundTransFlowContext;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransFLowStatusEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * @desc ：流程监控 执行器
 * @auth ：majc
 * @date ：2024/1/29
 **/
@Slf4j
@Component
public class FundTransFlowHandler {

    @Autowired
    private List<IFundTransFlowProcessor> fundTransFlowStatusProcessorList;
    @Autowired
    private FlowMonitorSwitcher flowMonitorSwitcher;

    public boolean switchOn(ProcessContext context) {
        try {
            return flowMonitorSwitcher.isFlowMonitorSwitch(DbKeyThreadlocalStore.getBankThreadLocal(), context.getBizKey(), context.getBizSerial());
        } catch (Exception e) {
            log.warn("资金交易记录异常:{},{}", context != null ? context.getBizSerial() : "", e);
            return false;
        }
    }


    public Optional<ProcessResult> actionBefore(FundTransFlowContext context) {
        try {
            if (context == null) {
                return Optional.empty();
            }
            FundTransFLowStatusEnum flowStatus = context.getFlowStatus();
            IFundTransFlowProcessor flowStatusProcessor = getFlowStatusProcessor(flowStatus);
            return Optional.ofNullable(flowStatusProcessor.processBefore(context));

        } catch (Exception e) {
            log.warn("资金交易记录异常:{},{}", context != null ? context.getBizSerial() : "", e);
        }
        return Optional.empty();
    }


    public void actionAfter(FundTransFlowContext context) {
        try {
            if (context == null) {
                return;
            }
            getFlowStatusProcessor(context.getFlowStatus()).processAfter(context);

        } catch (Exception e) {
            log.warn("资金交易记录异常:{},{}", context != null ? context.getBizSerial() : "", e);
        }
    }

    public IFundTransFlowProcessor getFlowStatusProcessor(FundTransFLowStatusEnum fundTransFLowStatusEnum) {
        return fundTransFlowStatusProcessorList.stream().filter(v -> v.fundTransFlowStatus() == fundTransFLowStatusEnum)
                .findFirst().orElseThrow(() -> new RuntimeException("状态执行器未获取到"));

    }

}
