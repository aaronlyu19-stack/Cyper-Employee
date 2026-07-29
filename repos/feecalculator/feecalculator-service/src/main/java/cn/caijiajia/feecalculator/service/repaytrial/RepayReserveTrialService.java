package cn.caijiajia.feecalculator.service.repaytrial;

import cn.caijiajia.feecalculator.common.bo.*;
import cn.caijiajia.feecalculator.common.req.repay.RepayReserveReq;
import cn.caijiajia.feecalculator.common.resp.repay.RepayAmountInfoBo;
import cn.caijiajia.feecalculator.common.resp.repay.RepayReserveResp;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import com.google.common.collect.Maps;
import org.apache.commons.collections.CollectionUtils;
import org.assertj.core.util.Lists;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author zhangxin
 * @date 2020-06-08 15:49
 */
@Service
public class RepayReserveTrialService {

    /**
     * 还款冲销试算
     * @param repayReserveReq
     * @return
     */
    public RepayReserveResp reserveTrial(RepayReserveReq repayReserveReq) {

        List<ReserveOrderBo> incomeOrderRevokeTrial = Lists.newArrayList();

        repayReserveReq.getIncomeOrderTrialList().forEach(incomeOrderBo -> {

            List<ReservePlanBo> incomePlanRevokeTrial = Lists.newArrayList();

            incomeOrderBo.getIncomePlanTrialList().forEach(incomePlanBo -> {
                Map<String, RepayReserveAmountInfoBo> adjustAmountInfoMap = Maps.newHashMap();
                Map<String, RepayReserveAmountInfoBo> subAdjustAmountInfoMap = Maps.newHashMap();

                incomePlanBo.getRepayAmountInfoMap().forEach((component, repayAmountInfoBo) -> {
                    //计算成分变动
                    RepayReserveAmountInfoBo reserveAmountInfoBo = buildAdjustAmountInfoBo(repayAmountInfoBo);
                    adjustAmountInfoMap.put(component, reserveAmountInfoBo);
                });

                if (incomePlanBo.getSubRepayAmountInfoMap() != null) {
                    incomePlanBo.getSubRepayAmountInfoMap().forEach((subComponent, repayAmountInfoBo) -> {
                        //计算成分变动
                        RepayReserveAmountInfoBo reserveAmountInfoBo = buildAdjustAmountInfoBo(repayAmountInfoBo);
                        subAdjustAmountInfoMap.put(subComponent, reserveAmountInfoBo);
                    });
                }
                ReservePlanBo reservePlanBo = getReservePlanBo(incomePlanBo, adjustAmountInfoMap,subAdjustAmountInfoMap);
                incomePlanRevokeTrial.add(reservePlanBo);
            });
            List<ReserveNegotiatePlanBo> negotiatePlanBos = null;
            if (CollectionUtils.isNotEmpty(incomeOrderBo.getIncomeNegotiatePlanTrialList())) {
                negotiatePlanBos = incomeOrderBo.getIncomeNegotiatePlanTrialList().stream()
                        .map(e -> ReserveNegotiatePlanBo.builder()
                                .amount(e.getAmount())
                                .leftAmount(IntegerUtil.plus(e.getLeftAmount(), e.getRepayAmount()))
                                .reverseRepayAmt(e.getRepayAmount())
                                .termNo(e.getTermNo())
                                .build()).collect(Collectors.toList());
            }
            ReserveOrderBo reserveOrderBo = getReserveOrderBo(incomeOrderBo, incomePlanRevokeTrial, negotiatePlanBos);
            incomeOrderRevokeTrial.add(reserveOrderBo);
        });


        return RepayReserveResp.builder()
                .revokeBizOrderId(repayReserveReq.getRevokeBizOrderId())
                .extBizOrderId(repayReserveReq.getExtBizOrderId())
                .amount(repayReserveReq.getAmount())
                .incomeOrderRevokeTrial(incomeOrderRevokeTrial)
                .build();
    }



    private RepayReserveAmountInfoBo buildAdjustAmountInfoBo(RepayAmountInfoBo repayAmountInfoBo){
        RepayReserveAmountInfoBo reserveAmountInfoBo = new RepayReserveAmountInfoBo();
        reserveAmountInfoBo.setPreValue(repayAmountInfoBo.getAmount());
        reserveAmountInfoBo.setPostValue(repayAmountInfoBo.getAmount());
        reserveAmountInfoBo.setChangeValue(0);

        reserveAmountInfoBo.setPreLeftValue(repayAmountInfoBo.getLeftAmount());
        reserveAmountInfoBo.setPostLeftValue(repayAmountInfoBo.getLeftAmount() + repayAmountInfoBo.getRepayValue());
        reserveAmountInfoBo.setChangeLeftValue(repayAmountInfoBo.getRepayValue());

        reserveAmountInfoBo.setRepayReserveValue(repayAmountInfoBo.getRepayValue());

        return reserveAmountInfoBo;
    }

    private ReservePlanBo getReservePlanBo(IncomePlanBo incomePlanBo, Map<String, RepayReserveAmountInfoBo> amountInfoMap, Map<String, RepayReserveAmountInfoBo> subAmountInfoMap) {
        ReservePlanBo reservePlanBo = new ReservePlanBo();
        reservePlanBo.setStmtNo(incomePlanBo.getStmtNo());
        reservePlanBo.setTermId(incomePlanBo.getTermId());
        reservePlanBo.setAdjustAmountInfoMap(amountInfoMap);
        reservePlanBo.setSubAdjustAmountInfoMap(subAmountInfoMap);
        return reservePlanBo;
    }

    private ReserveOrderBo getReserveOrderBo(IncomeOrderBo incomeOrderBo, List<ReservePlanBo> incomePlanRevokeTrial, List<ReserveNegotiatePlanBo> negotiatePlanBos) {
        ReserveOrderBo reserveOrderBo = new ReserveOrderBo();
        reserveOrderBo.setBillNo(incomeOrderBo.getBillNo());
        reserveOrderBo.setStmtNo(incomeOrderBo.getStmtNo());
        reserveOrderBo.setRepayAmount(incomeOrderBo.getRepayAmount());
        reserveOrderBo.setIncomePlanRevokeTrial(incomePlanRevokeTrial);
        reserveOrderBo.setNegotiatePlanBos(negotiatePlanBos);
        return reserveOrderBo;
    }

}
