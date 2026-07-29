package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.xishang;

import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.mvc.exceptions.CjjClientException;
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


@Slf4j
@Service("xishangRepayAnalysisService")
public class XishangRepayAnalysisServiceImpl implements IAnalysisService {

    //分隔符
    private static final String split = "@|@";

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        List<JSONObject> lists = new ArrayList<>();
        try (Scanner scanner = new Scanner(fileStr)) {
            while (scanner.hasNextLine()) {
                // 读取每条数据
                String line = scanner.nextLine();
                if (StringUtils.isBlank(line)) {
                    log.warn("空白行，直接忽略");
                    continue;
                }
                List<String> args = Lists.newArrayList(Splitter.on(split).split(line));

                RepayReconInfo repayReconInfo = RepayReconInfo.builder()
                        .transId(args.get(2))
                        .stage(args.get(11))
                        .transDate(DateUtils.stringToString(args.get(5), DateStyle.YYYY_MM_DD))
                        .totalAmount((new BigDecimal(args.get(7))
                                .add(new BigDecimal(args.get(8)))
                                .add(new BigDecimal(args.get(9)))).multiply(new BigDecimal(100)))
                        .transStatus(TransResultStatus.SUCCESS)
                        .originData(line)
                        .reconType(ReconciliationConstant.TYPE_REPAY)
                        .actualRepaidPrincipal(getValue(args.get(7))) //实还本金
                        .actualRepaidInterest(getValue(args.get(8))) //实还利息
                        .actualRepaidPenalty(getValue(args.get(9))) //实还罚息
//                        .actualRepaidCharge(getValue(args.get(10))) // 担保费
                        .build();

                if (StringUtils.equals("PF1", args.get(6))) {
                    StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(args.get(2));
                    lists.addAll(splitRepayReconInfo(stageOrder.getStageOrderNo(), repayReconInfo, stageOrder));
                } else {
                    lists.add(JSON.parseObject(JSON.toJSONString(repayReconInfo)));
                }
            }
        } catch (Exception ex) {
            log.warn("锡商银行还款对账文件解析过程中发生异常", ex);
            throw new CjjClientException(ErrorResponse.SYSTEM_ERROR_CODE, "锡商银行还款对账文件解析过程中发生异常");
        }
        return lists;
    }

    private Integer getValue(String amount) {
        return new BigDecimal(amount).multiply(new BigDecimal(100)).intValue();
    }

    protected List<JSONObject> splitRepayReconInfo(String stageOrderNo, RepayReconInfo repayReconInfo, StageOrder stageOrder) {
        List<RepayReconInfo> repayReconInfos = Lists.newArrayList();

        // 查询订单的还款计划，并倒序排列
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(stageOrderNo, IntStream.rangeClosed(Integer.parseInt(repayReconInfo.getStage()),
                stageOrder.getTotalStage()).boxed().collect(Collectors.toList()));
        stagePlans.sort(Comparator.comparing(StagePlan::getStageNo).reversed());
        for (StagePlan stagePlan : stagePlans){
            // 对账总金额
            BigDecimal totalAmount = repayReconInfo.getTotalAmount();
            //每一期的本金，不变
            BigDecimal principle = new BigDecimal(stagePlan.getPrincipal());
            // 当前期次号不等于结清开始期次，则利息，罚息，担保费都是0
            // 利息，罚息，担保费都落在首期上
            if (!StringUtils.equals(stagePlan.getStageNo().toString(), repayReconInfo.getStage())) {
                RepayReconInfo reconInfo = RepayReconInfo.builder()
                        .transId(repayReconInfo.getTransId())
                        .reconType(repayReconInfo.getReconType())
                        .transDate(repayReconInfo.getTransDate())
                        .transStatus(TransResultStatus.SUCCESS)
                        .originData(repayReconInfo.getOriginData())
                        .stage(String.valueOf(stagePlan.getStageNo()))
                        .totalAmount(principle)
                        .actualRepaidPrincipal(principle.intValue())
                        .actualRepaidInterest(0)
                        .actualRepaidPenalty(0)
                        .actualRepaidCharge(0) //担保费
                        .build();
                repayReconInfos.add(reconInfo);
                // 剩余还款总金额
                repayReconInfo.setTotalAmount(totalAmount.subtract(principle));
            } else {
                RepayReconInfo lastRepayReconInfo = RepayReconInfo.builder()
                        .transId(repayReconInfo.getTransId())
                        .reconType(repayReconInfo.getReconType())
                        .transDate(repayReconInfo.getTransDate())
                        .transStatus(TransResultStatus.SUCCESS)
                        .originData(repayReconInfo.getOriginData())
                        .stage(String.valueOf(stagePlan.getStageNo()))
                        .totalAmount(repayReconInfo.getTotalAmount())
                        .actualRepaidPrincipal(principle.intValue())
                        .actualRepaidInterest(repayReconInfo.getActualRepaidInterest())
                        .actualRepaidPenalty(repayReconInfo.getActualRepaidPenalty())
                        .actualRepaidCharge(repayReconInfo.getActualRepaidCharge()) //担保费
                        .build();
                repayReconInfos.add(lastRepayReconInfo);
            }
        }

        return repayReconInfos.stream()
                .map(repayRecon -> JSONObject.parseObject(JSONObject.toJSONString(repayRecon)))
                .collect(Collectors.toList());
    }

}
