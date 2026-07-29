package cn.caijiajia.feecalculator.service.interest.impl;

import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import cn.caijiajia.feecalculator.common.req.LendTrialReq;
import cn.caijiajia.feecalculator.common.resp.LendTrialResp;
import cn.caijiajia.feecalculator.service.interest.CalculationMethod;
import cn.caijiajia.feecalculator.service.lendtrial.WarrantyFeeService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.productconfig.common.constant.CalculationMethodEnum;
import com.google.common.base.Preconditions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;


/**
 * @author yinjiaqi
 * @Date 2018/7/17 下午2:45
 */
@Service
@Deprecated
public class EqualPrincipalAndFeeAndWarrantyFeeService implements CalculationMethod {

    @Autowired
    private EqualPrincipalAndFeeService equalPrincipalAndFeeService;
    @Autowired
    private WarrantyFeeService warrantyFeeService;

    @Override
    public List<LendTrialResp> getLendTrialList(LendTrialReq lendTrialReq) {

        validate(lendTrialReq);

        List<LendTrialResp> lendTrialRespList = equalPrincipalAndFeeService.getLendTrialList(lendTrialReq);
        addWarrantyFee(lendTrialReq, lendTrialRespList);
        return lendTrialRespList;
    }

    @Override
    public CalculationMethodEnum fitMethodName() {
        return CalculationMethodEnum.EQUAL_PRINCIPAL_AND_FEE_AND_WARRANTY_FEE;
    }

    private void validate(LendTrialReq lendTrialReq) {
        try {
            Preconditions.checkArgument(lendTrialReq.getCapitalIRR() != null);
            Preconditions.checkArgument(lendTrialReq.getAnnualFeeRate() != null);
            Preconditions.checkArgument(lendTrialReq.getMultiple() != null);
        } catch (IllegalArgumentException e) {
            throw new CjjClientException(ErrorCode.ERR_PARAM_INVALID.getCode(),e.getMessage(),e);
        }
    }

    /**
     * 增加手续费中保费部分
     * @param lendTrialReq
     * @param lendTrialRespList
     */
    private void addWarrantyFee(LendTrialReq lendTrialReq, List<LendTrialResp> lendTrialRespList) {
        Map<Integer, BigDecimal> map = warrantyFeeService.getPerStageWarrantyFee(lendTrialReq);

        for(int i=0;i<lendTrialRespList.size();i++){
            int warrantyFee = map.get(i + 1).setScale(4,BigDecimal.ROUND_HALF_UP).intValue();
            LendTrialResp trialResp = lendTrialRespList.get(i);
            trialResp.setWarrantyFee(warrantyFee);
            trialResp.setOriginalWarrantyFee(warrantyFee);
        }
    }

}
