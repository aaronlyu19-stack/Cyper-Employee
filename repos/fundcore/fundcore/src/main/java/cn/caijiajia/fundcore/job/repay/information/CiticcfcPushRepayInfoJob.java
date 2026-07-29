package cn.caijiajia.fundcore.job.repay.information;

import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.support.BfFlowSupportService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.util.Strings;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;

import static cn.caijiajia.fundcore.constant.AssetIdConstant.AssetIdMap;
import static cn.caijiajia.fundcore.service.fundcore.repay.message.citiccfc.CiticcfcRepaySuccessMqService.NOTIFY_SUFFIX;

/**
 * 中信消金推送线下还款消息
 *
 * @Author wangjingyuan
 * @Date 2020/12/14 3:01 下午
 * @Version 1.0
 **/
@Slf4j
@JobInfo(jobName = "citiccfcPushRepayInfoJob")
public class CiticcfcPushRepayInfoJob extends FundcoreJobExecutor {

    @Autowired
    private StagePlanMapper stagePlanMapper;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private BfFlowSupportService bfFlowSupportService;

    /**
     * 中信消金推送线下还款业务流
     *
     * @param externalData
     */
    @Override
    protected void executeInternal(String externalData) {
        Date curDate = new DateTime().toDate();
        Date startDate = new DateTime().plusDays(-4).toDate();
        if (!Strings.isNullOrEmpty(externalData)) {
            curDate = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
            startDate = new DateTime(curDate.getTime()).plusDays(-4).toDate();
        }
        StagePlanExample example = new StagePlanExample();
        example.createCriteria().andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.name())
                .andRepayDateBetween(startDate, curDate)
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.name())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(example);
        for (StagePlan curStagePlan : stagePlans) {
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(curStagePlan.getStageOrderNo());
            if (!AssetIdMap.containsKey(order.getAssetId())) {
                continue;
            }
            String bizSerial = curStagePlan.getStageOrderNo() + "_" + curStagePlan.getStageNo() + NOTIFY_SUFFIX;
            TransLog transLog = transLogService.findTransLogByBizSerial(bizSerial);
            if (transLog != TransLogService.EMPTY) {
                log.warn("{}已创建，无需再次创建", bizSerial);
                continue;
            }
            RepaySuccessInfo repaySuccessInfo = new RepaySuccessInfo();
            repaySuccessInfo.setBank(BankEnum.CITICCFC);
            repaySuccessInfo.setOrderNo(order.getStageOrderNo());
            repaySuccessInfo.setRepayTime(new Date());
            repaySuccessInfo.setStageList(Lists.newArrayList(curStagePlan.getStageNo()));
            repaySuccessInfo.setUid(order.getUid());
            transLogService.createRepayTransLog(Lists.newArrayList(curStagePlan), repaySuccessInfo, NOTIFY_SUFFIX);
            bfFlowSupportService.createRepayBizFlowTask(repaySuccessInfo, Lists.newArrayList(curStagePlan), bizSerial);
        }
    }

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.CITICCFC.name());
        return externalData;
    }

}
