package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.detail.xztrust;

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
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 西藏还款流水文件
 *
 * Created by huangshimin on 2020-12-24.
 */
@Service
@SupportBank(value = BankEnum.XZTRUSTV2)
public class XzTrustRepayDetailAnalysisService extends AbstractRepayDetailAnalysisService {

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
        if (!order.getAssetId().equals(ext.get("assetId"))) {
            return null;
        }

        // 信托项目编号
        String projNo = configs.getFundAssetId().get(order.getAssetId());
        // 线上还款交易日志
        TransLog transLog = transLogService.selectTransLogSuccessByBizSerials(Lists.newArrayList(repayDetailLog.getIncomeSerial()), order.getFund());
        // 最后一期还款计划
        StagePlan lastPlan = stagePlanService.getStagePlan(repayDetailLog.getStageOrderNo(), order.getTotalStage());
        // 当前还款计划
        StagePlan currentPlan = stagePlanService.getStagePlan(repayDetailLog.getStageOrderNo(), repayDetailLog.getStageNo());
        // 还款日期
        String realRepayDate = DateUtils.dateToString(repayDetailLog.getCreatedAt(), DateStyle.YYYY_MM_DD);

        Integer totalAmount = repayDetailLog.getPrinciple() + repayDetailLog.getInterest();
        StringBuilder builder = new StringBuilder();
        // projNo 信托项目编号
        builder.append(projNo).append("|");
        // rpyReqNo 还款流水号
        builder.append(transLog != null ? transLog.getSerialNo() : repayDetailLog.getIncomeSerial()).append("|");
        // rpyType 还款类型 1-线上 2-线下
        builder.append(transLog != null ? 1 : 2).append("|");
        // rpyDate 还款日期
        builder.append(realRepayDate).append("|");
        // rpyTotalAmt 还款总金额
        builder.append(MoneyUtil.fen2Yuan(totalAmount)).append("|");
        // claimDate 认领日期
        builder.append(realRepayDate).append("|");
        // claimAmt 认领金额
        builder.append(MoneyUtil.fen2Yuan(totalAmount)).append("|");
        // dbBankAccount 还款账户号
        builder.append("|");
        // dbAccountName 还款账户名
        builder.append("|");
        // loanPactNo 贷款合同编号
        builder.append(order.getLoanReceiptNo()).append("|");
        // isFullTerm 是否足期 1-整期还款 0-部分还款
        builder.append(StagePlanStatusEnum.PAY_OFF.name().equals(currentPlan.getHbStatus()) ? 1 : 0).append("|");
        // memo 备注 提前结清为空，最后一期提前还款算提前结清
        builder.append(StagePlanStatusEnum.PAY_OFF.name().equals(order.getFundStatus())
                && lastPlan.getHbRepaidTime().before(lastPlan.getRepayDate()) ? "" : repayDetailLog.getStageNo());
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("totalAmt", repayDetailLog.getRealRepayAmount());
        jsonObject.put("analysis", builder.toString());
        return jsonObject.toJSONString();
    }
}
