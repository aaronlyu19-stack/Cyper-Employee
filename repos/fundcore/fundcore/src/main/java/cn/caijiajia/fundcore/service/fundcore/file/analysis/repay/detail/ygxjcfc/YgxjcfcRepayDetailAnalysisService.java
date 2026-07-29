package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.detail.ygxjcfc;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.RepayDetailLog;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.resource.ResourceMappingTool;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.detail.AbstractRepayDetailAnalysisService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.sunline.feignclient.constants.SubBnpTypeEnum;
import cn.sunline.feignclient.model.tnq.LoanSubBnpNewItemFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Created by huangshimin on 2021-06-03.
 */
@Service
@SupportBank(value = BankEnum.YGXJCFC)
public class YgxjcfcRepayDetailAnalysisService extends AbstractRepayDetailAnalysisService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private RepayDetailLogService repayDetailLogService;
    @Autowired
    private ResourceMappingTool resourceMappingTool;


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
        String stageOrderNo = orderAndStage[0];
        // 还款计划期号
        int stageNo = Integer.parseInt(orderAndStage[1]);

        // 还款计划
        StagePlan stagePlan = stagePlanService.getStagePlan(stageOrderNo, stageNo);
        if (stagePlan == null) {
            throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "还款计划不存在:" + stageOrderNo);
        }

        // 订单信息
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        if (order == null) {
            throw new CjjClientException(ErrorResponse.NOT_FOUND_STAGE_ORDER_CODE, ErrorResponse.NOT_FOUND_STAGE_ORDER_MSG);
        }

        // 查找还款记录的金额
        List<RepayDetailLog> repayDetailLogs = repayDetailLogService.queryRepayDetailLogByOrderNoAndStageNo(stageOrderNo, stageNo);

        Date fileDate = (Date) ext.get("fileDate");
        String fileDateStr = DateUtils.dateToString(fileDate, DateStyle.YYYY_MM_DD);

        // 实还总金额
        Integer repayAmount = repayDetailLogs.stream().mapToInt(RepayDetailLog::getRealRepayAmount).sum();
        // 实还本金
        Integer principle = repayDetailLogs.stream().mapToInt(RepayDetailLog::getPrinciple).sum();
        // 实还利息
        Integer interest = repayDetailLogs.stream().mapToInt(RepayDetailLog::getInterest).sum();
        // 实还罚息
        Integer penaltyFee = repayDetailLogs.stream().mapToInt(RepayDetailLog::getFee).sum();
        // 其他费用
        Integer fee = repayAmount - (penaltyFee + principle + interest);

        //36资金包贷后费用传24部分
        if (order.getAssetId().contains("36")) {
            List<LoanTermNewItemFeignV2> termList = resourceMappingTool.getTermList(order.getUid(), order.getStageOrderNo());
            fee = getBnpOriSchAmt_D(SubBnpTypeEnum.GUARANTEE_FEE_IN, termList.get(stageNo-1));
            repayAmount = principle + interest + penaltyFee + fee;
        }

        StringBuilder builder = new StringBuilder();

        // 客户来源（合作方）
        builder.append("SHH001").append("|+|");
        // 用信审批申请编号
        builder.append(order.getTransSerial()).append("|+|");
        // 交易流水号
        builder.append(stagePlan.getStagePlanNo()).append("|+|");
        // 结算日期
        builder.append(DateUtils.dateToString(stagePlan.getHbRepaidTime(), DateStyle.YYYYMMDD)).append("|+|");
        // 期序
        builder.append(stageNo).append("|+|");
        // 应还日期
        builder.append(DateUtils.dateToString(stagePlan.getRepayDate(), DateStyle.YYYYMMDD)).append("|+|");
        // 实际还款日期
        builder.append(DateUtils.dateToString(stagePlan.getHbRepaidTime(), DateStyle.YYYYMMDD)).append("|+|");
        // 实际还款时间
        builder.append(DateUtils.dateToString(stagePlan.getHbRepaidTime(), DateStyle.HHMMSS)).append("|+|");
        // 还款类型
        builder.append("6").append("|+|");
        // 还款后本期状态
        builder.append("3").append("|+|");
        // 抵扣劵抵扣扣金额
        builder.append("0|+|");
        // 折扣利息金额
        builder.append("0|+|");
        // 折扣罚息金额
        builder.append("0|+|");
        // 折扣费用金额
        builder.append("0|+|");
        // 实际还款金额
        builder.append(MoneyUtil.fen2Yuan(repayAmount)).append("|+|");
        // 本金发生额
        builder.append(MoneyUtil.fen2Yuan(principle)).append("|+|");
        // 利息发生额
        builder.append(MoneyUtil.fen2Yuan(interest)).append("|+|");
        // 罚息发生额
        builder.append(MoneyUtil.fen2Yuan(penaltyFee)).append("|+|");
        // 复利发生额
        builder.append("0|+|");
        // 费用发生额
        builder.append(MoneyUtil.fen2Yuan(fee)).append("|+|");
        // 文件日期
        builder.append(fileDateStr);


        JSONObject jsonObject = new JSONObject();
        jsonObject.put("totalAmt", repayAmount);
        jsonObject.put("analysis", builder.toString());
        return jsonObject.toJSONString();
    }


    /**
     * 获取loancore 双保费原始担保费
     *
     * @param bnpType
     * @param term
     * @return
     */
    private Integer getBnpOriSchAmt_D(SubBnpTypeEnum bnpType, LoanTermNewItemFeignV2 term) {
        return Optional.ofNullable(getBnp_D(bnpType.toString(), term))
                .map(LoanSubBnpNewItemFeign::getOrigSchdAmt)
                .orElse(0);
    }

    /**
     * 获取loancore 原始担保费
     *
     * @param bnpType
     * @param term
     * @return
     */
    private LoanSubBnpNewItemFeign getBnp_D(String bnpType, LoanTermNewItemFeignV2 term) {
        if (term == null || CollectionUtils.isEmpty(term.getBnpList())) {
            return null;
        }
        return term.getSubBnpList().stream()
                .filter(bnp -> bnp.getBnpType().equals(bnpType))
                .findFirst()
                .orElse(null);

    }

}
