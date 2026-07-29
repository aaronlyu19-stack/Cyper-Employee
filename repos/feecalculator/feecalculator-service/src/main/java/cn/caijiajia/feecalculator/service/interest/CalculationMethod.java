package cn.caijiajia.feecalculator.service.interest;

import cn.caijiajia.feecalculator.common.req.LendTrialReq;
import cn.caijiajia.feecalculator.common.resp.LendTrialResp;
import cn.caijiajia.productconfig.common.constant.CalculationMethodEnum;
import com.google.common.base.Preconditions;
import org.apache.commons.lang3.time.DateFormatUtils;

import java.util.Date;
import java.util.List;

/**
 * Created by wangzhiwei on 17/9/7.
 */
public interface CalculationMethod {
    List<LendTrialResp> getLendTrialList(LendTrialReq lendTrialReq);

    /**
     * 适用的算息方法 enum
     */
    CalculationMethodEnum fitMethodName();


    default void checkPostCalcConstraints(LendTrialReq lendTrialReq, List<LendTrialResp> lendTrialResps) {
        lendTrialResps.forEach(lendTrialResp -> {
            Preconditions.checkArgument(lendTrialResp.getPrincipal() >= 0);
            Preconditions.checkArgument(lendTrialResp.getFee() >= 0);
            Preconditions.checkArgument(lendTrialResp.getTotalAmt() >= 0);
        });

        Integer sumOfPrincipal =
                lendTrialResps.stream()
                        .map(LendTrialResp::getPrincipal)
                        .reduce(0, (sum, pricipal) -> sum + pricipal);

        Preconditions.checkArgument(sumOfPrincipal.equals(lendTrialReq.getPrincipal()));
    }

    default int nullToZeroInt(Integer i) {
        return i != null ? i : 0;
    }

    /**
     * @return postVal - preVal
     */
    default int calcAmount(Integer preVal, Integer postVal) {
        return nullToZeroInt(postVal) - nullToZeroInt(preVal);
    }

    default String repayDateFrom(Date date) {
        return DateFormatUtils.format(date, "yyyy-MM-dd");
    }
}
