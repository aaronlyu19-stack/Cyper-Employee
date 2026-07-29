package cn.caijiajia.fundcore.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wangyue
 */
@Getter
@AllArgsConstructor
public enum ReconDiffEnum {

    //对账差异类型
    AMOUNT_DIF("AMOUNT_DIF","金额差异"),
    STATUS_DIF("STATUS_DIF","状态差异"),
    HB_SINGLE_OUT("HB_SINGLE_OUT","还呗掉单"),
    BANK_SINGLE_OUT("BANK_SINGLE_OUT","资金方掉单");

    /**
     * 码值
     */
    private final String code;

    /**
     * 描述信息
     */
    private final String msg;

}
