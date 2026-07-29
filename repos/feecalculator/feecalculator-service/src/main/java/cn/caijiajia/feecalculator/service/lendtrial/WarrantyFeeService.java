package cn.caijiajia.feecalculator.service.lendtrial;

import cn.caijiajia.feecalculator.common.constant.CustomerIRRLeavel;
import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import cn.caijiajia.feecalculator.common.req.LendTrialReq;
import cn.caijiajia.feecalculator.common.resp.WarrantyFeeRateResp;
import cn.caijiajia.feecalculator.common.util.FunctionTools;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 保费计算
 *
 * @author yinjiaqi
 * @Date 2018/7/12 下午6:22
 */
@Component
@Slf4j
public class WarrantyFeeService {

    private static final Integer MONTHS_OF_YEARS = 12;

    /**
     * 计算每期保费
     * @param lendTrialReq
     * @return
     */
    public Map<Integer, BigDecimal> getPerStageWarrantyFee(LendTrialReq lendTrialReq) {

        Map<Integer, BigDecimal> map = Maps.newHashMap();

        BigDecimal principal = BigDecimal.valueOf(lendTrialReq.getPrincipal());
        BigDecimal totalStage = BigDecimal.valueOf(lendTrialReq.getTotalStage());
        // 资金成本IRR
        BigDecimal capitalIRR = lendTrialReq.getCapitalIRR();
        // 对客IRR
        BigDecimal customerIRR = lendTrialReq.getAnnualFeeRate();
        // 倍数
        BigDecimal multiple = lendTrialReq.getMultiple();

        WarrantyFeeRateResp warrantyFeeRateResp = getWarrantyFeeRate( capitalIRR, customerIRR, multiple, totalStage);
        for(int stage = 1; stage < lendTrialReq.getTotalStage() + 1; stage ++){
            // 保费费率
            BigDecimal warrantyFeeRate;
            if(stage == 1){
                // 首期保费费率
                warrantyFeeRate = warrantyFeeRateResp.getFirstWarrantyFeeRate();
            }else{
                // 余期保费费率
                warrantyFeeRate = warrantyFeeRateResp.getRemainingWarrantyFeeRate();
            }
            BigDecimal warrantyFee = principal.multiply(warrantyFeeRate).setScale(0,BigDecimal.ROUND_HALF_UP);
            map.put(stage,warrantyFee);
        }
        return map;
    }

    /**
     * 计算保费费率
     *
     * @param capitalIRR  资金成本IRR
     * @param customerIRR 对客IRR
     * @param multiple    倍数
     * @param stage       总期数
     * @return            首期保费费率及余期保费费率
     */
    public static WarrantyFeeRateResp getWarrantyFeeRate(BigDecimal capitalIRR, BigDecimal customerIRR, BigDecimal multiple, BigDecimal stage) {
        // 计算首期费率，余期费率
        BigDecimal firstFeeRate = firstFeeRate(capitalIRR, customerIRR, multiple, stage);
        BigDecimal remainingFeeRate;
        if (BigDecimal.ONE.compareTo(stage) < 0) {
            remainingFeeRate = remainingFeeRate(capitalIRR, customerIRR, multiple, stage);
            firstFeeRate = firstFeeRate.compareTo(BigDecimal.valueOf(0)) < 0 ? BigDecimal.valueOf(0) : remainingFeeRate;
            remainingFeeRate = remainingFeeRate.compareTo(BigDecimal.valueOf(0)) < 0 ? BigDecimal.valueOf(0) : remainingFeeRate;
        } else {
            remainingFeeRate = firstFeeRate;
        }

        WarrantyFeeRateResp bqdWarrantyFeeRateResp = new WarrantyFeeRateResp();
        bqdWarrantyFeeRateResp.setFirstWarrantyFeeRate(firstFeeRate);
        bqdWarrantyFeeRateResp.setRemainingWarrantyFeeRate(remainingFeeRate);
        log.debug("对客IRR:{},期数:{},倍率:{},保费首期费率:{},保费余期费率:{}", customerIRR, stage, multiple, firstFeeRate, remainingFeeRate);
        return bqdWarrantyFeeRateResp;
    }

    /**
     * 首期费率辅助计算
     *
     * @param capitalIRR    资金成本IRR
     * @param customerIRR   对客IRR
     * @param multiple      倍数
     * @param stage         分期数
     * @return              辅助计算首期费率，需调用方自行对结果做位数及正负处理
     */
    private static BigDecimal firstFeeRateAssist(BigDecimal capitalIRR, BigDecimal customerIRR, BigDecimal multiple, BigDecimal stage) {
        BigDecimal p1 = CalcPMT(customerIRR, stage).multiply(multiple);
        BigDecimal p2 = CalcPMT(capitalIRR, stage);
        return p1.subtract(p2);
    }

