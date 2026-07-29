package cn.caijiajia.fundcore.service.pipeline.v2.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayCheckServiceV2;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.RepayCheckHandlerFactory;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Created by zhanghao on 2019/6/13.
 */
@Slf4j
@Component
public class RepayCheckV2Process extends AutoNameProcess<RepayTransBo> {

    @Autowired
    private IRepayCheckServiceV2 repayCheckService;
    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private Configs configs;

    @Autowired
    private RepayCheckHandlerFactory repayCheckHandlerFactory;


    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            if (configs.getCheckBankList().contains(repayTransBo.getBank())) {
                TransLog transLog = transLogService.selectTransLogByBizSerial(repayTransBo.getBizSerial());
                TransLog transLogUnknown = transLogService.getTransLog(repayTransBo.getUid(), TransType.REPAY.name(), StatusEnum.UNKNOWN.name());
                if (!transLogUnknown.getStageOrderNo().equals(repayTransBo.getOrderNo())) {
                    if (transLog.getCreatedAt().getTime() + configs.getDelayTime() < System.currentTimeMillis()) {
                        throw new Exception("资方正在处理上一笔还款");
                    } else {
                        log.warn("资方正在处理上一笔还款 bizSerial:{}", repayTransBo.getBizSerial());
                        return createPausedProcessResult("资方正在处理上一笔还款");
                    }
                }
            }
            Map<String, Integer> checkResult = repayCheckHandlerFactory.handlerRepayCheck(repayTransBo);
            // 不在灰度内，走之前的流程
            if (checkResult == null) {
                checkResult = repayCheckService.check(repayTransBo.getBank(), repayTransBo.getRepayReq().getStagePlans());
            }
            repayTransBo.setResultMap(checkResult);
            log.info("RepayCheckV2Process:bizSerial:{}, checkResult:{}", repayTransBo.getBizSerial(), JSON.toJSONString(checkResult));

            repayTransBo.getRepayReq().setOrderNo(repayTransBo.getRepayReq().getStagePlans().get(0).getStageOrderNo());
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(repayTransBo.getOrderNo());
            repayTransBo.setAssetId(order.getAssetId());

            processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.SUCCESS);
            for (String key : checkResult.keySet()) {
                processContext.addFact(key, checkResult.get(key));
            }
        } catch (CjjClientException e) {
            log.warn("还款校验不通过", e);
            if (ErrorResponse.PROJECT_ALREADY_END_ERROR_CODE == e.getCode()) {
                buildRepayEndContext(e,repayTransBo,processContext);
            } else {
                buildRepayFailContext(e, repayTransBo, processContext);
            }

        } catch (Exception e) {
            log.warn("还款校验不通过", e);
            buildRepayFailContext(e, repayTransBo, processContext);
        }
        return createSuccessProcessResult();
    }

    private void buildRepayEndContext(Exception e, RepayTransBo repayTransBo, ProcessContext<RepayTransBo> processContext) {
        RepayResult result = RepayResult.builder().status(StatusEnum.SUCCESS)
                .retMsg( e.getMessage())
                .build();
        repayTransBo.setRepayResult(result);
        processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
        processContext.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.FAIL);
    }

    private void buildRepayFailContext(Exception e,RepayTransBo repayTransBo,ProcessContext<RepayTransBo> processContext) {
        RepayResult result = RepayResult.builder().status(StatusEnum.FAIL)
                .retMsg("还款校验不通过:" + e.getMessage())
                .build();
        repayTransBo.setRepayResult(result);
        processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
        processContext.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.FAIL);
    }


    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
