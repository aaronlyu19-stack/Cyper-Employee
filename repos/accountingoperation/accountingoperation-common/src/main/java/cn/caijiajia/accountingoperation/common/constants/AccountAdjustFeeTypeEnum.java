package cn.caijiajia.accountingoperation.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * date 2019/7/15
 * time 下午2:40
 *
 * @author lilongsheng
 */
@AllArgsConstructor
@Getter
public enum AccountAdjustFeeTypeEnum {
    FEE("001","手续费","FEE"),
    LATE_FEE("002","滞纳金","LATE_FEE"),
    INTEREST("003","罚息","INTEREST"),
    WARRANTY_FEE("004","担保费","WARRANTY_FEE"),
    PRINCIPAL("005","本金","PRINCIPAL"),
    EARLY_SETTLE_FEE("006", "提前结清手续费","EARLY_SETTLE_FEE"),
    AMC_FEE("007", "资产咨询顾问服务费","AMC_FEE");

    private String code;
    private String name;
    private String biaName;

}
