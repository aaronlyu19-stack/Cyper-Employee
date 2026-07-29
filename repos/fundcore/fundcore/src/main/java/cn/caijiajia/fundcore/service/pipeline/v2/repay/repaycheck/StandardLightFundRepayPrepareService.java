package cn.caijiajia.fundcore.service.pipeline.v2.repay.repaycheck;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.impl.AbstractBizFlowProcess;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 按照数禾标准对接的轻资产资金方还款数据准备
 *
 * @author wangyue
 */
@Slf4j
@Component
@SupportBank(value = BankEnum.PPDAIFUND, supportBanks = {BankEnum.WXQZC, BankEnum.SMYFUND, BankEnum.HBXJBANK, BankEnum.DUXIAOMAN, BankEnum.JDGOLDBAR,
        BankEnum.XISHANG, BankEnum.CREDITFLY, BankEnum.YQGFUND, BankEnum.SGFQ,BankEnum.ORANGEFUND,BankEnum.ORANGEFUNDJJFF})
public class StandardLightFundRepayPrepareService extends AbstractRepayPrepareService {
    @Resource
    private StagePlanService stagePlanService;

    @Override
    public ProcessResult repayCheck(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            log.info("还款检查repayTransBo=[{}]", JSON.toJSONString(repayTransBo));
            List<Integer> stageNoList = repayTransBo.getRepayReq().getStagePlans().stream().map(RepayReq.StagePlanBo::getStage).collect(Collectors.toList());
            List<StagePlan> stagePlans = stagePlanService.getStagePlans(repayTransBo.getOrderNo(), stageNoList);
            log.info("还款检查stageNoList=[{}] stagePlans=[{}]", JSON.toJSONString(stageNoList), JSON.toJSONString(stagePlans));

            if (MapUtils.isEmpty(repayTransBo.getDataJson())) {
                repayTransBo.setDataJson(new JSONObject());
            }
            boolean lightSettleRepay = stagePlanService.settleAdvance(stagePlans, repayTransBo.getBank());
            log.info("还款检查是否提前结清lightSettleRepay=[{}]", lightSettleRepay);
            if (Boolean.TRUE.equals(lightSettleRepay)) {
                repayTransBo.getDataJson().put("lightSettleRepay", Boolean.TRUE);
                return AbstractBizFlowProcess.createSuccessProcessResult();
            }
            boolean lightAdvanceRepay = stagePlanService.isRepayAdvance(stagePlans.get(0));
            log.info("还款检查是否为当前期次提前还款lightAdvanceRepay=[{}]", lightAdvanceRepay);
            if (Boolean.TRUE.equals(lightAdvanceRepay)) {
                repayTransBo.getDataJson().put("lightAdvanceRepay", Boolean.TRUE);
                return AbstractBizFlowProcess.createSuccessProcessResult();
            }
            boolean lightOverdueRepay = stagePlanService.isOverdue(stagePlans.get(0));
            log.info("还款检查是否为逾期还款lightOverdueRepay=[{}]", lightOverdueRepay);
            if (Boolean.TRUE.equals(lightOverdueRepay)) {
                repayTransBo.getDataJson().put("lightOverdueRepay", Boolean.TRUE);
                return AbstractBizFlowProcess.createSuccessProcessResult();
            }
            log.info("还款检查是当前还款日还款lightRepayDateRepay");
            repayTransBo.getDataJson().put("lightRepayDateRepay", Boolean.TRUE);
            return AbstractBizFlowProcess.createSuccessProcessResult();
        } catch (Exception ex) {
            log.warn("数禾标准对接的轻资产资金方还款数据准备发生异常", ex);
        }
        return AbstractBizFlowProcess.createPausedProcessResult("数禾标准对接的轻资产资金方还款数据准备发生异常，稍后重试");
    }

}
