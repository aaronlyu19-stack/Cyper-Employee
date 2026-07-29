package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.wlsk;

import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.LightFundStagePlanService;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.fundcore.util.RegexUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.List;

/**
 * @author MJC
 * @create 2021/10/22
 * @desc 我来数科还款计划解析
 **/
@Slf4j
@Service
public class WlskRepayPlanService extends LightFundStagePlanService {


    @Override
    public boolean handleRepayPlanFile(String localPath) {
        try (BufferedReader reader = new BufferedReader(new FileReader(localPath))) {
            String line = null;
            while ((line = reader.readLine()) != null) {
                analysisWlskRepayPlanFile(line);
            }
        } catch (Exception e) {
            log.warn("{}读取本地文件失败", DbKeyThreadlocalStore.getBankThreadLocal(), e);
        }
        return false;
    }

    /**
     * 借据号,订单状态,当前期数,分期状态,应款日期,实际分期还清时间,逾期天数, 7
     * 应还总金额,应还本金,应还利息,应还手续费,应还服务费,应还罚息,应还保费,应还滞纳金,应还提现手续费, 16 9
     * 未还总金额,未还本金, 未还利息,未还手续费,未还服务费,未还罚息,未还保费,未还滞纳金,未还提现手续费, 25 9
     * 已还总金额,已还本金,已还利息,已还手续费,已还服务费,已还罚息,已还保费,已还滞纳金,已还提现手续费 33 9
     *
     * @param line
     */
    private void analysisWlskRepayPlanFile(String line) {
        if (StringUtils.isEmpty(line)) {
            return;
        }
        String[] results = line.split("\\|");
        if (RegexUtil.isContainChinese(results[0])) {
            return;
        }

        // 当前期次
        String loanNo = results[0];

        String currTerm = results[2];
        String loanStatus = results[1];
        // 当前分期状态
        String termStatus = results[3];
        // 应还日期
        String repayDate = results[4];
        // 实际还款日期
        String repaidDate = results[5];
        // 逾期天数
        String exceedDays = results[6];

        // 实还
        // 本金
        Integer realPrincipal = getAmt(results[26]);
        // 利息
        Integer realInterest = getAmt(results[27]);
        // 总金额
        Integer realAmount = getAmt(results[25]);
        // 保费
        Integer realWarrantyFee = getAmt(results[30]);
        // 罚息
        Integer realPayPenalty = getAmt(results[29]);
        // 实际还款服务费
        Integer realPayProcedureFee = IntegerMathUtil.add(getAmt(results[28]), getAmt(results[29]), getAmt(results[32]));
        // 应还
        // 保费
        Integer shdWarrantyFee = getAmt(results[13]);
        // 罚息
        Integer shdPayPenalty = getAmt(results[12]);
        // 服务费
        Integer shdPayProcedureFee = IntegerMathUtil.add(getAmt(results[10]), getAmt(results[11]), getAmt(results[15]));

        // loanNo|stageNo|realPrincipal|realInterest|shdPayPenalty|realPayPenalty|shdPayProcedureFee|realPayProcedureFee|exceedDays|orderStatus|termStatus|repaidDate|realAmount|realWarrantyFee|shdWarrantyFee
        StringBuilder builder = new StringBuilder();
        // 借据号
        builder.append(loanNo).append("|")
                // 期次
                .append(currTerm).append("|")
                // 实还本金
                .append(realPrincipal).append("|")
                // 实还利息
                .append(realInterest).append("|")
                // 应还罚息
                .append(shdPayPenalty).append("|")
                // 实际还款罚息
                .append(realPayPenalty).append("|")
                // 应还服务费
                .append(shdPayProcedureFee).append("|")
                // 实际还款服务费
                .append(realPayProcedureFee).append("|")
                // 逾期天数
                .append(exceedDays).append("|")
                // 订单状态
                .append(loanStatus).append("|")
                // 分期状态
                .append(termStatus).append("|")
                // 实际还款时间
                .append("PAY_OFF".equals(termStatus) ? repaidDate : "").append("|")
                .append(realAmount).append("|")
                .append(realWarrantyFee).append("|")
                .append(shdWarrantyFee);
        String dataline = builder.toString();
        log.info("还款计划数据:{}", dataline);
        updateStagePlanExtraParam(dataline);
    }

    private Integer getAmt(String str) {
        return StringUtils.isNotBlank(str) ? Integer.parseInt(str) : 0;
    }

}
