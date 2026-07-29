package cn.caijiajia.fundcore.service.pipeline.v2.settlement;

import cn.caijiajia.accountsettlement.common.bo.msg.SpecialSettlementNoticeMsg;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.trans.ISettlementTransBo;
import cn.caijiajia.fundcore.infrustracture.mq.producer.SettlementProducer;
import cn.caijiajia.fundcore.service.fundcore.settlement.SettlementService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 提前结清通知Process
 *
 * @Author wangjingyuan
 * @Date 2019-09-26 14:15
 * @Version 1.0
 **/
@Slf4j
public class SettlementNotifyProcess extends AutoNameProcess<ISettlementTransBo> {

    @Autowired
    private SettlementProducer settlementProducer;
    @Autowired
    private SettlementService settlementService;

    @Override
    protected ProcessResult doProcess(ProcessContext<ISettlementTransBo> context, ISettlementTransBo transBo) {
        try {
            SpecialSettlementNoticeMsg specialSettlementNoticeMsg = settlementService.encapsulate(transBo);
            boolean isSuccess = settlementProducer.sendSettlementMessage(specialSettlementNoticeMsg);
            if (isSuccess) {
                return next();
            }
            return pause();
        } catch (Exception e) {
            return pause();
        }
    }

}
