package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.domain.RepayDetailLogWithBLOBs;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.fmbank.FmbankFixDataService;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.FundStrandIncomeNotifyPushService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Slf4j
@JobInfo(jobName = "fmbankRepayIncomFixJob")
public class FmbankRepayIncomFixJob extends FundcoreJobExecutor {
    @Autowired
    private FundStrandIncomeNotifyPushService fundStrandIncomeNotifyPushService;
    @Autowired
    private RepayDetailLogService repayDetailLogService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private FmbankFixDataService fmbankFixDataService;

    @Override
    protected void executeInternal(String externalData) {
        log.info("富民线下部分还款重推参数：externalData：{}", externalData);
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.FMBANK.name());
        if(externalData.contains(",")){
            String[] params = externalData.split(",");
            Date beginDate = DateUtils.stringToDate(params[0], DateStyle.YYYYMMDD);
            Date endDate = DateUtils.stringToDate(params[1], DateStyle.YYYYMMDD);
            while (beginDate.compareTo(endDate) <= 0) {
                fmbankFixDataService.execute(beginDate);
                beginDate = new DateTime(beginDate).plusDays(1).toDate();
            }
        }
        if (externalData.contains("#")) {
            String[] params = externalData.split("#");
            for (String param : params) {
                if (param.contains("|")) {
                    String[] orderInfos = param.split("\\|");
                    String orderNo = orderInfos[0];
                    String stageNo = orderInfos[1];
                    String reqBizSerial = orderInfos[2];
                    if (StringUtils.isNotBlank(orderNo) && StringUtils.isNotBlank(stageNo)) {
                        List<RepayDetailLogWithBLOBs> repayDetailLogWithBLOBs = repayDetailLogService.queryRepayDetailsWithBLOBS(orderNo, Lists.newArrayList(Integer.valueOf(stageNo)));
                        if (CollectionUtils.isNotEmpty(repayDetailLogWithBLOBs)) {
                            IncomeNotify incomeNotify = buildNotify(repayDetailLogWithBLOBs, reqBizSerial);
                            log.info("富民线下部分还款incomeNotify:{}", JSONObject.toJSONString(incomeNotify));
                            if (incomeNotify != null) {
                                fundStrandIncomeNotifyPushService.pushIncomeNotify(incomeNotify, false);
                            }
                        }
                    }
                }
            }
        }
    }

    private IncomeNotify buildNotify(List<RepayDetailLogWithBLOBs> repayDetailLogWithBLOBs, String reqBizSerial) {
        Integer totalAmount = 0;
        //分期实还总金额
        Integer realRepayAmount = 0;
        //分期剩余应还金额
        Integer leftAmount = 0;
        //分期应还本金
        Integer principle = 0;
        //分期应还利息
        Integer fee = 0;
        //分期应还保费
        Integer warrantyFee = 0;
        //分期应还罚息
        Integer interest = 0;
        //分期应还滞纳金
        Integer lateFee = 0;
        //还款服务费
        Integer merchantFee = 0;
        //还款提前结清手续费
        Integer prepaymentFee = 0;
        RepayDetailLogWithBLOBs repayDetailLogBo = repayDetailLogWithBLOBs.get(repayDetailLogWithBLOBs.size() - 1);
        TransLog transLog = transLogService.findTransLogByBizSerial(reqBizSerial);
        IncomeNotify.NotifyPlan notifyPlan = JSONObject.parseObject(repayDetailLogBo.getRsvTxt1(), IncomeNotify.NotifyPlan.class);

        for (RepayDetailLogWithBLOBs repayDetail : repayDetailLogWithBLOBs) {
            totalAmount += repayDetail.getRepayAmount();
            realRepayAmount += repayDetail.getRealRepayAmount();
            principle += repayDetail.getPrinciple();
            fee += repayDetail.getFee();
            warrantyFee += repayDetail.getWarrantyFee();
            interest += repayDetail.getInterest();
            lateFee += repayDetail.getLateFee();
            merchantFee += repayDetail.getMerchantFee();
            prepaymentFee += repayDetail.getPrepaymentFee();
            if (repayDetail.getRsvTxt1().contains(StagePlanStatusEnum.PAY_OFF.toString())) {
                notifyPlan = JSONObject.parseObject(repayDetailLogBo.getRsvTxt1(), IncomeNotify.NotifyPlan.class);
            }
        }

        notifyPlan.setTotalAmount(totalAmount);
        notifyPlan.setRealRepayAmount(realRepayAmount);
        notifyPlan.setPrinciple(principle);
        notifyPlan.setFee(interest);
        notifyPlan.setWarrantyFee(warrantyFee);
        notifyPlan.setInterest(fee);
        notifyPlan.setLateFee(lateFee);
        notifyPlan.setMerchantFee(merchantFee);
        notifyPlan.setPrepaymentFee(prepaymentFee);
        log.info("富民线下部分还款重推参数：notifyPlan{}", JSONObject.toJSONString(notifyPlan));
        if (transLog != null) {
            String bizSerial = UUID.randomUUID().toString();
            JSONObject extJson = new JSONObject();
            extJson.put("channel", transLog.getBank());
            extJson.put("online", false);
            extJson.put("multiShare", false);
            return IncomeNotify.builder().stageOrderNo(repayDetailLogBo.getStageOrderNo())
                    .bank(transLog.getBank())
                    .deductChannel(transLog.getDeductChannel())
                    .cardNo(transLog.getCardNo())
                    .uid(transLog.getUid())
                    .repaymentDate(transLog.getCreatedAt())
                    .bizSerial(bizSerial)
                    .thidPartSerial(bizSerial)
                    .notifyPlans(Lists.newArrayList(notifyPlan))
                    .ext(extJson.toJSONString())
                    .build();
        }
        return null;
    }
}
