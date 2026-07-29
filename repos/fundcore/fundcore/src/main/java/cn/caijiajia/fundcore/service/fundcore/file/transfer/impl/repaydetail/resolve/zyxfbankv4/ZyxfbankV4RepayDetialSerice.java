package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repaydetail.resolve.zyxfbankv4;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repaydetail.resolve.IRepayDetailResolveService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.assertj.core.util.Lists;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.awt.font.TextLayout;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static cn.caijiajia.fundcore.constant.SplitAmountConstant.SPLIT_SYMBOL_1;

@Slf4j
@Service
@SupportBank(value = BankEnum.ZYXFBANKV4)
public class ZyxfbankV4RepayDetialSerice implements IRepayDetailResolveService {
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private TransLogService transLogService;

    @Override
    public List<String> getStagePlans(Date execDt) {
        execDt = new DateTime(execDt).withTimeAtStartOfDay().toDate();
        log.info("ZyxfbankV4RepayDetialSerice execDt:{}", execDt);
        List<String> resultList = new ArrayList<>();
        //获取数禾及资方批扣还款成功的数据
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria()
                .andMerchDateEqualTo(execDt)
                .andBankEqualTo(DbKeyThreadlocalStore.getBankThreadLocal())
                .andTransTypeIn(Lists.newArrayList(TransType.REPAY.name(), TransType.BATCH_DEDUCT.name()))
                .andResultEqualTo(TransResultStatus.SUCCESS.toString());
        List<TransLog> transLogList = transLogService.selectTransLogsWithBlobs(transLogExample);
        resultList.addAll(getPlanList(transLogList));
        return resultList;
    }

    private List<String> getPlanList(List<TransLog> transLogList) {
        List<String> resultList = new ArrayList<>();
        for (TransLog transLog : transLogList) {
            List<StagePlan> planList = stagePlanService.getStagePlansBetween(transLog.getStageOrderNo(), transLog.getBeginStage(), transLog.getEndStage());
            Date repayDate = planList.stream().filter(plan -> plan.getStageNo().equals(transLog.getBeginStage())).map(StagePlan::getRepayDate).findFirst().orElse(transLog.getCreatedAt());
            String paymMode = getPaymMode(transLog);//还款类型
            if(paymMode.equals("9")){
                continue;
            }
            resultList.add(new StringBuilder(transLog.getStageOrderNo())
                    .append(SPLIT_SYMBOL_1)
                    .append(transLog.getBatchNo())
                    .append(SPLIT_SYMBOL_1)
                    .append(transLog.getBeginStage())
                    .append(SPLIT_SYMBOL_1)
                    .append(DateUtils.dateToString(repayDate, DateStyle.YYYY_MM_DD))
                    .append(SPLIT_SYMBOL_1)
                    .append(planList.stream().mapToInt(StagePlan::getTotalAmount).sum())
                    .append(SPLIT_SYMBOL_1)
                    .append(planList.stream().mapToInt(StagePlan::getPrincipal).sum())
                    .append(SPLIT_SYMBOL_1)
                    .append(transLog.getSubTransType().equals(getSubTransType()) ? "Y" : "N")
                    .append(SPLIT_SYMBOL_1)
                    .append(transLog.getAmount())
                    .append(SPLIT_SYMBOL_1)
                    .append(paymMode)
                    .append(SPLIT_SYMBOL_1)
                    .append("1")
                    .append(SPLIT_SYMBOL_1)
                    .append(DateUtils.dateToString(transLog.getMerchDate(), DateStyle.YYYY_MM_DD))
                    .toString());
        }
        return resultList;
    }

    private String getSubTransType() {
        return DbKeyThreadlocalStore.getBankThreadLocal() + "_PART_REPAY";
    }

    private String getPaymMode(TransLog transLog) {
        if (transLog.getTransType().equals(TransType.BATCH_DEDUCT.name())) {
            if (StringUtils.isNotBlank(transLog.getRespInfo())) {
                RepayResult repayResult = JSONObject.parseObject(transLog.getRespInfo(), RepayResult.class);
                if (repayResult != null && repayResult.getRepayStagePlanList() != null) {
                    for (RepayResult.RepayStagePlan repayStagePlan : repayResult.getRepayStagePlanList()) {
                        if (repayStagePlan.getStageNo().equals(transLog.getBeginStage())) {
                            if(repayResult.getRepayExts() !=null
                                    && repayResult.getRepayExts().containsKey("hkApplCde")) {
//                                return repayStagePlan.getStageStatus().equals("PAY_OFF") ? "3" : "1";
                                return "9";
                            }else{
                                return "4";
                            }
                        }
                    }
                }
            }
        }
        return transLog.getBeginStage() < transLog.getEndStage() ? "3" : "1";
    }
}
