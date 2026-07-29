package cn.caijiajia.fundcore.service.recon.file.parser.compensatory.impl;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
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
import java.util.stream.IntStream;


/**
 * 苏宁银行代偿文件解析
 *
 * @author liuchenglong
 * @date 2022/01/17/5:53 下午
 */
@Slf4j
@Service(value = "snbankCompensatoryAnalysisService")
public class SnbankCompensatoryAnalysisService extends AbstractRepayResultAnalysisService implements IAnalysisService {

    private static final String SUCCESS = "1";
    private static final String SPLIT = "|";

    @Autowired
    private TransLogService transLogService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;

    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        try (Scanner scanner = new Scanner(fileStr)) {
            List<JSONObject> list = new ArrayList<>();
            while (scanner.hasNextLine()) {
                String str = scanner.nextLine();
                if (!Strings.isNullOrEmpty(str)) {
                    List<String> context = Lists.newArrayList(Splitter.on(SPLIT).split(str));
                    if (context.size() == 2) {
                        // 首行为两个字段，不做解析，跳过
                        continue;
                    }
                    String status = context.get(10);
                    // 还款种类：(1-全部归还 2-归还欠款/逾期还款 4-代偿 5-线下还款 6-代偿后还款)
                    String compensatoryType = context.get(5);
                    // 处理状态（1-成功 2-失败）
                    if (!Objects.equals(status, SUCCESS) || !Objects.equals("4", compensatoryType)) {
                        continue;
                    }
                    // 还款申请流水号
                    String serialNo = context.get(0);
                    TransLog transLog = transLogService.selectTransLogBySerialNo(serialNo);
                    if (Objects.isNull(transLog)) {
                        log.info("苏宁银行代偿对账，trans_log查询失败，serialNo:{}，原始数据:{}", serialNo, str);
                        continue;
                    }
                    String loanReceiptNo = context.get(1);
                    StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(loanReceiptNo);
                    if (Objects.isNull(stageOrder)) {
                        log.info("苏宁银行代偿对账，订单查询失败，借据号:{}，原始数据:{}", loanReceiptNo, str);
                        continue;
                    }
                    BigDecimal principle = yuan2Fen(context.get(6));
                    BigDecimal interest = yuan2Fen(context.get(7));
                    BigDecimal penalty = yuan2Fen(context.get(8));
                    // 还款总额
                    BigDecimal totalAmount = principle.add(interest).add(penalty);
                    //代偿日期
                    String transDt = DateUtils.stringToString(context.get(3), DateStyle.YYYYMMDD);
                    RepayReconInfo marginReconInfo = RepayReconInfo.builder()
                            .transStatus(TransResultStatus.SUCCESS)
                            .transId(loanReceiptNo)
                            .stage(String.valueOf(transLog.getBeginStage()))
                            .reconType(ReconType.MARGIN.toString())
                            .totalAmount(totalAmount)
                            .actualRepaidPrincipal(principle.intValue())
                            .actualRepaidInterest(interest.intValue())
                            .actualRepaidPenalty(penalty.intValue())
                            .transDate(transDt)
                            .originData(str)
                            .build();

                    if (Objects.equals(transLog.getBeginStage(), transLog.getEndStage())) {
                        list.add(JSONObject.parseObject(JSONObject.toJSONString(marginReconInfo)));
                    } else {
                        list.addAll(splitRepayReconInfo(marginReconInfo, stageOrder.getStageOrderNo(),
                                transLog.getBeginStage(), transLog.getEndStage()));
                    }

                }
            }
            return list;
        } catch (Exception e) {
            log.warn("苏宁银行代偿对账文件解析失败", e);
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
                    .repayMode("S")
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
                .map(repayRecon -> JSONObject.parseObject(JSONObject.toJSONString(repayRecon)))
                .collect(Collectors.toList());
    }

    private BigDecimal yuan2Fen(String yuan) {
        if (StringUtils.isBlank(yuan)) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(yuan).movePointRight(2);
    }

}
