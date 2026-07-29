package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.domain.LoanIncomeInfoLog;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.LoanIncomeInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.syxj.SyxjIncomeNotifyService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@JobInfo(jobName = "syxjRepayIncomFixJob")
public class SyxjRepayIncomFixJob extends FundcoreJobExecutor {
    @Autowired
    private SyxjIncomeNotifyService syxjIncomeNotifyService;
    @Autowired
    private LoanIncomeInfoService loanIncomeInfoServicel;

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;

    @Override
    protected void executeInternal(String externalData) {
        if (StringUtils.isNotBlank(externalData)) {
            List<String> bizSeirals = new ArrayList<String>();
            if (externalData.contains(",")) {
                String[] params = externalData.split(",");
                for (int i = 0; i < params.length; i++) {
                    bizSeirals.add(params[i]);
                }
            } else {
                bizSeirals.add(externalData);
            }

            for (String bizSerial : bizSeirals) {
                log.info("SyxjRepayIncomFixJob bizSerial:{}", bizSerial);
                LoanIncomeInfoLog incomeInfoLog = loanIncomeInfoServicel.queryIncomeInfoByBizSerial(bizSerial);
                if (incomeInfoLog != null) {
                    StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(incomeInfoLog.getStageOrderNo());
                    IncomeNotify incomeNotify = IncomeNotify.builder()
                            .bizSerial(bizSerial)
                            .bank(incomeInfoLog.getBank())
                            .stageOrderNo(incomeInfoLog.getStageOrderNo())
                            .uid(stageOrder.getUid())
                            .bankAmount(incomeInfoLog.getAmount())
                            .deductChannel(incomeInfoLog.getDeductChannel())
                            .repaymentDate(incomeInfoLog.getCreatedAt())
                            .cardNo(stageOrder.getLendCardNo())
                            .cardBank("")
                            .ext(getExt(incomeInfoLog.getBank()))
                            .notifyPlans(buildPlans(incomeInfoLog))
                            .build();
                    log.info("SyxjRepayIncomFixJob incomeNotify:{}", JSONObject.toJSONString(incomeNotify));
                    syxjIncomeNotifyService.runProcess(incomeNotify);
                }
            }
        }
    }

    private List<IncomeNotify.NotifyPlan> buildPlans(LoanIncomeInfoLog incomeInfoLog) {
        StagePlan stagePlan = stagePlanService.getStagePlan(incomeInfoLog.getStageOrderNo(), incomeInfoLog.getStage());
        List<IncomeNotify.NotifyPlan> notifyPlans = new ArrayList<>();
        IncomeNotify.NotifyPlan notifyPlan = IncomeNotify.NotifyPlan.builder()
                .stageOrderNo(incomeInfoLog.getStageOrderNo())
                .stageNo(incomeInfoLog.getStage())
                .status(StagePlanStatusEnum.PAY_OFF.toString())
                .totalAmount(incomeInfoLog.getAmount())
                .realRepayAmount(incomeInfoLog.getAmount())
                .repayDate(incomeInfoLog.getCreatedAt())
                .fee(stagePlan.getInterest())
                .principle(stagePlan.getPrincipal())
                .build();
        notifyPlans.add(notifyPlan);
        return notifyPlans;
    }

    private String getExt(String bank) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("channel", bank);
        jsonObject.put("online", false);
        return jsonObject.toJSONString();
    }

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.SYXJ.name());
        return externalData;
    }
}
