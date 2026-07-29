package cn.caijiajia.fundcore.service;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.RepayDetailLogWithBLOBs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author liuhai
 * @Date : 2022/12/13
 * @description: 平安消金追偿文件
 */
@Slf4j
@Service
public class PacfcRecoveryInfoService {
    @Autowired
    private S3FileTransferService s3FileTransferService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanMapper stagePlanMapper;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private MeizhoubankVoucherFileService meizhoubankVoucherFileService;


    /**
     * 字分隔符
     */
    public static final String FIELD_SEPERATOR = "|";

    public static final String COMPENSATORY_PATH = "Reconciliation_PACFC/pacfc/trans/payment/%s";

    public void createRecoveryFileToBank(Date generateDate) {
        String filePath = String.format(COMPENSATORY_PATH, DateUtils.dateToString(generateDate, DateStyle.YYYYMMDD));
        List<RepayDetailLogWithBLOBs> repayDetailLogWithBLOBsList = meizhoubankVoucherFileService.getRepayDetailLogWithBLOBsList(generateDate);
        List<RepayDetailLogWithBLOBs> compenstoryList = repayDetailLogWithBLOBsList.
                stream().filter(s -> meizhoubankVoucherFileService.getStagePlan(s.getStageOrderNo(), s.getStageNo())).collect(Collectors.toList());
        StringBuilder sb = new StringBuilder();

        sb.append
                        ("H|loanNo|recoveryOverDueDays|recoveryTermNo|recoveryPayDate|recoveryRepaySuccessTime|recoveryFinishDate|recoveryTermOverDueDays|recoveryPayPrincipalAmt|recoveryPayInteAmt|recoveryTotalPrincipal|recoveryTotalInterest|recoveryTotalFine|recoveryOwePayPrincipalAmt|recoveryOwePayInteAmt|recoveryOwePayFineAmt|isRecoverySuccess")
                .append(CommonConstant.LINE_SEPERATOR);
        Integer count = 0;
        if (CollectionUtils.isNotEmpty(compenstoryList)) {
            for (RepayDetailLogWithBLOBs repayDetailLogWithBLOBs : compenstoryList) {
                //订单号
                String stageOrderNo = repayDetailLogWithBLOBs.getStageOrderNo();
                //期次
                Integer stageNo = repayDetailLogWithBLOBs.getStageNo();
                StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
                if (Objects.isNull(stageOrder)) {
                    throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "订单信息不存在:" + stageOrderNo);
                }
                IncomeNotify.NotifyPlan notifyPlan = JSON.parseObject(repayDetailLogWithBLOBs.getRsvTxt1(), IncomeNotify.NotifyPlan.class);
                StagePlan curStagePlan = stagePlanService.getStagePlan(stageOrderNo, stageNo);
                sb.append("D").append(FIELD_SEPERATOR);
                // 消金借据号
                sb.append(stageOrder.getLoanReceiptNo()).append(FIELD_SEPERATOR);
                //借款逾期天数
                sb.append(Duration.between(curStagePlan.getRepayDate().toInstant(), generateDate.toInstant()).toDays()).append(FIELD_SEPERATOR);
                //追偿还款期次
                sb.append(stageNo).append(FIELD_SEPERATOR);
                //本期应还款日
                sb.append(DateUtils.dateToString(curStagePlan.getRepayDate(), DateStyle.YYYYMMDD)).append(FIELD_SEPERATOR);
                //用户实际还款日期
                sb.append(DateUtils.dateToString(repayDetailLogWithBLOBs.getCreatedAt(), DateStyle.YYYYMMDD)).append(FIELD_SEPERATOR);
                //追偿结清日期
                sb.append("PAY_OFF".equals(notifyPlan.getStatus()) ? DateUtils.dateToString(repayDetailLogWithBLOBs.getCreatedAt(), DateStyle.YYYYMMDD) : "").append(FIELD_SEPERATOR);
                //期次逾期天数
                sb.append(Duration.between(curStagePlan.getRepayDate().toInstant(), generateDate.toInstant()).toDays()).append(FIELD_SEPERATOR);
                //应还本金
                sb.append(fen2yuan(curStagePlan.getPrincipal())).append(FIELD_SEPERATOR);
                //应还利息
                sb.append(fen2yuan(curStagePlan.getInterest())).append(FIELD_SEPERATOR);
                //本金发生额
                sb.append(fen2yuan(repayDetailLogWithBLOBs.getPrinciple())).append(FIELD_SEPERATOR);
                //利息发生额
                sb.append(fen2yuan(repayDetailLogWithBLOBs.getInterest())).append(FIELD_SEPERATOR);
                //罚息发生额
                sb.append(fen2yuan(repayDetailLogWithBLOBs.getFee())).append(FIELD_SEPERATOR);
                //尚欠本金
                sb.append(fen2yuan(notifyPlan.getLeftPrinciple() == null ? 0 : notifyPlan.getLeftPrinciple())).append(FIELD_SEPERATOR);
                //尚欠利息
                sb.append(fen2yuan(notifyPlan.getLeftFee() == null ? 0 : notifyPlan.getLeftFee())).append(FIELD_SEPERATOR);
                //尚欠罚息
                sb.append(fen2yuan(notifyPlan.getLeftInterest() == null ? 0 : notifyPlan.getLeftInterest())).append(FIELD_SEPERATOR);
                //追偿完成
                sb.append("PAY_OFF".equals(notifyPlan.getStatus()) ? "Y" : "N");
                sb.append(CommonConstant.LINE_SEPERATOR);
                count++;
            }
        }
        sb.append("F|" + count);

        // 上传文件流
        boolean uploadFlag = s3FileTransferService.uploadStrings(filePath, null, sb.toString());
        if (!uploadFlag) {
            throw new CjjClientException(ErrorResponse.FILE_ERR_CODE, ErrorResponse.FILE_ERR_MSG);
        }
    }

//    /**
//     * 查询借据逾期天数
//     *
//     * @param stageOrderNo
//     * @return
//     */
//    private Long getMaxOverDay(String stageOrderNo) {
//        StagePlanExample stagePlanExample = new StagePlanExample();
//        stagePlanExample.createCriteria()
//                .andIsMarginEqualTo(true)
//                .andStageOrderNoEqualTo(stageOrderNo)
//                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.name());
//        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
//        StagePlan stagePlan = stagePlans.stream().max(Comparator.comparingInt(StagePlan::getId)).orElse(new StagePlan());
//
//        return Duration.between(stagePlan.getRepayDate().toInstant(), stagePlan.getHbRepaidTime().toInstant()).toDays();
//    }

    private static BigDecimal fen2yuan(Integer amount) {
        if (amount == null) {
            return null;
        }
        return new BigDecimal(amount).movePointLeft(2);
    }


//    /**
//     * 获取代偿后的并且前一天发生还款的stage_plan表的订单号和期数
//     */
//    public List<String> getMarginOrders(Date execDt) {
//        StagePlanExample stagePlanExample = new StagePlanExample();
//        stagePlanExample.createCriteria()
//                .andIsMarginEqualTo(true)
//                .andHbRepaidTimeBetween(new DateTime(execDt).withTimeAtStartOfDay().toDate(),
//                        new DateTime(execDt).plusDays(1).withTimeAtStartOfDay().plusSeconds(-1).toDate())
//                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
//        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
//        return stagePlans.stream().map(stagePlan -> stagePlan.getStageOrderNo() + "&" + stagePlan.getStageNo())
//                .distinct()
//                .collect(Collectors.toList());
//    }


}
