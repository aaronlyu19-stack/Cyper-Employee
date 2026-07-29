package cn.caijiajia.fundcore.job.repay.bank.rizhaobank;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.common.SingleAssembleResult;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.BankPlanStatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.detail.AbstractRepayDetailAnalysisService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.toList;

@Slf4j
@Service
@SupportBank(BankEnum.RIZHAOBANK)
public class RizhaoRepayDetailAnalysisService extends AbstractRepayDetailAnalysisService {

    private static final String SPLIT_SYMBOL = "#";
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private TransLogService transLogService;


    @Override
    public List<String> getSourceData(String bank, Date executeDate) {
        List<TransLog> transLogs = getRepayPlans(bank, executeDate);
        return transLogs.stream().map(transLog ->
                        transLog.getStageOrderNo() + SPLIT_SYMBOL + transLog.getBeginStage())
                .collect(toList());
    }

    /**
     * 获取还款信息
     *
     * @param bank
     * @param execDt
     * @return
     */
    public List<TransLog> getRepayPlans(String bank, Date execDt) {
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andResultEqualTo(TransResultStatus.SUCCESS.toString())
                .andTransTypeIn(Lists.newArrayList(TransType.INCOME.name(), TransType.REPAY.name()))
                .andMerchDateEqualTo(execDt)
                .andBankEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        List<TransLog> transLogs = transLogService.selectTransLogs(transLogExample);
        log.info("资方{}--DefaultRepayFileResolveService还款明细文件:{}", bank, JSON.toJSONString(transLogs));
        return transLogs;
    }


