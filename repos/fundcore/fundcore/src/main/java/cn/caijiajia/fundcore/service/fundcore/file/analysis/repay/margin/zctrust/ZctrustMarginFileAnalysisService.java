package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.margin.zctrust;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.afterloan.StandRepayDetailLogBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.SingleAssembleResult;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.RepayPlanExample;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.DebtTransferLabelEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.margin.AbstractMarginFileAnalysisService;
import cn.caijiajia.fundcore.service.standard.afterloan.FundStandRepayDetailLogService;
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

import java.util.*;

/**
 *  中诚信托 代偿后还款文件 
 *  @auth  ：majc 
 *  @date  ：2025/7/7
 **/
@Slf4j
@Service
@SupportBank(value = BankEnum.ZCTRUST)
public class ZctrustMarginFileAnalysisService extends AbstractMarginFileAnalysisService {


    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private FundStandRepayDetailLogService fundStandRepayDetailLogService;
    @Autowired
    private RepayPlanService repayPlanService;


    /**
     * 根据银行和执行日期获取源数据
     *
     * @param bank 银行名称，用于筛选还款计划
     * @param executeDate 执行日期，用于筛选还款计划
     * @return 返回包含源数据的字符串列表，如果无数据则返回null
     */
    @Override
    public List<String> getSourceData(String bank, Date executeDate) {
        RepayPlanExample repayPlanExample = new RepayPlanExample();
        repayPlanExample.createCriteria().andFundEqualTo(bank)
                .andHbRepaidTimeBetween(new DateTime(executeDate).withTimeAtStartOfDay().toDate(), new DateTime(executeDate).plusDays(1).withTimeAtStartOfDay().toDate())
                .andHbStatusEqualTo(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode())
                .andActualLabelEqualTo(ClearingRepayLabelEnum.COMPENSATORY.getCode())
                .andDebtTransferLabelEqualTo(DebtTransferLabelEnum.TRANSFER_IN.name());
        List<RepayPlanItemBo> repayPlanItemBos = repayPlanService.listBlobByExample(repayPlanExample);
        if (CollectionUtils.isEmpty(repayPlanItemBos)) {
            return null;
        }
        List<String> contentList = new ArrayList<>();
        repayPlanItemBos.stream().forEach(repayPlanItemBo -> {
            try {
                StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(repayPlanItemBo.getStageOrderNo());
                if (stageOrder == null) {
                    throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "订单不存在:" + repayPlanItemBo.getStageOrderNo());
                }
                StandRepayDetailLogBo standRepayDetailLog = fundStandRepayDetailLogService.getStandRepayDetailLog(stageOrder.getStageOrderNo(), repayPlanItemBo.getStageNo());

                StringBuilder stringBuilder = new StringBuilder();
                // 业务日期
                appendLine(DateUtils.dateToString(executeDate, DateStyle.YYYYMMDD), stringBuilder);
                // 借据号
                appendLine(stageOrder.getLoanReceiptNo(), stringBuilder);
                // 期次
                appendLine(repayPlanItemBo.getStageNo().toString(), stringBuilder);
                // 交易时间
                appendLine(DateUtils.dateToString(repayPlanItemBo.getHbRepaidTime(), DateStyle.YYYY_MM_DD_HH_MM_SS), stringBuilder);
                // 交易流水号
                appendLine(UUID.randomUUID().toString(), stringBuilder);
                // 本金
                appendLine(MoneyUtil.fen2YuanString(repayPlanItemBo.getDuePrincipal()), stringBuilder);
                // 利息
                appendLine(MoneyUtil.fen2YuanString(repayPlanItemBo.getDueInterest()), stringBuilder);
                // 本罚
                appendLine("0", stringBuilder);
                // 利罚
                appendLine("0", stringBuilder);
                // 其他费用
                appendLine("0", stringBuilder);
                // 本金 实收
                appendLine(MoneyUtil.fen2YuanString(standRepayDetailLog.getActualRepaidPrincipal()), stringBuilder);
                // 利息 实收
                appendLine(MoneyUtil.fen2YuanString(standRepayDetailLog.getActualRepaidInterest()), stringBuilder);
                // 本罚 实收
                appendLine("0", stringBuilder);
                // 利罚 实收
                appendLine("0", stringBuilder);
                // 其他费用 实收
                appendLine("0", stringBuilder);
                // 还款账户开户机构
                appendLine( "", stringBuilder);
                // 还款账户编号
                appendLine( "", stringBuilder);
                // 还款账户类型
                // 1：银行卡还款
                // 2：支付机构账户还款
                appendLine( "", stringBuilder);
                // 还款方式 1：线上  2：线下
                appendLine("", stringBuilder);
                // 扩展字段 1
                appendLine("", stringBuilder);
                // 扩展字段 2 因为是空，所以无需 append
                // stringBuilder.append("")
                contentList.add(stringBuilder.toString());
            } catch (CjjServerException e) {
                log.warn("ZctrustMarginFileAnalysisService,{}",JSONObject.toJSONString(repayPlanItemBo),e);
                throw e;
            }

        });

        SingleAssembleResult singleAssembleResult = SingleAssembleResult.builder().contentList(contentList).build();
        return Arrays.asList(JSONObject.toJSONString(singleAssembleResult));
    }

    /**
     * 追加行
     * @param str 字符串
     * @param stringBuilder 字符串构建器
     */
    private static void appendLine(String str, StringBuilder stringBuilder) {
        stringBuilder.append(str).append("|");
    }

    @Override
    public String analysis(String bank, String evidence) {
        return evidence;
    }
}
























