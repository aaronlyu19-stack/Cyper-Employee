package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repay.xztrust;

import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.RepayDetailLog;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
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
import com.google.common.base.Splitter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 西藏还款清单文件
 * 线上：有translog记录，并且是成功就是线上
 * 代偿：查询宽限期内未还的
 * 线下：其他为线下
 *
 * Created by huangshimin on 2020-12-24.
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.XZTRUSTV2)
public class XzTrustRepayFileService extends AbstractRepayAnalysisService {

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
        List<String> stringList = Splitter.on(",").splitToList(orderAndStage[0]);
        String stageOrderNo = stringList.get(0);
        // 还款类型，线上、线下、代偿
        boolean margin = "margin".equals(stringList.get(1));
        // 还款计划期号
        int stageNo = Integer.parseInt(orderAndStage[1]);
        // 还款计划
        StagePlan stagePlan = stagePlanService.getStagePlan(stageOrderNo, stageNo);
        if (stagePlan == null) {
            throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "还款计划不存在:" + stageOrderNo);
        }

        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        // 根据assetId统计
        if (!order.getAssetId().equals(ext.get("assetId"))) {
            return null;
        }

        // 只有西藏一期需要推送代偿信息

        if (configs.getBankAssetidList().containsKey(CommonConstant.XZTRUSTV2_NEED_UPLOAD_COMPENSATION)
                && !configs.getBankAssetidList().get(CommonConstant.XZTRUSTV2_NEED_UPLOAD_COMPENSATION).contains(order.getAssetId()) && margin){
            return null;
        }

        String projNo = configs.getFundAssetId().get(order.getAssetId());

        // 根据订单号+分期，查询出所有的入账记录(入账会保持唯一，不会有多条记录，除了部分还款)。
        List<RepayDetailLog> repayDetailLogs = repayDetailLogService.queryRepayDetailLogByOrderNoAndStageNo(stageOrderNo, stageNo);

        if (CollectionUtils.isEmpty(repayDetailLogs) && !margin) {
            log.warn("分期id:{},未找到入账明细", stagePlan.getId());
            throw new CjjServerException(ErrorResponse.REPAY_DETAIL_LOG_ERROR_CODE, ErrorResponse.REPAY_DETAIL_LOG_ERROR_MSG);
        }

        TransLog transLog = null;
        if (!margin) {
            // 查询昨日的还款记录，如果有成功，并且扣款渠道是资方，根据期次判断符合条件的。就是线上扣款
            List<TransLog> transLogs = transLogService.listTransLogByStageRange(stageOrderNo, BankEnum.XZTRUSTV2.name(), stageNo);

            transLog = transLogs.stream().filter(log -> BankEnum.XZTRUSTV2.name().equals(log.getDeductChannel())).findFirst().orElse(null);

        }

        // 1-线上 2-线下 3-代偿 4-回购
        Integer rpyType = transLog != null ? 1 : margin ? 3 : 2;

        // 罚息
//        Integer fee = margin ? 0 : repayDetailLogs.stream().mapToInt(RepayDetailLog::getFee).sum();
        // 实还本金
        Integer principle = margin ? stagePlan.getPrincipal() : repayDetailLogs.stream().mapToInt(RepayDetailLog::getPrinciple).sum();
        // 实还利息
        Integer interest = margin ? stagePlan.getInterest() : repayDetailLogs.stream().mapToInt(RepayDetailLog::getInterest).sum();
        // 实还金额
        Integer realRepayAmount = margin ? stagePlan.getTotalAmount() : principle + interest;
        // 提前结清手续费
