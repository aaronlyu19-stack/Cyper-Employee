package cn.caijiajia.fundcore.service.recon.file.parser.compensatory.impl;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.fundcore.service.recon.file.parser.repay.impl.AbstractRepayResultAnalysisService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * 华瑞银行代偿对账文件解析
 * <p>
 * 0 - loanNo	        借据号	String
 * 1 - marginStage	    代偿期数	String
 * 2 - marginType	    代偿类型	String	A-当期代偿  B-整笔回购
 * 3 - repayDate	    应还款时间	String
 * 4 - marginAmout	    代偿总金额	String	单位：/分
 * 5 - marginPrincipal	代偿本金	String	单位：/分
 * 6 - marginInterest	代偿利息	String	单位：/分
 * 7 - marginRate	    代偿罚息	String	单位：/分
 * 8 - marginDate	    代偿日期	String
 * 9 - marginStatus	    代偿状态	String	S：成功    F：失败
 */
@Slf4j
@Service(value = "hrbankCompensatoryAnalysisService")
public class HrbankCompensatoryAnalysisService extends AbstractRepayResultAnalysisService implements IAnalysisService {

    private static final String split = "|";

    private static final String FAIL = "F";

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;

    //代偿和回购放在一个文件中区分
    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        try (Scanner scanner = new Scanner(fileStr)) {
            List<JSONObject> list = new ArrayList<>();
            while (scanner.hasNextLine()) {
                String str = scanner.nextLine();
                if (StringUtils.isBlank(str)) {
                    continue;
                }
                log.info("华瑞银行代偿对账行内容：{}", str);
                List<String> context = Lists.newArrayList(Splitter.on(split).split(str));
                StageOrder stageOrder = stageOrderService.getStageOrderByLoanReceiptNo(context.get(0));
                // 代偿状态： S：成功  F：失败
                if (Objects.equals(context.get(9), FAIL) || Objects.isNull(stageOrder)) {
                    continue;
                }
                //代偿日期
                String transDt = DateUtils.stringToString(context.get(8), DateStyle.YYYY_MM_DD);
                RepayReconInfo marginReconInfo = RepayReconInfo.builder()
                        .originData(str)
                        .transStatus(TransResultStatus.SUCCESS)
                        .transDate(transDt)
                        .transId(context.get(0))
                        .stage(String.valueOf(context.get(1)))
                        .reconType(ReconType.MARGIN.toString())
                        //总金额
                        .totalAmount(new BigDecimal(context.get(4)))
                        //实还本金
                        .actualRepaidPrincipal(new BigDecimal(context.get(5)).intValue())
                        //实还利息
                        .actualRepaidInterest(new BigDecimal(context.get(6)).intValue())
                        //实还罚息
                        .actualRepaidPenalty(new BigDecimal(context.get(7)).intValue())
                        //实打标
                        .actualLabel(ClearingRepayLabelEnum.COMPENSATORY.getCode())
                        .build();
                //实打标 a:当期代偿 b-整笔回购
                if (StringUtils.equals("A", context.get(2))){
                    list.add(JSON.parseObject(JSON.toJSONString(marginReconInfo)));
                }else if (StringUtils.equals("B", context.get(2))){
                    list.addAll(splitRepayReconInfo(marginReconInfo, stageOrder.getStageOrderNo(), Integer.parseInt(context.get(1)), stageOrder.getTotalStage()));
                }
            }
            return list;
        } catch (Exception e) {
            log.warn("华瑞银行代偿对账文件解析失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
        }
    }

    protected List<JSONObject> splitRepayReconInfo(RepayReconInfo repayReconInfo, String stageOrderNo,
                                                   int beginStage, int endStage) {
        List<RepayReconInfo> repayReconInfos = Lists.newArrayList();
        // 查询订单的还款计划，并倒序排列
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(stageOrderNo, IntStream.rangeClosed(beginStage,
                endStage).boxed().collect(Collectors.toList()));
        stagePlans.sort(Comparator.comparing(StagePlan::getStageNo).reversed());
        // 除首期的所有本金和
        int remainTotalPrincipal = stagePlans.stream()
                .filter(v -> !Objects.equals(beginStage, v.getStageNo()))
                .mapToInt(StagePlan::getPrincipal).sum();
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
                    .actualLabel(ClearingRepayLabelEnum.BUYBACK.getCode())
                    .build();

            // 当前期次号不等于结清开始期次，则利息，罚息，担保费都是0
            // 利息，罚息，担保费都落在首期上
            if (Objects.equals(stagePlan.getStageNo(), beginStage)) {
                reconInfo.setTotalAmount(beginTotalAmount);
                reconInfo.setActualRepaidInterest(repayReconInfo.getActualRepaidInterest());
                reconInfo.setActualRepaidPenalty(repayReconInfo.getActualRepaidPenalty());
            } else {
                reconInfo.setTotalAmount(principle);
                reconInfo.setActualRepaidInterest(0);
                reconInfo.setActualRepaidPenalty(0);
            }
            repayReconInfos.add(reconInfo);
        }
        return repayReconInfos.stream()
                .map(repayRecon -> JSON.parseObject(JSON.toJSONString(repayRecon)))
                .collect(Collectors.toList());
    }
}
