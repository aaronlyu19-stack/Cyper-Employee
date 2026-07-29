package cn.caijiajia.fundcore.service.recon.file.parser.repay.impl;

import cn.caijiajia.fundrecon.bo.RepayReconInfo;
import cn.caijiajia.fundrecon.bo.StagePlan;
import cn.caijiajia.fundrecon.bo.TransLog;
import cn.caijiajia.fundrecon.service.database.IStagePlanAdapterService;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import rx.Observable;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 拆分提前结清对账信息
 *
 * @Author wangjingyuan
 * @Date 2019-10-22 16:14
 * @Version 1.0
 **/
public abstract class AbstractRepayResultAnalysisService {

    @Autowired
    private IStagePlanAdapterService stagePlanService;

    /**
     * 根据translog拆分还款结果对账
     *
     * @param transLog       流水信息
     * @param repayReconInfo 还款对账内容
     * @return 拆分后还款对账信息
     */
    protected List<JSONObject> splitRepayReconInfo(TransLog transLog, RepayReconInfo repayReconInfo) {
        List<JSONObject> repayReconInfos = Lists.newArrayList();
        BigDecimal usedAmount = BigDecimal.ZERO;
        for (int i = transLog.getEndStage(); i >= transLog.getBeginStage(); i--) {
            StagePlan stagePlan = stagePlanService.getStagePlan(transLog.getStageOrderNo(), i);
            BigDecimal principle = new BigDecimal(stagePlan.getPrincipal());
            BigDecimal totalAmt = repayReconInfo.getTotalAmount();

            RepayReconInfo reconInfo = RepayReconInfo.builder().
                    transId(repayReconInfo.getTransId())
                    .reconType(repayReconInfo.getReconType())
                    .transDate(repayReconInfo.getTransDate())
                    .transStatus(TransResultStatus.SUCCESS)
                    .originData(repayReconInfo.getOriginData())
                    .stage(String.valueOf(i))
                    .totalAmount(i == transLog.getBeginStage() ? totalAmt.subtract(usedAmount) : principle)
                    .build();
            repayReconInfos.add(JSONObject.parseObject(JSONObject.toJSONString(reconInfo)));
            // 已分配金额统计
            usedAmount = usedAmount.add(principle);
        }
        return repayReconInfos;
    }

    /**
     * 根据订单盲拆还款结果
     *
     * @param stageOrderNo   订单号
     * @param repayReconInfo 提前结清对账信息
     * @return 拆分后对账信息
     */
    protected List<JSONObject> splitRepayReconInfo(String stageOrderNo, RepayReconInfo repayReconInfo) {
        List<RepayReconInfo> repayReconInfos = Lists.newArrayList();

        Observable.
                <StagePlan>unsafeCreate((emitter) -> {
                    // 查询订单的还款计划，并倒序排列
                    List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(stageOrderNo);
                    stagePlans.sort(Comparator.comparing(StagePlan::getStageNo).reversed());
                    for (StagePlan stagePlan : stagePlans) {
                        emitter.onNext(stagePlan);
                    }
                    // 发送结束通知
                    emitter.onCompleted();
                })
                .subscribe((stagePlan -> {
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
                                        .build();
                                repayReconInfos.add(reconInfo);
                                // 统计剩余还款金额
                                repayReconInfo.setTotalAmount(leftAmount.subtract(principle));
                            }
                        }), (throwable -> {

                        }), (() -> {
                            // 剩余金额统计到最新一期
                            RepayReconInfo lastRepayReconInfo = repayReconInfos.get(repayReconInfos.size() - 1);
                            lastRepayReconInfo.setTotalAmount(lastRepayReconInfo.getTotalAmount().add(repayReconInfo.getTotalAmount()));
                        })
                );

        return repayReconInfos.stream()
                .map(repayRecon -> JSONObject.parseObject(JSONObject.toJSONString(repayRecon)))
                .collect(Collectors.toList());
    }

}