//        Integer prepaymentFee = margin ? 0 : repayDetailLogs.stream().mapToInt(RepayDetailLog::getPrepaymentFee).sum();

        StringBuilder builder = new StringBuilder();
        String rpyReqNo = transLog != null ? transLog.getSerialNo() : UUID.randomUUID().toString();
        // rpyReqNo 还款申请编号
        builder.append(rpyReqNo).append("|");
        // loanReqNo 预审申请编号
        builder.append(order.getLoanReceiptNo()).append("|");
        // loanPactNo 贷款合同编号
        builder.append(order.getLoanReceiptNo()).append("|");
        // projNo 信托项目编号
        builder.append(projNo).append("|");
        // rpyTerm 还款期数
        builder.append(stageNo).append("|");
        // rpyDate 还款日期，代偿为当天
        builder.append(DateUtils.dateToString(Objects.equals(3, rpyType) ? new DateTime(stagePlan.getRepayDate()).plusDays(configs.getFundcoreRepayGracePeriod().get(BankEnum.XZTRUSTV2.name())).toDate() : stagePlan.getFundRepaidTime(), DateStyle.YYYY_MM_DD)).append("|");
        // rpyTotalAmt 实还总金额
        builder.append(MoneyUtil.fen2Yuan(realRepayAmount)).append("|");
        // prinAmt 实还本金
        builder.append(MoneyUtil.fen2Yuan(principle)).append("|");
        // intAmt 实还利息
        builder.append(MoneyUtil.fen2Yuan(interest)).append("|");
        // ointAmt 实还罚息
        builder.append(0).append("|");
        // penaltyAmt 实还违约金
        builder.append(0).append("|");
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
        builder.append(rpyType).append("|");
        // rpyFlag 还款标志 3-当期结清(包括正常结清和逾期结清) 4-担保或保险代偿 5-当期未结清
        builder.append(Objects.equals(3, rpyType) ? 4 : 3).append("|");
        // result 还款结果
        builder.append("1").append("|");
        // rpyChannel 还款渠道
        builder.append("TONGLIAN").append("|");

        // 只有西藏1期才推送南航资本
        if (configs.getBankAssetidList().containsKey(CommonConstant.XZTRUSTV2_NEED_UPLOAD_NHZZ)
                && configs.getBankAssetidList().get(CommonConstant.XZTRUSTV2_NEED_UPLOAD_NHZZ).contains(order.getAssetId())) {
            builder.append("#");
            buildRepayFile(builder, order, projNo, rpyReqNo, transLog, stagePlan, principle, interest, realRepayAmount, margin);
        }


        JSONObject jsonObject = new JSONObject();
        jsonObject.put("totalAmt", realRepayAmount);
        jsonObject.put("analysis", builder.toString());
        return jsonObject.toJSONString();
    }

    private void buildRepayFile(StringBuilder builder, StageOrder order, String projNo, String rpyReqNo,
                                TransLog transLog, StagePlan stagePlan, Integer principle, Integer interest,
                                Integer realRepayAmount, boolean margin) {
        StagePlan lastPlan = stagePlanService.getStagePlan(order.getStageOrderNo(), order.getTotalStage());

        String settleAdvance = StagePlanStatusEnum.PAY_OFF.name().equals(order.getHbStatus())
                && lastPlan.getHbRepaidTime().before(lastPlan.getRepayDate()) ? "1" : "2";
        String contractNo = "";
        if (transLog != null && StringUtils.isNotBlank(transLog.getRespInfo())) {
            RepayResult repayResult = JSONObject.parseObject(transLog.getRespInfo(), RepayResult.class);
            contractNo = repayResult.getPaySignInfos().getString("contractNo");
        }

        // 信托平台方
        builder.append("SHXZ").append("|");
        // 信托项目编号
        builder.append(projNo).append("|");
        // 信托计划期数
        builder.append(order.getAssetId().split("_")[1]).append("|");
        // 借款合同号
        builder.append(order.getLoanReceiptNo()).append("|");
        // 放款申请编号
        builder.append(order.getTransSerial()).append("|");
        // 还款申请编号
        builder.append(rpyReqNo).append("|");
        // 三方标志
        builder.append(transLog != null ? "TONGLIAN" : "OFFLINE").append("|");
        // 扣款类型
        builder.append(transLog != null ? "2" : "").append("|");
        // 代扣协议号
        builder.append(contractNo).append("|");
        // 还款方式
        builder.append("2").append("|");
        // 还款期数
        builder.append(stagePlan.getStageNo()).append("|");
        // 应还款日期
        builder.append(DateUtils.dateToString(stagePlan.getRepayDate(), DateStyle.YYYY_MM_DD)).append("|");
        // 还款日期
        builder.append(DateUtils.dateToString(margin ? new DateTime(stagePlan.getRepayDate()).plusDays(configs.getFundcoreRepayGracePeriod().get(BankEnum.XZTRUSTV2.name())).toDate() : stagePlan.getFundRepaidTime(), DateStyle.YYYY_MM_DD)).append("|");
        // 还款总金额
        builder.append(MoneyUtil.fen2Yuan(realRepayAmount)).append("|");
        // 还款本金
        builder.append(MoneyUtil.fen2Yuan(principle)).append("|");
        // 还款利息
        builder.append(MoneyUtil.fen2Yuan(interest)).append("|");
        // 利息减免
        builder.append("0.00").append("|");
        // 还款罚息
        builder.append("0.00").append("|");
        //  罚息减免
        builder.append("0.00").append("|");
        // 减免金额
        builder.append("0.00").append("|");
        // 还款类型
        builder.append(transLog != null ? 1 : margin ? 3 : 2).append("|");
        //  还款标志
        builder.append(settleAdvance.equals("1") ? 3 : margin ? 4 : 1).append("|");
        // 本期是否结清
        builder.append("1").append("|");
        // 是否提前结清
        builder.append(settleAdvance).append("|");
        // 还款结果
        builder.append("1");
    }

}
