package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repay.bobank;

import cn.caijiajia.cardengine.common.resp.DefaultDebitCardResp;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.LoanIncomeInfoLog;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.RepayTypeEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.service.fundcore.common.*;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repay.AbstractRepayAnalysisService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.pipeline.v2.file.bobank.BobankFileAnalysisProcess;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * 还款文件，正常还+逾期还，D002
 *
 * @Author huxueqiang
 * @Date 2019-08-27 16:38
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(BankEnum.BOBANK)
public class BobankRepayGenerateService extends AbstractRepayAnalysisService {

    private static final String SPLIT_SYMBOL = "#";
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
//    @Autowired
//    private CardFCService cardFCService;
    @Autowired
    private LoanIncomeInfoService loanIncomeInfoService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private ObtainCardService obtainCardService;

    /**
     * 合作方标识，todo-gzz: error 临时后续环境需要问对方，后续需要改成配置项
     */
//    public static final String COOPERATE_ID = "000UC010000110355";
    // UAT
//    public static final String COOPERATE_ID = "000UC010000060613";
    // 生产
    public static final String COOPERATE_ID = "000UC010001128000";

    @Override
    public String analysis(String bank, String orderPlusStageNo) {

        if (BobankFileAnalysisProcess.FILE_FIRST_FLAG.equals(orderPlusStageNo)) {
            // 文件首行
            return getFileFirstLine();
        }

        if (BobankFileAnalysisProcess.FILE_END_FLAG.equals(orderPlusStageNo)) {
            // 文件尾行
            return getFileEndLine();
        }

        String[] orderAndStage = orderPlusStageNo.split(SPLIT_SYMBOL);
        if (orderAndStage.length != 2) {
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "错误的格式");
        }

