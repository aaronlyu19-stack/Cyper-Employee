package cn.caijiajia.fundcore.service.recon.file.parser.compensatory.impl;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.fundcore.service.recon.file.parser.repay.impl.AbstractRepayResultAnalysisService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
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
 * 振兴银行代偿文件解析
 *
 */
@Slf4j
@Service(value = "zxbankCompensatoryAnalysisService")
public class ZxbankCompensatoryAnalysisService extends AbstractRepayResultAnalysisService implements IAnalysisService {

    private static final String split = "|";

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;


    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        try (Scanner scanner = new Scanner(fileStr)) {
            List<JSONObject> list = new ArrayList<>();
            while (scanner.hasNextLine()) {
                String str = scanner.nextLine();
                log.info("ZXBANK振兴银行代偿对账文件解析-{}数据:{}", type, str);
                if (!Strings.isNullOrEmpty(str)) {
                    if (!str.startsWith("H") &&
                            !str.startsWith("F")) {
                        List<String> context = Lists.newArrayList(Splitter.on(split).split(str));
                        //代偿日期
                        if ("1".equals(context.get(9))){
                            String transDt = DateUtils.stringToString(context.get(0), DateStyle.YYYY_MM_DD);
                            RepayReconInfo marginReconInfo = RepayReconInfo.builder()
                                    .transStatus(TransResultStatus.SUCCESS)
                                    .transId(context.get(1))
                                    .stage(context.get(2))
                                    .reconType(ReconType.MARGIN.toString())
                                    .totalAmount(new BigDecimal(context.get(3)).multiply(new BigDecimal(100)))
                                    .actualRepaidPrincipal(new BigDecimal(context.get(4)).multiply(new BigDecimal(100)).intValue())
                                    .actualRepaidInterest(new BigDecimal(context.get(5)).multiply(new BigDecimal(100)).intValue())
                                    .actualRepaidPenalty(new BigDecimal(context.get(6)).multiply(new BigDecimal(100)).intValue())
                                    .transDate(transDt)
                                    .originData(str)
                                    .build();
                            //振兴银行属于回购，整笔代偿，需要进行缩期处理
                            StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(context.get(1));
                            if (Objects.isNull(stageOrder)){
                                log.warn("ZXBANK振兴银行还款对账借据信息不存在:{}",context.get(1));
                            }else {
                                list.addAll(splitSettlePlan(stageOrder, marginReconInfo));
                            }
                        }
                    }
                }
            }
            return list;
        } catch (Exception e) {
            log.warn("ZXBANK振兴银行代偿对账文件解析失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
        }
    }

    private List<JSONObject> splitSettlePlan(StageOrder order, RepayReconInfo marginReconInfo) {
        List<RepayReconInfo> repayReconInfos = Lists.newArrayList();
        String stageOrderNo = order.getStageOrderNo();
        StagePlanExample example = new StagePlanExample();
        example.createCriteria().andStageOrderNoEqualTo(stageOrderNo)
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.name())
                .andFundEqualTo(order.getFund());
        List<StagePlan> plans = stagePlanService.getStagePlanByExample(example);
        plans.sort(Comparator.comparing(StagePlan::getStageNo).reversed());
        List<Integer> stageNos = plans.stream().map(StagePlan::getStageNo).collect(Collectors.toList());
        int minStage = stageNos.stream().mapToInt(Integer::intValue).min().orElse(1);
        List<StagePlan> stagePlans = stagePlanService.getStagePlansBetween(stageOrderNo,
                minStage,
                order.getTotalStage());
        for (StagePlan stagePlan : stagePlans) {
            BigDecimal principle = new BigDecimal(stagePlan.getPrincipal());
            if (stagePlan.getStageNo() == minStage) {
                RepayReconInfo reconInfo = RepayReconInfo.builder()
                        .transId(marginReconInfo.getTransId())
                        .reconType(marginReconInfo.getReconType())
                        .transDate(marginReconInfo.getTransDate())
                        .transStatus(marginReconInfo.getTransStatus())
                        .originData(marginReconInfo.getOriginData())
                        .stage(String.valueOf(stagePlan.getStageNo()))
                        .totalAmount(principle.add(new BigDecimal(marginReconInfo.getActualRepaidInterest())
                                .add(new BigDecimal(marginReconInfo.getActualRepaidPenalty()))))
                        .actualRepaidPrincipal(principle.intValue())
                        .actualRepaidInterest(marginReconInfo.getActualRepaidInterest())
                        .actualRepaidPenalty(marginReconInfo.getActualRepaidPenalty())
                        .build();
                repayReconInfos.add(reconInfo);
            } else {
                RepayReconInfo reconInfo = RepayReconInfo.builder()
                        .transId(marginReconInfo.getTransId())
                        .reconType(marginReconInfo.getReconType())
                        .transDate(marginReconInfo.getTransDate())
                        .transStatus(marginReconInfo.getTransStatus())
                        .originData(marginReconInfo.getOriginData())
                        .stage(String.valueOf(stagePlan.getStageNo()))
                        .totalAmount(principle)
                        .actualRepaidPrincipal(principle.intValue())
                        .actualRepaidInterest(0)
                        .actualRepaidPenalty(0)
                        .build();
                repayReconInfos.add(reconInfo);
            }
        }
        return repayReconInfos.stream()
                .map(repayRecon -> JSONObject.parseObject(JSONObject.toJSONString(repayRecon)))
                .collect(Collectors.toList());
    }
}
