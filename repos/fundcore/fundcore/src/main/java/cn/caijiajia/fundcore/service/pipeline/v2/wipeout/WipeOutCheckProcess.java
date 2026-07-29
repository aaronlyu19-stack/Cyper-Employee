package cn.caijiajia.fundcore.service.pipeline.v2.wipeout;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.trans.IWipeOutTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.wipeout.IWipeOutService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 抹账校验Process
 *
 * @Author wangjingyuan
 * @Date 2019-09-20 14:30
 * @Version 1.0
 **/
@Slf4j
public class WipeOutCheckProcess extends AutoNameProcess<IWipeOutTransBo> {

    @Autowired
    private IWipeOutService wipeOutService;

    @Override
    protected ProcessResult doProcess(ProcessContext<IWipeOutTransBo> context, IWipeOutTransBo transBo) {
        try {
            String bank = transBo.getBank();
            String orderNo = transBo.getStageOrderNo();
            // 判断是否满足抹账条件
            if (wipeOutService.canWipeOut(bank, orderNo)) {
                context.addFact(DecisionInputConstant.FACT_CAN_WIPEOUT, YesNoEnum.YES);
            } else {
                context.addFact(DecisionInputConstant.FACT_CAN_WIPEOUT, YesNoEnum.NO);
            }
            return next();
        } catch (Exception e) {
            String errMsg = new StringBuilder().append(DbKeyThreadlocalStore.getBankThreadLocal())
                    .append("是否抹账判断异常，等待重试")
                    .toString();
            log.warn(errMsg, e);
            return pause(errMsg);
        }
    }
}
