package cn.caijiajia.repayengine.domain.bill.deduct.extend;

import lombok.Data;

/**
 * @author liMingLiang
 * @date 2020/5/28
 */
@Data
public class LoanTagCalcExport {

    /**
     * payment扣款bizCode标记
     */
    private String bizCodeFlag;

    /**
     * 清分标记
     */
    private String splitAmountFlag;
}
