package cn.caijiajia.fundcore.service.fundcore.clearing;


import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepayReconOperationContext;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.ClearingRepayReconAgent;
import cn.caijiajia.fundcore.service.recon.file.parser.repay.impl.AbstractRepayResultAnalysisService;
import cn.caijiajia.fundrecon.bo.RepayReconInfo;
import cn.caijiajia.fundrecon.bo.StagePlan;
import cn.caijiajia.fundrecon.service.database.IStagePlanAdapterService;
import cn.caijiajia.fundrecon.service.recon.file.parse.parser.repay.IRepayReconFileParser;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import io.reactivex.rxjava3.core.Observable;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author MJC
 * @create 2021/7/20
 * @desc 定义通用 二清解析对账数据
 **/
public abstract class AbstractClearingRepayReconHandler extends AbstractRepayResultAnalysisService implements IRepayReconFileParser {

    @Autowired
    private ClearingRepayReconAgent clearingRepayReconAgent;
    @Autowired
    private IStagePlanAdapterService stagePlanService;

    @Override
    public void afterHandle(List<JSONObject> content) {
        clearingRepayReconAgent.handle(content,
                ClearingRepayReconOperationContext.builder().ifAccum(ifAccum()).fundStatus(StagePlanStatusEnum.PAY_OFF).build());
    }

    /**
     * 根据订单盲拆还款结果
     *
     * @param stageOrderNo   订单号
     * @param repayReconInfo 提前结清对账信息
     * @return 拆分后对账信息
     */
    @Override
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
                     emitter.onComplete();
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
                                        .actualRepaidPrincipal(principle.intValue())
                                        .build();
                                repayReconInfos.add(reconInfo);
                                // 统计剩余还款金额
                                repayReconInfo.setTotalAmount(leftAmount.subtract(principle));
                            }
                        }), (throwable -> {

                        }), (() -> {
                            // 剩余金额统计到最新一期
                            RepayReconInfo lastRepayReconInfo = repayReconInfos.get(repayReconInfos.size() - 1);
                            lastRepayReconInfo.setActualRepaidInterest(repayReconInfo.getActualRepaidInterest());
                            lastRepayReconInfo.setTotalAmount(lastRepayReconInfo.getTotalAmount().add(repayReconInfo.getTotalAmount()));
                        })
                );

        return repayReconInfos.stream()
                .map(repayRecon -> JSONObject.parseObject(JSONObject.toJSONString(repayRecon)))
                .collect(Collectors.toList());
    }
    public boolean ifAccum() {
        return false;
    }
}
