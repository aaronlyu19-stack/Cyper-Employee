package cn.caijiajia.fundcore.service.recon.file.parser.compensatory.impl;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.fundcore.service.recon.file.parser.repay.impl.AbstractRepayResultAnalysisService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundrecon.bo.StageOrder;
import cn.caijiajia.fundrecon.service.database.IStageOrderAdapterService;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 锡商代偿对账文件解析
 */
@Slf4j
@Service(value = "xishangCompAnalysisService")
public class XishangCompensatoryAnalysisService extends AbstractRepayResultAnalysisService implements IAnalysisService {

    private static final String split = "@|@";

    @Autowired
    private IStageOrderAdapterService stageOrderAdapterService;
    @Autowired
    private StagePlanService stagePlanService;

    //代偿和回购放在一个文件中区分
    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        try (Scanner scanner = new Scanner(fileStr)) {
            List<JSONObject> list = new ArrayList<>();
            List<RepayReconInfo> buyBackList = new ArrayList<>();
            while (scanner.hasNextLine()) {
                String str = scanner.nextLine();
                if (!Strings.isNullOrEmpty(str)) {
                    List<String> context = Lists.newArrayList(Splitter.on(split).split(str));
                    // 代偿状态： "0:成功 1:失败"
                    if (Objects.equals(context.get(12), "1")) {
                        continue;
                    }
                    //代偿日期
                    String transDt = DateUtils.stringToString(context.get(11), DateStyle.YYYY_MM_DD);
                    RepayReconInfo marginReconInfo = RepayReconInfo.builder()
                            .transStatus(TransResultStatus.SUCCESS)
                            .transId(context.get(1))
                            .stage(String.valueOf(context.get(4)))
                            .reconType(ReconType.MARGIN.toString())
                            .totalAmount(new BigDecimal(context.get(6)).multiply(new BigDecimal(100)))
                            .actualRepaidPrincipal(new BigDecimal(context.get(7)).multiply(new BigDecimal(100)).intValue())
                            .actualRepaidInterest(new BigDecimal(context.get(8)).multiply(new BigDecimal(100)).intValue())
                            .actualRepaidPenalty(new BigDecimal(context.get(9)).multiply(new BigDecimal(100)).intValue())
                            .actualLabel(ClearingRepayLabelEnum.COMPENSATORY.getCode())
                            .transDate(transDt)
                            .originData(str)
                            .build();

                    //"A-当期代偿 , B-整笔代偿"
                    if (StringUtils.equals("A", context.get(3))) {
                        list.add(JSONObject.parseObject(JSONObject.toJSONString(marginReconInfo)));
                    } else if (StringUtils.equals("B", context.get(3))) {
                        StageOrder stageOrder = stageOrderAdapterService.getStageOrderLoanReceiptNo(context.get(1));
                        if (Objects.isNull(stageOrder)){
                            continue;
                        }
                        marginReconInfo.setStageOrder(stageOrder.getStageOrderNo());
                        buyBackList.add(marginReconInfo);
                    }
                }
            }

            //处理代偿的数据，搜集每笔订单有几条回购记录
            //key ： 订单号
            //list : 期次号
            Map<String, List<Integer>> tuples= new HashMap<>();
            buyBackList.forEach(repayReconInfo -> {
                if (tuples.containsKey(repayReconInfo.getStageOrder())){
                    List<Integer> stageNos = tuples.get(repayReconInfo.getStageOrder());
                    stageNos.add(Integer.valueOf(repayReconInfo.getStage()));
                    tuples.put(repayReconInfo.getStageOrder(), stageNos);
                }else {
                    tuples.put(repayReconInfo.getStageOrder(), Lists.newArrayList(Integer.valueOf(repayReconInfo.getStage())));
                }
            });

            buyBackList.forEach(repayReconInfo -> {
                //1条说明是最后一期回购
                if (tuples.get(repayReconInfo.getStageOrder()).size() == 1){
                    list.addAll(splitAheadPlanRecon(repayReconInfo.getStageOrder(), repayReconInfo));
                }else {
                    //大于1期则在中间期次发生回购，期次号小的不用拆数据
                   List<Integer> stages = tuples.get(repayReconInfo.getStageOrder());
                    Integer min = Collections.min(stages);
                    if (Integer.valueOf(repayReconInfo.getStage()).equals(min)){
                        repayReconInfo.setActualLabel(ClearingRepayLabelEnum.BUYBACK.getCode());
                        list.add(JSONObject.parseObject(JSONObject.toJSONString(repayReconInfo)));
                    }else {
                        list.addAll(splitAheadPlanRecon(repayReconInfo.getStageOrder(), repayReconInfo));
                    }
                }
            });

            return list;
        } catch (Exception e) {
            log.warn("锡商new代偿对账文件解析失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
        }
    }

    protected List<JSONObject> splitAheadPlanRecon(String stageOrderNo, RepayReconInfo repayReconInfo) {
        List<RepayReconInfo> repayReconInfos = Lists.newArrayList();

        // 查询订单的还款计划，并倒序排列
        List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(stageOrderNo);
        stagePlans.sort(Comparator.comparing(StagePlan::getStageNo).reversed());
        for (StagePlan stagePlan: stagePlans){
            // 根据还款计划盲拆提前结清订单
            BigDecimal leftAmount = repayReconInfo.getTotalAmount();
            BigDecimal principle = new BigDecimal(stagePlan.getPrincipal());
            // 当剩余金额大于当期本金时，可以继续处理
            if (leftAmount.compareTo(principle) >= 0) {
                RepayReconInfo reconInfo = RepayReconInfo.builder().
                        transId(repayReconInfo.getTransId())
                        .reconType(repayReconInfo.getReconType())
                        .transDate(repayReconInfo.getTransDate())
                        .transStatus(TransResultStatus.SUCCESS)
                        .originData(repayReconInfo.getOriginData())
                        .stage(String.valueOf(stagePlan.getStageNo()))
                        .totalAmount(principle)
                        .actualRepaidPrincipal(principle.intValue())
                        .actualRepaidInterest(0)
                        .actualRepaidPenalty(0)
                        .actualLabel(ClearingRepayLabelEnum.BUYBACK.getCode())
                        .build();
                repayReconInfos.add(reconInfo);
                // 统计剩余还款金额
                repayReconInfo.setTotalAmount(leftAmount.subtract(principle));
            } else {
                RepayReconInfo lastRepayReconInfo = repayReconInfos.get(repayReconInfos.size() - 1);
                lastRepayReconInfo.setActualRepaidInterest(repayReconInfo.getActualRepaidInterest());
                lastRepayReconInfo.setActualRepaidPenalty(repayReconInfo.getActualRepaidPenalty());
                lastRepayReconInfo.setTotalAmount(lastRepayReconInfo.getTotalAmount().add(repayReconInfo.getTotalAmount()));
                break;
            }
        }

        return repayReconInfos.stream()
                .map(repayRecon -> JSONObject.parseObject(JSONObject.toJSONString(repayRecon)))
                .collect(Collectors.toList());
    }
}