        // 订单号
        String stageOrderNo = orderAndStage[0];
        // 分期号
        int stageNo = Integer.parseInt(orderAndStage[1]);
        // 还款计划
        StagePlan plan = stagePlanService.getStagePlan(stageOrderNo, stageNo);
        if (plan == null) {
            throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "还款计划不存在:" + stageOrderNo);
        }

        // 判断核心是否入账成功
        List<LoanIncomeInfoLog> loanIncomeInfoLogList = loanIncomeInfoService.queryIncomeInfoByOrderNoAndStageNo(plan.getStageOrderNo(), plan.getStageNo());

        if (CollectionUtils.isEmpty(loanIncomeInfoLogList)) {
            log.warn("没有入账记录,orderNo:{},stageNo:{}", plan.getStageOrderNo(), plan.getStageNo());
            throw new CjjServerException(ErrorResponse.STAGE_PLAN_LOAN_ERROR_CODE, StringUtils.join(ErrorResponse.STAGE_PLAN_LOAN_ERROR_MASSAGE + ",stageOrderNo=", stageOrderNo));
        }

        StringBuilder sb = new StringBuilder();
        // 数据行
        sb.append("D").append("|");
        // 合作方标识 - 固定值
        sb.append(COOPERATE_ID).append("|");
        // 借据号
        sb.append(plan.getLoanReceiptNo()).append("|");
        // 还款日期，格式：yyyyMMdd
        sb.append(DateUtils.dateToString(plan.getRepayDate(), DateStyle.YYYYMMDD)).append("|");
        // 还款期次
        sb.append(plan.getStageNo()).append("|");
        // 还款总金额
        sb.append(MoneyUtil.fen2Yuan(plan.getTotalAmount())).append("|");
        // 还款流水号
        sb.append(StringUtils.remove(UUID.randomUUID().toString(), "-")).append("|");
        // 逾期标识，1-正常还款 2-逾期还款, 正常还款(宽限期内逾期还款，对蓝海都属于正常还款)
        sb.append("1").append("|");
        // 还款本金
        sb.append(MoneyUtil.fen2Yuan(plan.getPrincipal())).append("|");
        // 还款利息
        sb.append(MoneyUtil.fen2Yuan(plan.getInterest())).append("|");
        // 还款罚息和服务费
        sb.append("0.00").append("|");

        // 订单
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
//        DefaultDebitCardResp defaultDebitCardResp = cardFCService.defaultRepayCardInfo(order.getStageOrderNo(), null, null);
//
//        if (defaultDebitCardResp != null) {
//            // 扣款卡号
//            sb.append(defaultDebitCardResp.getCardNo()).append("|");
//            // 扣款卡号归属行名称
//            sb.append(defaultDebitCardResp.getCardBankName()).append("|");
//        } else {
//            // 扣款卡号
//            sb.append(" ").append("|");
//            // 扣款卡号归属行名称
//            sb.append(" ").append("|");
//            log.warn("默认还款卡为null, uid={}", order.getUid());
//        }
        TransLog transLog = transLogService.findTransLogByBizSerial(loanIncomeInfoLogList.get(0).getBizSeiral());
        if (transLog != null && RepayTypeEnum.ONLINE.name().equals(transLog.getSubTransType())
                && transLog.getCardNo() != null) {
            // 扣款卡号
            sb.append(transLog.getCardNo()).append("|");
            CardVo cardInfo = obtainCardService.getCardInfo(transLog.getCardNo());
            // 扣款卡号归属行名称
            String bankName = cardInfo !=null ? cardInfo.getBankName() : " ";
            sb.append(bankName).append("|");
        } else {
            // 扣款卡号
            sb.append(order.getLendCardNo()).append("|");
            CardVo cardInfo = obtainCardService.getCardInfo(order.getLendCardNo());
            // 扣款卡号归属行名称
            String bankName = cardInfo !=null ? cardInfo.getBankName() : " ";
            sb.append(bankName).append("|");
        }
        // 备用字段
        sb.append(" ").append("|");

        return sb.toString();

    }

    /**
     * 文件首行
     *
     * @return
     */
    private String getFileFirstLine() {

        // 文件首行
        StringBuilder fileFirstLine = new StringBuilder("H").append("|");
        // 流水号
        fileFirstLine.append(StringUtils.remove(UUID.randomUUID().toString(), "-")).append("|");
        // 合作方标识
        fileFirstLine.append(BobankRepayGenerateService.COOPERATE_ID).append("|");
        // 文件名
        String dateTime = DateUtils.dateToString(new Date(), "yyyyMMdd");
        fileFirstLine.append(StringUtils.join("001", "_", BobankRepayGenerateService.COOPERATE_ID, "_", dateTime, "_", "D002", ".txt")).append("|");
        // 文件类型
        fileFirstLine.append("D002").append("|");
        // 还款总笔数
        fileFirstLine.append(BobankFileAnalysisProcess.TOTAL_COUNT_FLAG).append("|");
        // 还款总金额
        fileFirstLine.append(BobankFileAnalysisProcess.TOTAL_AMOUNT_FLAG).append("|");
        // 请求执行日期,yyyymmdd
        fileFirstLine.append(dateTime).append("|");
        // 执行开始时间, yyyymmddHHMMSS
        fileFirstLine.append(" ").append("|");
        // 执行结束时间，yyyymmddHHMMSS
        fileFirstLine.append(" ").append("|");
        // 扩展字段(当前贷款余额)注释 1
//        当前贷款余额为我行处理结束合作方当日所有还款后(包括提前还款、理赔/
//                代偿、文件还款)的，实时贷款余额数据。
//        当前贷款余额计算方法:每日 23:55 合作方应确认剩余 5 分钟系统不再授信客户
//        还款及贷款放款业务，并在此区间内统计截止当日时刻所有已发生的借款应 还剩余本金的总和，记为当前贷款余额，并落库存储，待 D+1 日存入还款 明细文件的指定字段中
        fileFirstLine.append(BobankFileAnalysisProcess.LAST_TOTAL_PRINCIPAL_FLAG).append("|");
        // 扩展字段
        fileFirstLine.append(" ").append("|");

        return fileFirstLine.toString();
    }

    /**
     * 文件尾行
     *
     * @return
     */
    private String getFileEndLine() {

        // 文件尾行
        StringBuilder fileEndLine = new StringBuilder("F").append("|");
        // 还款总笔数
        fileEndLine.append(BobankFileAnalysisProcess.TOTAL_COUNT_FLAG);

        return fileEndLine.toString();
    }

}
