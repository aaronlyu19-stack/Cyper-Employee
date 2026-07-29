package cn.caijiajia.fundcore.service.fundcore.reconciliation;

import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.List;

/**
 * Created by huangshimin on 2021-04-09.
 */
@Slf4j
@Service
public class TcqzcRepayPlanService extends LightFundStagePlanService {


    @Override
    public boolean handleRepayPlanFile(String localPath) {
        try (BufferedReader reader = new BufferedReader(new FileReader(localPath))) {
            String line = null;
            while ((line = reader.readLine()) != null) {
                anslysisTcqzcRepayPlanFile(line);
            }
        } catch (Exception e) {
            log.warn("{}读取本地文件失败", DbKeyThreadlocalStore.getBankThreadLocal(), e);
        }
        return false;
    }

    private void anslysisTcqzcRepayPlanFile(String line) {
        JSONObject jsonObject = JSONObject.parseObject(line);
        String loanNo = jsonObject.getString("loanNo");
        String loanStatus = convertStatus(jsonObject.getString("loanStatus"));
        List<JSONObject> planList = jsonObject.getJSONArray("planList").toJavaList(JSONObject.class);

        for (JSONObject json : planList) {
            // 当前期次
            String currTerm = json.getString("currTerm");
            // 当前分期状态
            String termStatus = json.getString("termStatus");
            // 应还日期
            String repayDate = json.getString("repayDate");
            // 实际还款日期
            String repaidDate = json.getString("repaidDate");
            // 逾期天数
            String exceedDays = json.getString("exceedDays");

            // 应还明细
            List<JSONObject> shdPayItems = json.containsKey("shdPayItems") ? json.getJSONArray("shdPayItems").toJavaList(JSONObject.class) : null;

            // 已还明细
            List<JSONObject> paidItems = json.containsKey("paidItems") ? json.getJSONArray("paidItems").toJavaList(JSONObject.class) : null;
            String realPrincipal = paidItems != null && !paidItems.isEmpty() ? String.valueOf(paidItems.get(0).getString("principle")) : "0";

            String realInterest = paidItems != null && !paidItems.isEmpty() ? String.valueOf(paidItems.get(0).getString("interest")) : "0";

            //实还金额
            String realAmount = paidItems != null && !paidItems.isEmpty() ? String.valueOf(paidItems.get(0).getString("totalAmt")) : "0";
            //应还保费
            String realWarrantyFee = paidItems != null && !paidItems.isEmpty() ? String.valueOf(paidItems.get(0).getString("warrantyFee")) : "0";
            //实还保费
            String shdWarrantyFee = shdPayItems != null && !shdPayItems.isEmpty() ? String.valueOf(shdPayItems.get(0).getString("warrantyFee")) : "0";
            String shdPayPenalty = shdPayItems!= null && !shdPayItems.isEmpty() ? String.valueOf(shdPayItems.get(0).getString("penaltyFee")) : "0";

            String realPayPenalty = paidItems != null && !paidItems.isEmpty() ? String.valueOf(paidItems.get(0).getString("penaltyFee")) : "0";

            String shdPayProcedureFee = shdPayItems != null && !shdPayItems.isEmpty() ? String.valueOf(shdPayItems.get(0).getString("instFee")) : "0";

            String realPayProcedureFee = paidItems != null && !paidItems.isEmpty() ? String.valueOf(paidItems.get(0).getString("instFee")) : "0";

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
    }

    private static String convertStatus(String status) {
        if (StringUtils.equalsIgnoreCase("L", status)) {
            return "LENDING";
        }
        if (StringUtils.equalsIgnoreCase("P", status)) {
            return "PAY_OFF";
        }
        return status;
    }
}
