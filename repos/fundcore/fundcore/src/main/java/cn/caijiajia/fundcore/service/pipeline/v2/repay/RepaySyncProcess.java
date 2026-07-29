package cn.caijiajia.fundcore.service.pipeline.v2.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepaySyncResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.IRepayService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * 还款数据推送资方process
 *
 * @Author chenzhe
 * @Date 2022-03-01 15:35
 * @Version 1.0
 **/
@Slf4j
@Service
public class RepaySyncProcess extends AutoNameProcess<RepayTransBo> {
    
    @Autowired
    private IRepayService repayService;
    
    
    @Autowired
    private StagePlanService stagePlanService;
    
    @Autowired
	protected TransLogService transLogService;


    /**
     * 还款数据推送资方处理
     *
     * @param processContext
     * @param repayTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
    	RepaySyncResult repaySyncResult = null;
        try {
        	List<StagePlan> stagePlans = stagePlanService.getStagePlans(repayTransBo.getOrderNo(), repayTransBo.getStageNoList());
        	repayTransBo.setStagePlans(stagePlans);
        	List<TransLog> transLogs = transLogService.getRepayTransLogsByStageOrderAndStatus(repayTransBo.getOrderNo(),Collections.min(repayTransBo.getStageNoList()));
        	if(transLogs.size()>0) {
        		return createPausedProcessResult("存在小于当前分期的数据未推送，业务流暂停");
        	}
        	repaySyncResult = repayService.repaySync(repayTransBo);
        	if(Objects.isNull(repaySyncResult) || StatusEnum.PROCESS.equals(repaySyncResult.getStatus())) {
        		return createPausedProcessResult("还款数据推送资方返回其他状态");
        	}
        } catch (Exception e) {
                log.warn(String.format("还款数据推送资方%s异常", repaySyncResult.getRetMsg()), e);
                return createPausedProcessResult("还款数据推送资方异常");
            }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