    /**
     * 计算首期税率
     *
     * @param capitalIRR    资金成本IRR
     * @param customerIRR   对客IRR
     * @param multiple      倍数
     * @param stage         总期数
     * @return              首期税率，需调用方自行对结果做位数及正负处理
     */
    private static BigDecimal firstFeeRate(BigDecimal capitalIRR, BigDecimal customerIRR, BigDecimal multiple, BigDecimal stage){
        BigDecimal result;
        if (BigDecimal.ONE.compareTo(stage) < 0) {
            BigDecimal p0 = remainingFeeRate(capitalIRR, customerIRR, multiple, stage);
            if (p0.compareTo(BigDecimal.valueOf(0)) < 0) {
                BigDecimal p1 = CalcPMT(capitalIRR, stage);
                result = toMonthFeeRate(customerIRR).add(BigDecimal.valueOf(1)).add(CalcPV(customerIRR, stage.subtract(BigDecimal.valueOf(1)), p1)).subtract(p1);
            }else{
                result = firstFeeRateAssist(capitalIRR,customerIRR,multiple,stage);
            }
        } else {
            BigDecimal p1 = CalcPMT(customerIRR, stage);
            BigDecimal p2 = CalcPMT(capitalIRR, stage);
            result = p1.multiply(multiple).subtract(p2);
        }
        return result;
    }

    /**
     * 余期费率计算
     *
     * @param capitalIRR    资金成本IRR
     * @param customerIRR   对客IRR
     * @param multiple      倍数
     * @param stage         总期数
     * @return              余期费率，需调用方自行对结果做位数及正负处理
     */
    private static BigDecimal remainingFeeRate(BigDecimal capitalIRR,BigDecimal customerIRR,BigDecimal multiple,BigDecimal stage){

        BigDecimal p0 = CalcPMT(capitalIRR, stage);

        BigDecimal firstFeeRateAssist = firstFeeRateAssist(capitalIRR, customerIRR, multiple, stage);

        BigDecimal a = toMonthFeeRate(customerIRR).add(BigDecimal.valueOf(1)).negate().add(p0).add(firstFeeRateAssist);

        BigDecimal p1 = CalcPMT(customerIRR, stage.subtract(BigDecimal.valueOf(1)), a);

        return p1.subtract(p0);
    }

    /**
     * 计算贷款分期固定利率
     *
     * @param yearRate <b>年利率<b/>
     * @param stage    总期数
     * @return
     */
    private static BigDecimal CalcPMT(BigDecimal yearRate, BigDecimal stage) {
        return CalcPMT(yearRate, stage, BigDecimal.valueOf(-1));
    }

    /**
     * 计算贷款分期固定付款额
     *
     * @param yearRate      <b>年利率<b/>
     * @param stage         总期数
     * @param financeAmount 贷款额
     * @return
     */
    private static BigDecimal CalcPMT(BigDecimal yearRate, BigDecimal stage, BigDecimal financeAmount) {
        return FunctionTools.PMT(toMonthFeeRate(yearRate), stage, financeAmount);
    }

    /**
     * 计算贷款额或投资现值
     *
     * @param rate  <b>年利率</b>
     * @param stage 总期数
     * @param pmt   每期的付款金额或利率
     * @return
     */
    private static BigDecimal CalcPV(BigDecimal rate, BigDecimal stage, BigDecimal pmt) {
        return FunctionTools.PV(toMonthFeeRate(rate), stage, pmt);
    }

    /**
     * 根据真实用户获客IRR获取对应阶梯对客IRR，用户对客IRR
     * 非标准阶梯定价的客户case，把客户本笔交易向高IRR取阶梯
     *
     * @param realCustomerIRR 用户真实对客IRR
     * @return 计算时所对应的阶梯对客IRR
     */
    private BigDecimal getCalcCustomerIRR(BigDecimal realCustomerIRR) {
        for (BigDecimal level : CustomerIRRLeavel.me.customerIRRLeavelSet) {
            if (realCustomerIRR.compareTo(level) <= 0) {
                return level;
            }
        }
        throw new CjjClientException(ErrorCode.ERR_PARAM_INVALID.getCode(),ErrorCode.ERR_ANNUAL_FEE_RATE_MSG.getValue());
    }

    /**
     * 年利息转月利率
     * @param yearFeeRate   年利率
     * @return              月利率
     */
    private static BigDecimal toMonthFeeRate(BigDecimal yearFeeRate){
        return yearFeeRate.divide(BigDecimal.valueOf(MONTHS_OF_YEARS),15,BigDecimal.ROUND_HALF_UP);
    }

}
