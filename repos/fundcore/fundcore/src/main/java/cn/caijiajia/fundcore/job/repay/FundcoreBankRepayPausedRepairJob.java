package cn.caijiajia.fundcore.job.repay;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.job.repay.dto.FundcoreBankRepayPausedRepairDto;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.OrderManualHandlerService;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.schedulerplus.client.JobInfo;

import java.util.List;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.stream.Collectors;

/**
 * @author liuhai
 * @Date : 2023/10/11
 * 轻资产trans_log卡单超过2个小时的情况下,判断分期如果对资已结清，设置为失败
 */
@Slf4j
@JobInfo(jobName = "fundcoreBankRepayPausedRepairJob")
public class FundcoreBankRepayPausedRepairJob extends FundcoreJobExecutor {
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private BfFlowService bfFlowService;
    @Autowired
    private OrderManualHandlerService orderManualHandlerService;

    @Override
    protected void executeInternal(String externalData) {
        FundcoreBankRepayPausedRepairDto fundcoreBankRepayPausedRepairDto = JSONObject.toJavaObject(JSONObject.parseObject(externalData), FundcoreBankRepayPausedRepairDto.class);
        //查询卡单默认12小时以上的
        if (StringUtils.isNotEmpty(fundcoreBankRepayPausedRepairDto.getBank())) {
            try {
                DbKeyThreadlocalStore.setBankThreadLocal(fundcoreBankRepayPausedRepairDto.getBank());
                List<TransLog> transLogList = transLogService.getOverTimeRepayTransLog(fundcoreBankRepayPausedRepairDto.getBank(), fundcoreBankRepayPausedRepairDto.getHour());
                if (transLogList != null && transLogList.size() > 0) {
                    List<TransLog> transLogsListPayOff = transLogList.stream().filter(this::ifFundPayOff).collect(Collectors.toList());
                    log.info(fundcoreBankRepayPausedRepairDto.getBank() + "资方已结清但还款卡单的条数为: " + transLogsListPayOff.size());
                    if (!CollectionUtils.isEmpty(transLogsListPayOff)) {
                        transLogsListPayOff.forEach(e -> orderManualHandlerService.setRepayResultFailed(e.getBizSerial(), "已对资结清分期入账卡单设置失败"));
                    }
                }
            } catch (Exception e) {
                log.info("已结清还款卡单处理失败" + e.getMessage());
            } finally {
                DbKeyThreadlocalStore.clearBankThreadLocal();
            }
        }
    }


    Boolean ifFundPayOff(TransLog transLog) {
        try {
            List<StagePlan> stagePlanList = stagePlanService.listByStageScopeOrdered(transLog.getStageOrderNo(), transLog.getBeginStage(), transLog.getEndStage());
            return stagePlanList != null && stagePlanList.stream().allMatch(e -> StageOrderStatus.PAY_OFF.name().equals(e.getFundStatus()));
        } catch (Exception e) {
            return false;
        }
    }
}
