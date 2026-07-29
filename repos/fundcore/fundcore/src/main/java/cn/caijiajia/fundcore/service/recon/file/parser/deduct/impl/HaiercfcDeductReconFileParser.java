package cn.caijiajia.fundcore.service.recon.file.parser.deduct.impl;

import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.haiercfc.HaiercfcDeductService;
import cn.caijiajia.fundcore.service.pipeline.v2.repay.haiercfc.HaiercfcBatchDeductProcess;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.ReconContext;
import cn.caijiajia.fundrecon.service.recon.file.parse.parser.deduct.IDeductReconFileParser;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import static java.util.stream.Collectors.toList;

/**
 * Created by huangshimin on 2021-09-14.
 */
@Slf4j
@Component
@SupportBankRecon(value = BankEnum.HAIERCFC)
public class HaiercfcDeductReconFileParser implements IDeductReconFileParser {

    private static final List<String> REPAY_TYPE = Lists.newArrayList("批扣", "线下客服还款");

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private HaiercfcDeductService haiercfcDeductService;

    /**
     * 扣款流水对账
     *
     * @param curLine 文件内容
     * @param context 对账上下文
     * @return 解析结果
     */
    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {
        List<String> item = Splitter.on("<#>").splitToList(curLine);

        String repayType = item.get(1);

        if (REPAY_TYPE.contains(repayType)) {
            // 当前期数
            Integer stageNo = Integer.valueOf(item.get(13));

            if (stageNo == null) {
                log.warn("海尔还款对账期数为空:{}", curLine);
                return null;
            }
            // 业务申请编号
            String applyNo = item.get(0);
            // 借据号
            String loanNo = item.get(2);
            // 还款类型
            String setlMode = item.get(4);
            // 还款日期
            String repayDate = item.get(5);
            // 还款金额
            Integer repayAmt = MoneyUtil.yuan2Fen(new BigDecimal(item.get(7)));
            // 还款本金
            Integer repayPrincipal = MoneyUtil.yuan2Fen(new BigDecimal(item.get(8)));
            // 还款利息
            Integer repayInterest = MoneyUtil.yuan2Fen(new BigDecimal(item.get(9)));
            // 已还费用
            Integer repayFee = MoneyUtil.yuan2Fen(new BigDecimal(item.get(10)));
            // 还款罚息
            Integer repayPenalty = MoneyUtil.yuan2Fen(new BigDecimal(item.get(11)));


            StageOrder order = stageOrderService.getStageOrderLoanReceiptNo(loanNo);

            List<TransLog> transLogs = transLogService.selectTransLogs(buildTransExample(order));
            if (CollectionUtils.isNotEmpty(transLogs)) {
                List<Integer> curStageNos = new ArrayList<>();
                transLogs.forEach(transLog -> curStageNos.addAll(IntStream.range(transLog.getBeginStage(), transLog.getEndStage() + 1)
                        .boxed().collect(toList())));

                if (!curStageNos.contains(stageNo)) {
                    Map<String, String> repayExts = Maps.newHashMap();
                    repayExts.put("repayType", repayType);

                    RepayResult repayResult = RepayResult.builder()
                            .repayStagePlanList(buildPlans(order, setlMode, stageNo))
                            .repayTime(DateUtils.stringToDate(repayDate, DateStyle.YYYYMMDD))
                            .status(StatusEnum.UNKNOWN)
                            .repayExts(repayExts)
                            .repayAmount(Long.valueOf(repayAmt))
                            .build();
                    haiercfcDeductService.deductHandle(repayResult);
                }
            }
        }

        return null;

    }

    private List<RepayResult.RepayStagePlan> buildPlans(StageOrder order, String setlMode, Integer stageNo) {
        return null;
    }

    private TransLogExample buildTransExample(StageOrder order) {
        TransLogExample transLogExample = new TransLogExample();
        TransLogExample.Criteria criteria = transLogExample.createCriteria().andStageOrderNoEqualTo(order.getStageOrderNo())
                .andTransTypeEqualTo(TransType.BATCH_DEDUCT.name())
                .andResultEqualTo(StatusEnum.SUCCESS.name());
        if (transLogService.getCommonSwitch()) {
            criteria.andBankEqualTo(order.getFund());
        }
        return transLogExample;
    }
}
