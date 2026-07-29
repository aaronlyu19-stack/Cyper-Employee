package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.detail.ajtrust;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.mapper.RepayDetailLogMapper;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.detail.AbstractRepayDetailAnalysisService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repaydetail.resolve.IRepayDetailResolveService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.ErrorResponse.REPAY_DETAIL_LOG_ERROR_CODE;
import static cn.caijiajia.fundcore.constant.ErrorResponse.REPAY_DETAIL_LOG_ERROR_MSG;

/**
 * 爱建代偿还款文件
 *
 * @author yuboyang
 * @date 2022/12/27
 */
@Service
@Slf4j
@SupportBank(BankEnum.AJTRUST)
public class AjtrustRepayDetailAnalysisService extends AbstractRepayDetailAnalysisService implements IRepayDetailResolveService {
    private static final String SPLIT_SYMBOL = "#";
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanMapper stagePlanMapper;
    @Autowired
    private RepayDetailLogService repayDetailLogService;

    private static final String SYMBOL = ",";

    @Override
    public List<String> getStagePlans(Date execDt) {
        List<RepayDetailLog> repayDetailLogs = getRepayPlan(execDt);
        return repayDetailLogs.stream().map(log -> log.getStageOrderNo() + "#" + log.getStageNo() + "#" + log.getId())
                .collect(Collectors.toList());
    }

    /**
     * 获取需要上传给资方的数据
     */
    private List<RepayDetailLog> getRepayPlan(Date execDt) {
        List<RepayDetailLog> repayDetailLogs = repayDetailLogService.queryRepayDetailByCreatedAt(execDt);
        List<RepayDetailLog> repayDetailLogList = repayDetailLogs.
                stream().filter(s -> getStagePlan(s.getStageOrderNo(), s.getStageNo())).collect(Collectors.toList());
        return repayDetailLogList;
    }

    private boolean getStagePlan(String stageOrderNo, Integer stageNo) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andIsMarginEqualTo(true)
                .andStageOrderNoEqualTo(stageOrderNo)
                .andStageNoEqualTo(stageNo)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
        return CollectionUtils.isNotEmpty(stagePlans);
    }

    @Override
    public String analysis(String bank, String evidence) {
        return null;
    }

    @Override
    public String analysis(String bank, String orderPlusStageNo, Map<String, Object> ext) {
        String[] orderAndStage = orderPlusStageNo.split(SPLIT_SYMBOL);
        if (orderAndStage.length != 3) {
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "错误的格式");
        }
        // 订单号
        String stageOrderNo = orderAndStage[0];
        // 还款计划期号
        int stageNo = Integer.parseInt(orderAndStage[1]);
        //ID
        Long repayLogId = Long.valueOf(Integer.parseInt(orderAndStage[2]));
        // 还款计划
        StagePlan stagePlan = stagePlanService.getStagePlan(stageOrderNo, stageNo);
        RepayPlanItemBo repayplan = repayPlanService.getRepayPlanByOrderNo(stageOrderNo, stageNo);
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        RepayDetailLog repayDetailLog = repayDetailLogService.getRepayDetailLogById(repayLogId);

        // 实还总金额
        BigDecimal repayAmount = new BigDecimal(repayDetailLog.getRealRepayAmount());
        // 实还本金
        BigDecimal actPrincipal = new BigDecimal(repayDetailLog.getPrinciple());
        // 实还利息
        BigDecimal actInterest = new BigDecimal(repayDetailLog.getInterest());
        // 实还罚息
        BigDecimal actPenalty = new BigDecimal(repayDetailLog.getFee());
        //还款日期
        Date date = repayDetailLog.getCreatedAt();
        if (stagePlan == null) {
            throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "还款计划不存在:" + stageOrderNo);
        }
        StringBuilder sb = new StringBuilder();
        //应还成分
        BigDecimal dueInterest = new BigDecimal(repayplan.getDueInterest());
        BigDecimal duePrincipal = new BigDecimal(repayplan.getDuePrincipal());
        BigDecimal duePenalty = new BigDecimal(repayplan.getDuePenalty());

        //订单号
        sb.append(stageOrder.getStageOrderNo()).append(SYMBOL);
        //还款金额
        sb.append(MoneyUtil.fen2Yuan(repayAmount)).append(SYMBOL);
        //实还本金
        sb.append(MoneyUtil.fen2Yuan(actPrincipal)).append(SYMBOL);
        //实还利息
        sb.append(MoneyUtil.fen2Yuan(actInterest)).append(SYMBOL);
        //还款日期
        sb.append(DateUtils.dateToString(date, DateStyle.YYYY_MM_DD)).append(SYMBOL);
        //还款期次
        sb.append(repayplan.getStageNo()).append(SYMBOL);
        //还款类型
        sb.append("0").append(SYMBOL);
        //还款模式
        sb.append("OC").append(SYMBOL);
        //实还逾期利息
        sb.append(MoneyUtil.fen2Yuan(actPenalty)).append(SYMBOL);
        // 应还本金
        sb.append(duePrincipal.movePointLeft(2)).append(SYMBOL);
        //应还利息
        sb.append(dueInterest.movePointLeft(2)).append(SYMBOL);
        // 应还逾期利息
        sb.append(duePenalty.movePointLeft(2)).append(SYMBOL);
        //订单状态
        if (Objects.equals(stagePlan.getFundStatus(), "PAY_OFF") && Objects.equals(stagePlan.getHbStatus(), "PAY_OFF")) {
            sb.append("0");
        } else {
            sb.append("1");
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("totalAmt", repayAmount);
        jsonObject.put("analysis", sb.toString());
        return jsonObject.toJSONString();
    }
}
