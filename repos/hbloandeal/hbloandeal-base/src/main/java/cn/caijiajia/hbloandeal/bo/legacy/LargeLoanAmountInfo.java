package cn.caijiajia.hbloandeal.bo.legacy;

import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import lombok.Data;

import java.util.Date;

/**
 * Created by Terry on 2019/11/7.
 */
@Data
public class LargeLoanAmountInfo {
    private BusinessTypeEnum accountType = BusinessTypeEnum.TT_CASH;
    /**
     * 可用额度，大额贷产品的准确额度信息
     */
    private Integer availableLimit = 0;
    /**
     * 授信额度
     */
    private Integer creditLimit = 0;

    private Date creditEndDate;

    private boolean hasLargeLoan = true;

    boolean inTT() {
        return BusinessTypeEnum.TRAFFIC_TRANSFER.equals(accountType);
    }

    boolean inTTCash() {
        return BusinessTypeEnum.TT_CASH.equals(accountType);

    }
}
