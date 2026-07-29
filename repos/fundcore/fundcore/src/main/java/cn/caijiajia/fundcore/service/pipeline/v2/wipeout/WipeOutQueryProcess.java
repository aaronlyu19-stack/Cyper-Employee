package cn.caijiajia.fundcore.service.pipeline.v2.wipeout;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.WipeOutResult;
import cn.caijiajia.fundcore.bo.trans.IWipeOutTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.wipeout.IWipeOutService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 抹账查询Process
 *
 * @Author wangjingyuan
 * @Date 2019-09-19 19:34
 * @Version 1.0
 **/
@Slf4j
public class WipeOutQueryProcess extends AutoNameProcess<IWipeOutTransBo> {

    @Autowired
    private IWipeOutService wipeOutService;
    @Autowired
    private BfFlowService bfFlowService;
    @Autowired
    private StageOrderService stageOrderService;

    @Override
    protected ProcessResult doProcess(ProcessContext<IWipeOutTransBo> context, IWipeOutTransBo transBo) {

        try {
            WipeOutResult result = wipeOutService.query(transBo);
            if (result == null) {
                return pause("查询抹账结果为空，等待重试");
            }

            switch (result.getStatus()) {
                case SUCCESS:
                    transBo.setWipeOutResult(result);
                    context.addFact(DecisionInputConstant.FACT_WIPEOUT_SUCCESS, YesNoEnum.YES);
                    return next();
                case FAIL:
                    // 防止查询结果覆盖原始调用错误信息
                    WipeOutResult preResult;
                    if ((preResult = transBo.getWipeOutResult()) != null
                            && preResult.getStatus() == StatusEnum.FAIL) {
                        result.setRetCode(Strings.isNullOrEmpty(preResult.getRetCode()) ? result.getRetCode() : preResult.getRetCode());
                        result.setRetMsg(Strings.isNullOrEmpty(preResult.getRetMsg()) ? result.getRetMsg() : preResult.getRetMsg());
                    }
                    transBo.setWipeOutResult(result);
                    context.addFact(DecisionInputConstant.FACT_WIPEOUT_SUCCESS, YesNoEnum.NO);
                    // 判断是否已超过半小时，如果超过则重新执行下一步，否则继续查询
                    StageOrder order = stageOrderService.getStageOrderByStageOrderNo(transBo.getStageOrderNo());
                    if (bfFlowService.checkCurrentProcessExecuteTime(order.getBizSerial(), getName(), context.getFacts(), 30)) {
                        return next();
                    } else {
                        return pause("暂停等待下次查询并执行");
                    }
                case PROCESS:
                default:
                    String errMsg = new StringBuilder().append(DbKeyThreadlocalStore.getBankThreadLocal())
                            .append("查询提现结果未到终态，等待重试").toString();
                    log.warn(errMsg);
                    return pause(errMsg);
            }
        } catch (Exception e) {
            String errMsg = new StringBuilder().append(DbKeyThreadlocalStore.getBankThreadLocal())
                    .append("查询抹账结果异常")
                    .toString();
            log.warn(errMsg, e);
            return pause(errMsg);
        }
    }
}
