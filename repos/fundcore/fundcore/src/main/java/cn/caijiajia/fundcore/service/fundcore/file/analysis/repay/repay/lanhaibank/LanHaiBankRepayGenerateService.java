package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repay.lanhaibank;

import cn.caijiajia.cardengine.common.resp.DefaultDebitCardResp;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.RepayTypeEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.service.fundcore.common.*;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repay.AbstractRepayAnalysisService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.pipeline.v2.file.lanhaibank.LanHaiBankFileAnalysisProcess;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 还款文件，正常还，D002
 *
 * @Author wuhw
 * @Date 2022-05-04 16:38
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(BankEnum.LANHAIBANK)
public class LanHaiBankRepayGenerateService extends AbstractRepayAnalysisService {

    private static final String SPLIT_SYMBOL = "#";
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private LoanIncomeInfoService loanIncomeInfoService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private Configs configs;
    @Autowired
    private ObtainCardService obtainCardService;

    private String cooprateId;

    @Override
    public String analysis(String bank, String evidence) {
        return null;
    }

    @Override
    public String analysis(String bank, String orderPlusStageNo ,Map<String,Object> ext) {

        if (LanHaiBankFileAnalysisProcess.FILE_FIRST_FLAG.equals(orderPlusStageNo)) {
            // 文件首行
            return getFileFirstLine(ext.get("fileDate").toString());
        }

        if (LanHaiBankFileAnalysisProcess.FILE_END_FLAG.equals(orderPlusStageNo)) {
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

        // 订单
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        TransLog log = transLogService.findTransLogByBizSerial(loanIncomeInfoLogList.get(0).getBizSeiral());

        StringBuilder sb = new StringBuilder();
        // 数据行
        sb.append("D").append("|");
        // 合作方标识 - 固定值
        sb.append(cooprateId).append("|");
        // 借据号
        sb.append(plan.getLoanReceiptNo()).append("|");
        // 还款日期，格式：yyyyMMdd
        sb.append(ext.get("fileDate").toString()).append("|");
        // 还款期次
        sb.append(plan.getStageNo()).append("|");
        // 还款总金额
        sb.append(MoneyUtil.fen2Yuan(plan.getTotalAmount())).append("|");
        // 还款流水号
//        String transSerino = IdUtil.getSnowflake(1,1).nextIdStr();
        String transSerino = log.getBizSerial() + "-" + stageNo;
        sb.append(String.join("","LHD002", transSerino)).append("|");
        // 逾期标识，1-正常还款 2-逾期还款，宽限期内还款属于正常还款
        sb.append("1").append("|");
        // 还款本金
        sb.append(MoneyUtil.fen2Yuan(plan.getPrincipal())).append("|");
        // 还款利息
        sb.append(MoneyUtil.fen2Yuan(plan.getInterest())).append("|");
        // 还款罚息和服务费
        sb.append(MoneyUtil.fen2Yuan(plan.getDamageFee())).append("|");

        if (RepayTypeEnum.ONLINE.name().equals(log.getSubTransType())) {
            // 扣款卡号
            sb.append(log.getCardNo()).append("|");
            CardVo cardInfo = obtainCardService.getCardInfo(log.getCardNo());
            // 扣款卡号归属行名称
            String bankName = cardInfo !=null ? cardInfo.getBankName() : "未知";
            sb.append(bankName).append("|");
        } else {
            // 扣款卡号
            sb.append(order.getLendCardNo()).append("|");
            CardVo cardInfo = obtainCardService.getCardInfo(order.getLendCardNo());
            // 扣款卡号归属行名称
            String bankName = cardInfo !=null ? cardInfo.getBankName() : "未知";
            sb.append(bankName).append("|");
        }
        return sb.toString();
    }

    /**
     * 文件首行
     *
     * @return
     * @param fileDate
     */
    private String getFileFirstLine(String fileDate) {
        Map<String, Object> map = configs.getBankProperties().get("LANHAIBANK");
        cooprateId = map.getOrDefault("cooprateId","").toString();
        // 文件首行
        StringBuilder fileFirstLine = new StringBuilder("H").append("|");
        // 流水号
        fileFirstLine.append(StringUtils.remove(UUID.randomUUID().toString(), "-")).append("|");
        // 合作方标识
        fileFirstLine.append(cooprateId).append("|");
        // 文件名
        fileFirstLine.append(StringUtils.join("001", "_", cooprateId, "_", fileDate, "_", "D002", ".txt")).append("|");
        // 文件类型
        fileFirstLine.append("D002").append("|");
        // 还款总笔数
        fileFirstLine.append(LanHaiBankFileAnalysisProcess.TOTAL_COUNT_FLAG).append("|");
        // 还款总金额
        fileFirstLine.append(LanHaiBankFileAnalysisProcess.TOTAL_AMOUNT_FLAG).append("|");
        // 请求执行日期,yyyymmdd
        fileFirstLine.append(fileDate).append("|");
        // 执行开始时间, yyyymmddHHMMSS
        fileFirstLine.append("|");
        // 执行结束时间，yyyymmddHHMMSS
        fileFirstLine.append("|");
        // 扩展字段(当前贷款余额)注释 1
//        当前贷款余额为我行处理结束合作方当日所有还款后(包括提前还款、理赔/
//                代偿、文件还款)的，实时贷款余额数据。
//        当前贷款余额计算方法:每日 23:55 合作方应确认剩余 5 分钟系统不再授信客户
//        还款及贷款放款业务，并在此区间内统计截止当日时刻所有已发生的借款应 还剩余本金的总和，记为当前贷款余额，并落库存储，待 D+1 日存入还款 明细文件的指定字段中
        fileFirstLine.append("|");
        // 扩展字段
        fileFirstLine.append(LanHaiBankFileAnalysisProcess.TOTAL_PRINCIPAL_FLAG);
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
        fileEndLine.append(LanHaiBankFileAnalysisProcess.TOTAL_COUNT_FLAG);

        return fileEndLine.toString();
    }

}
