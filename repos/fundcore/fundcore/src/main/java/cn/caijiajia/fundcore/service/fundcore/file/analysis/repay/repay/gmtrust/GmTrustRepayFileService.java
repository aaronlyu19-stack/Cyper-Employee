package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repay.gmtrust;

import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.RepayDetailLog;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repay.AbstractRepayAnalysisService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 国民信托还款清单文件
 * 2022-08-15
 */
@Service
@SupportBank(value = BankEnum.GMTRUST)
public class GmTrustRepayFileService extends AbstractRepayAnalysisService {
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
    public String analysis(String bank, String evidence, Map<String, Object> ext) {
        String[] orderAndStage = evidence.split("#");
        if (orderAndStage.length != 2) {
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "错误的格式");
        }
        // 订单号
        String stageOrderNo = orderAndStage[0];
        // 还款计划期号
        int stageNo = Integer.parseInt(orderAndStage[1]);
        // 还款计划
        StagePlan stagePlan = stagePlanService.getStagePlan(stageOrderNo, stageNo);
        if (stagePlan == null) {
            throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "还款计划不存在:" + stageOrderNo);
        }

        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        // 根据assetId统计
        if (!order.getAssetId().equals(ext.get("assetId")) && !assetList.contains(order.getAssetId())) {
            return null;
        }
        //当传非 GMTRUST_ZSPH 或 GMTRUST_ZSPH_1时, order传GMTRUST_ZSPH 或 GMTRUST_ZSPH_1的数据会解析，所以排除该情况
        if(!assetList.contains(ext.get("assetId")) && assetList.contains(order.getAssetId())){
            return null;
        }
        String projNo = configs.getFundAssetId().get(order.getAssetId());

        // 根据订单号+分期，查询出所有的入账记录(入账会保持唯一，不会有多条记录，除了部分还款)。
        List<RepayDetailLog> repayDetailLogs = repayDetailLogService.queryRepayDetailLogByOrderNoAndStageNo(stageOrderNo, stageNo);

        if (CollectionUtils.isEmpty(repayDetailLogs)) {
            throw new CjjServerException(ErrorResponse.REPAY_DETAIL_LOG_ERROR_CODE, ErrorResponse.REPAY_DETAIL_LOG_ERROR_MSG);
        }
        // 实还本金
        Integer principle = repayDetailLogs.stream().mapToInt(RepayDetailLog::getPrinciple).sum();
        // 实还利息
        Integer interest = repayDetailLogs.stream().mapToInt(RepayDetailLog::getInterest).sum();

        // 如果入账的流水号能在transLog找到成功的还款记录，就是走的接口还款,再根据资方判断是否线上线下
        List<TransLog> transLogs = transLogService.listTransLogByStageRange(stageOrderNo, RepayChannelEnum.GMTRUST.name(), stageNo);
        //线上线下判断
        int line = (transLogs != null && transLogs.stream().anyMatch(log -> RepayChannelEnum.GMTRUST.name().equals(log.getDeductChannel()))) ? 1 : 2;
        StringBuilder builder = new StringBuilder();
        // rpyReqNo 还款申请编号
        builder.append(order.getLoanReceiptNo()).append("|");
        // loanReqNo 预审申请编号
        builder.append(order.getLoanReceiptNo()).append("|");
        // loanPactNo 贷款合同编号
        builder.append(order.getLoanReceiptNo()).append("|");
        // projNo 信托项目编号
        builder.append(projNo).append("|");
        // rpyTerm 还款期数
        builder.append(stageNo).append("|");
        // rpyDate 还款日期
        builder.append(DateUtils.dateToString(stagePlan.getFundRepaidTime(), DateStyle.YYYY_MM_DD)).append("|");
        // rpyTotalAmt 实还总金额
        builder.append(MoneyUtil.fen2Yuan(principle + interest)).append("|");
        // prinAmt 实还本金
        builder.append(MoneyUtil.fen2Yuan(principle)).append("|");
        // intAmt 实还利息
        builder.append(MoneyUtil.fen2Yuan(interest)).append("|");
        // ointAmt 实还罚息
        builder.append("0|");
        // penaltyAmt 实还违约金
        builder.append("0|");
        // remitPrin 减免本金
        builder.append("0|");
        // remitInt 营销减免利息
        builder.append("0|");
        // otherRemitInt 非营销减免利息
        builder.append("0|");
        // remitOint 减免罚息
        builder.append("0|");
        // remitPen 减免违约金
        builder.append("0|");
        // surAmt 还款管理服务费
        builder.append("0|");
        // rpyType 扣款类型
        builder.append(line).append("|");
        // rpyFlag 还款标志
        builder.append("3").append("|");
        // result 还款结果
        builder.append("1").append("|");
        // rpyChannel 还款渠道
        builder.append(line == 1 ? "TONGLIAN" : "");
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("totalAmt", principle + interest);
        jsonObject.put("analysis", builder.toString());
        return jsonObject.toJSONString();
    }
}
