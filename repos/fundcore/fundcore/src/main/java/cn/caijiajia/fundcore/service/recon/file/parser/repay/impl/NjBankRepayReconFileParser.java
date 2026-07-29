package cn.caijiajia.fundcore.service.recon.file.parser.repay.impl;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.AbstractClearingRepayReconHandler;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.ReconContext;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import static java.util.stream.Collectors.toList;

/**
 * Created by huangshimin on 2022-07-01.
 */
@Slf4j
@Component
@SupportBankRecon(value = BankEnum.NJBANK)
public class NjBankRepayReconFileParser extends AbstractClearingRepayReconHandler {

    @Autowired
    private TransLogService transLogService;
    @Autowired
    private StagePlanMapper stagePlanMapper;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;

    @Override
    public List<JSONObject> parse(String fileStr, ReconContext reconContext) {
        List<JSONObject> objects = new ArrayList<>();
        try {
            String[] strArr = fileStr.split("\\|");
            if (strArr.length > 7 && strArr[0].equals("D") && strArr[1].contains("FMNJRE") && "S".equals(strArr[6])) {
                TransLog log = transLogService.selectTransLogBySerialNo(strArr[1]);
                StageOrder order = stageOrderService.getStageOrderLoanReceiptNo(strArr[3]);

                if (log == null || TransType.BUY_BACK.name().equals(log.getTransType()) || order.getAssetId().contains("LHHK")) return objects;

                if (!log.getBeginStage().equals(log.getEndStage())) {
                    splitSettlePlan(objects, order, log.getBeginStage(), log.getEndStage(), DateUtils.dateToString(log.getMerchDate(), DateStyle.YYYY_MM_DD), strArr, fileStr);
                } else {
                    StagePlan plan = stagePlanService.getStagePlanByStage(log.getStageOrderNo(), log.getBeginStage());
                    // 这边防止灵活还款的部分还款导致了，资方状态变为结清
                    if (StagePlanStatusEnum.PAY_OFF.name().equals(plan.getFundStatus())) {
                        Integer repayAmount = MoneyUtil.yuan2Fen(strArr[5]);
                        RepayReconInfo param = RepayReconInfo.builder()
                                .transId(strArr[3])
                                .reconType(ReconType.REPAY.name())
                                .stage(String.valueOf(log.getBeginStage()))
                                .transDate(DateUtils.dateToString(log.getMerchDate(), DateStyle.YYYY_MM_DD))
                                .totalAmount(new BigDecimal(repayAmount))
                                .transStatus("S".equals(strArr[6]) ? TransResultStatus.SUCCESS : TransResultStatus.FAILED)
                                .actualRepaidPrincipal(plan.getPrincipal())
                                .actualRepaidInterest(plan.getInterest())
                                .actualRepaidPenalty(repayAmount - plan.getPrincipal() - plan.getInterest())
                                .originData(fileStr)
                                .build();
                        objects.add(JSONObject.parseObject(JSONObject.toJSONString(param)));
                    }
                }
            }
        } catch (Exception e) {
            log.warn("南京银行对账文件解析失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, String.format("解析南京银行还款对账文件失败：%s", fileStr));

        }


        return objects;
    }

    private void splitSettlePlan(List<JSONObject> objects, StageOrder order, Integer begin, Integer end, String repayDate, String[] strArr, String fileStr) {
        Integer totalAmt = MoneyUtil.yuan2Fen(strArr[5]);
        String stageOrderNo = order.getStageOrderNo();
        List<StagePlan> stagePlans = querySettlePlans(stageOrderNo, begin, end);
        for (int i = 0; i < stagePlans.size(); i++) {
            StagePlan plan = stagePlans.get(i);
            RepayReconInfo param = RepayReconInfo.builder()
                    .transId(order.getLoanReceiptNo())
                    .reconType(ReconType.REPAY.name())
                    .stage(String.valueOf(plan.getStageNo()))
                    .transDate(repayDate)
                    .totalAmount(begin.equals(plan.getStageNo()) ? new BigDecimal(totalAmt) : new BigDecimal(plan.getPrincipal()))
                    .actualRepaidPrincipal(plan.getPrincipal())
                    .actualRepaidInterest(begin.equals(plan.getStageNo()) ? totalAmt - plan.getPrincipal() : 0)
                    .transStatus("S".equals(strArr[6]) ? TransResultStatus.SUCCESS : TransResultStatus.FAILED)
                    .originData(fileStr)
                    .build();
            totalAmt -= plan.getPrincipal();
            objects.add(JSONObject.parseObject(JSONObject.toJSONString(param)));
        }
    }

    private List<StagePlan> querySettlePlans(String stageOrderNo, Integer begin, Integer end) {
        List<Integer> curStageNos = IntStream.range(begin, end + 1)
                .boxed().collect(toList());
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andStageOrderNoEqualTo(stageOrderNo).andStageNoIn(curStageNos)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        stagePlanExample.setOrderByClause("stage_no desc");
        return stagePlanMapper.selectByExample(stagePlanExample);
    }

    /**
     * 判断是否为头部或尾部
     *
     * @param curLine
     * @return
     */
    @Override
    public boolean isHeadOrTail(String curLine) {
        List<String> stringList = Splitter.on("|").splitToList(curLine);
        if (stringList.size() == 2) {
            return true;
        }
        return false;
    }
}