    @Override
    public String analysis(String bank, String orderPlusStageNo) {
        String[] orderAndStage = orderPlusStageNo.split(SPLIT_SYMBOL);
        if (orderAndStage.length != 2) {
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "错误的格式");
        }
        // 订单号
        String stageOrderNo = orderAndStage[0];
        // 分期号
        int stageNo = Integer.parseInt(orderAndStage[1]);
        // 还款计划
        StagePlan stagePlan = stagePlanService.getStagePlansWithBlobs(stageOrderNo, stageNo);
        if (stagePlan == null) {
            throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "还款计划不存在:" + stageOrderNo);
        }
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        if (stageOrder == null) {
            throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "订单不存在:" + stageOrderNo);
        }
        String extraParam = stagePlan.getExtraParam();
        JSONObject extraParamObject = (JSONObject) JSONObject.parse(extraParam);
        TransLog translog = null;
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andStageOrderNoEqualTo(stageOrderNo)
                .andTransTypeIn(Lists.newArrayList(TransType.INCOME.name(), TransType.REPAY.name()))
                .andResultEqualTo(TransResultStatus.SUCCESS.toString())
                .andBeginStageLessThanOrEqualTo(stageNo)
                .andEndStageGreaterThanOrEqualTo(stageNo);
        translog = transLogService.selectTransLogsWithBlobs(transLogExample).get(0);
        if (translog == null) {
            throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "translog记录不存在:" + stageOrderNo);
        }
        JSONObject respInfo = JSON.parseObject(translog.getRespInfo());
        String repayNo = respInfo.getString("repayNo");
        Integer principal = getPrincipal(translog);
        StringBuilder sb = new StringBuilder();
        // 借据号
        sb.append(stagePlan.getLoanReceiptNo()).append("|");
        // 资方还款流水号
        sb.append((translog.getSerialNo().startsWith("RIZHAORE") ? repayNo : translog.getSerialNo())).append("|");
        // 还款期次
        sb.append(stagePlan.getStageNo()).append("|");
        // 还款日期
        sb.append(DateUtils.dateToString(translog.getMerchDate(), DateStyle.YYYYMMDD)).append("|");
        // 还款金额
        sb.append(MoneyUtil.fen2Yuan(translog.getAmount())).append("|");
        // 还款本金
        sb.append(MoneyUtil.fen2Yuan(principal)).append("|");
        // 还款利息
        sb.append(stagePlan.getInterest() == 0 ? "0.00" : MoneyUtil.fen2Yuan(Math.subtractExact(translog.getAmount(), principal))).append("|");
        // 还款罚息
        sb.append(stagePlan.getDamageFee() == 0 ? "0.00" : MoneyUtil.fen2Yuan(getDamageFee(translog))).append("|");
        // 还款费用
        sb.append("0.00").append("|");
        Boolean isSettle = settleAdvanceByTransLog(translog, stageOrder);
        // 还款类型 (提前结清传2 其余传1)
        if (isSettle) {
            sb.append("2").append("|");
        } else {
            sb.append("1").append("|");
        }
        // 备用字段
        sb.append("|");
        // 担保费
        sb.append(getWarrantyFee(translog,extraParamObject,isSettle)).append("|");
        // 线上线下还款标识 线上传ONLINE /线下传OFFLINE
        sb.append(getRepayMode(translog)).append("|");
        // 数禾的还款流水号
        sb.append(translog.getSerialNo().startsWith("RIZHAORE") ? translog.getSerialNo() : "");
        SingleAssembleResult singleAssembleResult = SingleAssembleResult.builder().totalAmount(MoneyUtil.fen2Yuan(translog.getAmount())).contentList(Collections.singletonList(sb.toString())).build();
        return JSONObject.toJSONString(singleAssembleResult);
    }

    @Override
    public String analysis(String bank, String orderPlusStageNo, Map<String, Object> ext) {
        return null;
    }

    @Override
    public String assembleFileHead(FileTransferBo fileTransferBo) {
        return getFileFirstLine(fileTransferBo);
    }

    /**
     * 文件首行
     *
     * @param fileTransferBo
     * @return
     */
    private String getFileFirstLine(FileTransferBo fileTransferBo) {
        // 文件首行
        StringBuilder fileFirstLine = new StringBuilder();
        // 总记录
        fileFirstLine.append(fileTransferBo.getContentLineNum()).append("|");
        // 总金额
        fileFirstLine.append(fileTransferBo.getTotalAmount());
        return fileFirstLine.toString();
    }

    /**
     * 计算本金
     *
     * @param transLog
     * @return
     */
    private Integer getPrincipal(TransLog transLog) {
        String stageOrderNo = transLog.getStageOrderNo();
        int principal = 0;
        for (int i = transLog.getBeginStage(); i <= transLog.getEndStage(); i++) {
            StagePlan stagePlan = stagePlanService.getStagePlan(stageOrderNo, i);
            principal += stagePlan.getPrincipal();
        }
        return principal;

    }

    /**
     * 计算罚息
     *
     * @param transLog
     * @return
     */
    private Integer getDamageFee(TransLog transLog) {
        String stageOrderNo = transLog.getStageOrderNo();
        int damageFee = 0;
        for (int i = transLog.getBeginStage(); i <= transLog.getEndStage(); i++) {
            StagePlan stagePlan = stagePlanService.getStagePlan(stageOrderNo, i);
            damageFee += stagePlan.getDamageFee();
        }
        return damageFee;

    }


    /**
     * 是否提前结清
     *
     * @param
     * @return
     */
    public Boolean settleAdvanceByTransLog(TransLog transLog, StageOrder stageOrder) {
        Integer stageNo = transLog.getEndStage();
        StagePlan lastStagePlan = stagePlanService.getStagePlan(stageOrder.getStageOrderNo(), stageNo);
        if (BankPlanStatusEnum.LENDING.name().equals(lastStagePlan.getHbStatus())) {
            return false;
        }
        return stageNo.equals(stageOrder.getTotalStage()) &&
                stagePlanService.isRepayAdvanceAfterRepayByHb(lastStagePlan);
    }

    /**
     * 计算担保费
     *
     * @param transLog
     * @return
     */
    private BigDecimal getWarrantyFee(TransLog transLog, JSONObject extraParamObject, Boolean isSettle) {
        if (!TransType.REPAY.name().equals(transLog.getTransType())) {
            return new BigDecimal(0);
        }
        if (isSettle) {
            Integer beginStage = transLog.getBeginStage();
            StagePlan stagePlan = stagePlanService.getStagePlansWithBlobs(transLog.getStageOrderNo(), beginStage);
            String extraParam = stagePlan.getExtraParam();
            extraParamObject = (JSONObject) JSONObject.parse(extraParam);
        }
        return MoneyUtil.fen2Yuan((Integer) extraParamObject.get("shuheAmount"));

    }
    public String getRepayMode(TransLog transLog) {
        if (TransType.REPAY.name().equals(transLog.getTransType())) {
            return "ONLINE";
        }
        return transLog.getSubTransType();
    }

}
