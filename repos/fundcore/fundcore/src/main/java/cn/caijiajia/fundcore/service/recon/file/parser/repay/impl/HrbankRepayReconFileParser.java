package cn.caijiajia.fundcore.service.recon.file.parser.repay.impl;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.service.fundcore.clearing.AbstractClearingRepayReconHandler;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.ReconContext;
import cn.caijiajia.fundrecon.bo.RepayReconInfo;
import cn.caijiajia.fundrecon.service.recon.file.parse.parser.repay.IRepayReconFileParser;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.aliyun.openservices.shade.com.google.common.collect.Lists;
import com.google.common.base.Splitter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * 华瑞银行放款对账
 */
@Slf4j
@Component
@SupportBankRecon(value = BankEnum.HRBANK)
public class HrbankRepayReconFileParser extends AbstractClearingRepayReconHandler implements IRepayReconFileParser {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private TransLogService transLogService;

    private static final String SPLIT = "|";
    private static final String SUCCESS = "S";

    /**
     * 0 - loanNo	        借据号	String
     * 1 - repayMode	    还款方式	String	1:线上    2:线下
     * 2 - repayType	    还款类型	String	N:正常还款  R:逾期还款  S:提前结清 A:提前还当期
     * 3-  repayStage	    还款期数	String	对于结清的传结清首期期次
     * 4 - repaySucDate	    还款成功时间	String	yyyy-MM-dd
     * 5 - repayAmout	    实还金额	String	单位：/分
     * 6 - repayPrincipal	实还本金	String	单位：/分
     * 7 - repayInterest	实还利息	String	单位：/分
     * 8 - repayStatus	    还款状态	String	S：成功    F：失败    未知
     */
    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {

        try {
            if (StringUtils.isBlank(curLine)) {
                return Collections.emptyList();
            }
            log.info("华瑞银行还款对账行内容：{}", curLine);

            List<String> args = Lists.newArrayList(Splitter.on(SPLIT).split(curLine));
            List<JSONObject> lists = Lists.newArrayList();
            // 处理状态
            String repayStatus = args.get(8);
            //还款失败交易剔除
            if (!Objects.equals(SUCCESS, repayStatus)) {
                return lists;
            }
            // 借据号
            String transId = args.get(0);
            StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(transId);
            if (Objects.isNull(stageOrder)) {
                return lists;
            }
            //还款总金额
            BigDecimal totalAmount = new BigDecimal(args.get(5));
            RepayReconInfo repayReconInfo = RepayReconInfo.builder()
                    .transId(transId)
                    .transDate(DateUtils.stringToString(args.get(3), DateStyle.YYYYMMDD))
                    .originData(curLine)
                    .transStatus(TransResultStatus.SUCCESS)
                    .reconType(context.getReconType())
                    //还款总金额
                    .totalAmount(totalAmount)
                    //还款期次数
                    .stage(args.get(3))
                    //实还本金
                    .actualRepaidPrincipal(getValut(args.get(6)))
                    //实还利息
                    .actualRepaidInterest(getValut(args.get(7)))
                    //实还罚息（资方收取本息，罚息为0）
                    .actualRepaidPenalty(0)
                    .build();

            //是否结清 N:正常还款  R:逾期还款  S:提前结清 A:提前还当期
            String repayType = args.get(2);
            if (StringUtils.equals("S", repayType)) {
                lists.addAll(splitRepayReconInfo(repayReconInfo, stageOrder));
            } else {
                lists.add(JSON.parseObject(JSON.toJSONString(repayReconInfo)));
            }
            return lists;
        }catch (Exception ex) {
            log.warn("华瑞银行对账文件逐行解析发生异常，curLine=[{}]", curLine, ex);
            throw new CjjServerException(ErrorResponse.RECON_ERR_CODE, "华瑞银行还款对账文件逐行解析发生异常");
        }

    }

    private Integer getValut(String val){
        return StringUtils.isEmpty(val) ? 0 : Integer.parseInt(val);
    }

    protected List<JSONObject> splitRepayReconInfo(RepayReconInfo repayReconInfo, StageOrder stageOrder) {
        String stageOrderNo = stageOrder.getStageOrderNo();
        List<RepayReconInfo> repayReconInfos = Lists.newArrayList();
        Integer beginStage = Integer.valueOf(repayReconInfo.getStage());
        // 查询订单的还款计划，并倒序排列
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(stageOrderNo, IntStream.rangeClosed(beginStage,
                stageOrder.getTotalStage()).boxed().collect(Collectors.toList()));
        //分期倒叙排列
        stagePlans.sort(Comparator.comparing(StagePlan::getStageNo).reversed());
        // 除首期的所有本金和
        int remainTotalPrincipal = stagePlans.stream().filter(v -> !Objects.equals(beginStage, v.getStageNo())).mapToInt(StagePlan::getPrincipal).sum();
        // 首期还款总额 = 总额 - 除首期的所有本金和
        BigDecimal beginTotalAmount = repayReconInfo.getTotalAmount().subtract(new BigDecimal(remainTotalPrincipal));
        for (StagePlan stagePlan : stagePlans) {
            // 每一期的本金，不变
            BigDecimal principle = new BigDecimal(stagePlan.getPrincipal());
            RepayReconInfo reconInfo = RepayReconInfo.builder()
                    .transId(repayReconInfo.getTransId())
                    .reconType(repayReconInfo.getReconType())
                    .transDate(repayReconInfo.getTransDate())
                    .transStatus(TransResultStatus.SUCCESS)
                    .originData(repayReconInfo.getOriginData())
                    .stage(String.valueOf(stagePlan.getStageNo()))
                    .actualRepaidPrincipal(principle.intValue())
                    .actualRepaidPenalty(0)
                    .build();

            // 当前期次号不等于结清开始期次，则利息，罚息，担保费都是0
            // 利息，罚息，担保费都落在首期上
            if (!Objects.equals(stagePlan.getStageNo(), beginStage)) {
                reconInfo.setTotalAmount(principle);
                reconInfo.setActualRepaidInterest(0);
            } else {
                reconInfo.setTotalAmount(beginTotalAmount);
                reconInfo.setActualRepaidInterest(beginTotalAmount.subtract(principle).intValue());
            }
            repayReconInfos.add(reconInfo);
        }

        log.info("订单{}处理整笔结清数据：{}", stageOrder.getStageOrderNo(), JSON.toJSONString(repayReconInfos));
        return repayReconInfos.stream()
                .map(repayRecon -> JSONObject.parseObject(JSONObject.toJSONString(repayRecon)))
                .collect(Collectors.toList());
    }

    @Override
    public boolean isHeadOrTail(String curLine) {
        return false;
    }

}
