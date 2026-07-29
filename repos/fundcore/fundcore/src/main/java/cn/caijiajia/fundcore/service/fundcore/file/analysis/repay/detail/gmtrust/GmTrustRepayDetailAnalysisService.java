package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.detail.gmtrust;

import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.RepayDetailLog;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.detail.AbstractRepayDetailAnalysisService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 国民信托还款流水文件
 * 2022-08-15
 */
@Service
@SupportBank(value = BankEnum.GMTRUST)
public class GmTrustRepayDetailAnalysisService extends AbstractRepayDetailAnalysisService {
    private List<String> assetList= Arrays.asList("GMTRUST_ZSPH");
    @Autowired
    private RepayDetailLogService repayDetailLogService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private Configs configs;

    @Override
    public String analysis(String bank, String evidence) {
        return null;
    }

    @Override
    public String analysis(String bank, String incomeSerialAndStageNo, Map<String, Object> ext) {

        String[] orderAndStage = incomeSerialAndStageNo.split("#");
        if (orderAndStage.length != 2) {
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "错误的格式");
        }
        // 入账流水号
        String incomeSerial = orderAndStage[0];
        // 还款计划期号
        int stageNo = Integer.parseInt(orderAndStage[1]);

        // 入账流水
        RepayDetailLog repayDetailLog = repayDetailLogService.queryRepayDetailByIncomeSerialAndStageNo(incomeSerial, stageNo);
        if (repayDetailLog == null) {
            throw new CjjClientException(ErrorResponse.REPAY_DETAIL_LOG_ERROR_CODE, ErrorResponse.REPAY_DETAIL_LOG_ERROR_MSG);
        }
        // 订单信息
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(repayDetailLog.getStageOrderNo());
        if (order == null) {
            throw new CjjClientException(ErrorResponse.NOT_FOUND_STAGE_ORDER_CODE, ErrorResponse.NOT_FOUND_STAGE_ORDER_MSG);
        }
        // 根据assetId统计
        // 如果入账的本金利息都为0。就用推资方
//        if (!order.getAssetId().equals(ext.get("assetId")) || (repayDetailLog.getPrinciple() == 0 && repayDetailLog.getInterest() == 0)) {
//            return null;
//        }
        if ((!order.getAssetId().equals(ext.get("assetId")) && !assetList.contains(order.getAssetId())) || (repayDetailLog.getPrinciple() == 0 && repayDetailLog.getInterest() == 0)) {
            return null;
        }
        //当传非 GMTRUST_ZSPH 或 GMTRUST_ZSPH_1时, order传GMTRUST_ZSPH 或 GMTRUST_ZSPH_1的数据会解析，所以排除该情况
        if(!assetList.contains(ext.get("assetId")) && assetList.contains(order.getAssetId())){
            return null;
        }

        // 信托项目编号
        String projNo = configs.getFundAssetId().get(order.getAssetId());
        // 线上还款交易日志
        List<TransLog> transLogs = transLogService.listTransLogByStageRange(order.getStageOrderNo(), order.getFund(), stageNo);
        // 当前还款计划
        StagePlan currentPlan = stagePlanService.getStagePlan(repayDetailLog.getStageOrderNo(), repayDetailLog.getStageNo());
        // 还款日期
        String realRepayDate = DateUtils.dateToString(repayDetailLog.getCreatedAt(), DateStyle.YYYY_MM_DD);

        TransLog transLog = (transLogs!=null && transLogs.size()>0)? transLogs.stream().filter(log -> RepayChannelEnum.GMTRUST.name().equals(log.getDeductChannel())).findFirst().orElse(new TransLog()) : new TransLog();
        StringBuilder builder = new StringBuilder();
        // projNo 信托项目编号
        builder.append(projNo).append("|");
        // rpyReqNo 还款流水号
        builder.append(StringUtils.isNotBlank(transLog.getSerialNo()) ? transLog.getSerialNo() : repayDetailLog.getIncomeSerial()).append("|");
        // rpyType 还款类型 1-线上 2-线下
        builder.append(RepayChannelEnum.GMTRUST.name().equals(transLog.getDeductChannel()) ? 1 : 2).append("|");
        // rpyDate 还款日期
        builder.append(realRepayDate).append("|");
        // rpyTotalAmt 还款总金额
        builder.append(MoneyUtil.fen2Yuan(repayDetailLog.getPrinciple() + repayDetailLog.getInterest())).append("|");
        // claimDate 认领日期
        builder.append(realRepayDate).append("|");
        // claimAmt 认领金额
        builder.append(MoneyUtil.fen2Yuan(repayDetailLog.getPrinciple() + repayDetailLog.getInterest())).append("|");
        // dbBankAccount 还款账户号
        builder.append("|");
        // dbAccountName 还款账户名
        builder.append("|");
        // loanPactNo 贷款合同编号
        builder.append(order.getLoanReceiptNo()).append("|");
        // isFullTerm 是否足期 1-整期还款 0-部分还款
        builder.append(StagePlanStatusEnum.PAY_OFF.name().equals(currentPlan.getFundStatus()) ? 1 : 0).append("|");
        // memo 备注 传期数
        builder.append(repayDetailLog.getStageNo());
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("totalAmt", repayDetailLog.getPrinciple() + repayDetailLog.getInterest());
        jsonObject.put("analysis", builder.toString());
        return jsonObject.toJSONString();
    }
}
