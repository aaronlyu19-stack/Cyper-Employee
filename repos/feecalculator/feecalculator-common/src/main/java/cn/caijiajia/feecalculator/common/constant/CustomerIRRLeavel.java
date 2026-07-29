package cn.caijiajia.feecalculator.common.constant;

import com.google.common.collect.Sets;

import java.math.BigDecimal;
import java.util.Set;

/**
 * 对客IRR阶梯等级
 * @author yinjiaqi
 * @Date 2018/7/17 下午6:01
 */
public class CustomerIRRLeavel {

    public final Set<BigDecimal> customerIRRLeavelSet = Sets.newTreeSet();

    public static final CustomerIRRLeavel me = new CustomerIRRLeavel();

    private CustomerIRRLeavel() {
        customerIRRLeavelSet.add(BigDecimal.valueOf(CUSTOMERIRR_8));
        customerIRRLeavelSet.add(BigDecimal.valueOf(CUSTOMERIRR_9));
        customerIRRLeavelSet.add(BigDecimal.valueOf(CUSTOMERIRR_10));
        customerIRRLeavelSet.add(BigDecimal.valueOf(CUSTOMERIRR_11));
        customerIRRLeavelSet.add(BigDecimal.valueOf(CUSTOMERIRR_12));
        customerIRRLeavelSet.add(BigDecimal.valueOf(CUSTOMERIRR_13));
        customerIRRLeavelSet.add(BigDecimal.valueOf(CUSTOMERIRR_14));
        customerIRRLeavelSet.add(BigDecimal.valueOf(CUSTOMERIRR_15));
        customerIRRLeavelSet.add(BigDecimal.valueOf(CUSTOMERIRR_16));
        customerIRRLeavelSet.add(BigDecimal.valueOf(CUSTOMERIRR_17));
        customerIRRLeavelSet.add(BigDecimal.valueOf(CUSTOMERIRR_18));
        customerIRRLeavelSet.add(BigDecimal.valueOf(CUSTOMERIRR_19));
        customerIRRLeavelSet.add(BigDecimal.valueOf(CUSTOMERIRR_20));
        customerIRRLeavelSet.add(BigDecimal.valueOf(CUSTOMERIRR_21));
        customerIRRLeavelSet.add(BigDecimal.valueOf(CUSTOMERIRR_22));
        customerIRRLeavelSet.add(BigDecimal.valueOf(CUSTOMERIRR_23));
        customerIRRLeavelSet.add(BigDecimal.valueOf(CUSTOMERIRR_24));
        customerIRRLeavelSet.add(BigDecimal.valueOf(CUSTOMERIRR_25));
        customerIRRLeavelSet.add(BigDecimal.valueOf(CUSTOMERIRR_26));
        customerIRRLeavelSet.add(BigDecimal.valueOf(CUSTOMERIRR_27));
        customerIRRLeavelSet.add(BigDecimal.valueOf(CUSTOMERIRR_28));
        customerIRRLeavelSet.add(BigDecimal.valueOf(CUSTOMERIRR_29));
        customerIRRLeavelSet.add(BigDecimal.valueOf(CUSTOMERIRR_30));
        customerIRRLeavelSet.add(BigDecimal.valueOf(CUSTOMERIRR_31));
        customerIRRLeavelSet.add(BigDecimal.valueOf(CUSTOMERIRR_32));
        customerIRRLeavelSet.add(BigDecimal.valueOf(CUSTOMERIRR_33));
        customerIRRLeavelSet.add(BigDecimal.valueOf(CUSTOMERIRR_34));
        customerIRRLeavelSet.add(BigDecimal.valueOf(CUSTOMERIRR_35));
    }

    private static final double CUSTOMERIRR_8 = 0.0899;
    private static final double CUSTOMERIRR_9 = 0.0999;
    private static final double CUSTOMERIRR_10 = 0.1099;
    private static final double CUSTOMERIRR_11 = 0.1199;
    private static final double CUSTOMERIRR_12 = 0.1299;
    private static final double CUSTOMERIRR_13 = 0.1399;
    private static final double CUSTOMERIRR_14 = 0.1499;
    private static final double CUSTOMERIRR_15 = 0.1599;
    private static final double CUSTOMERIRR_16 = 0.1699;
    private static final double CUSTOMERIRR_17 = 0.1799;
    private static final double CUSTOMERIRR_18 = 0.1899;
    private static final double CUSTOMERIRR_19 = 0.1999;
    private static final double CUSTOMERIRR_20 = 0.2099;
    private static final double CUSTOMERIRR_21 = 0.2199;
    private static final double CUSTOMERIRR_22 = 0.2299;
    private static final double CUSTOMERIRR_23 = 0.2399;
    private static final double CUSTOMERIRR_24 = 0.2499;
    private static final double CUSTOMERIRR_25 = 0.2599;
    private static final double CUSTOMERIRR_26 = 0.2699;
    private static final double CUSTOMERIRR_27 = 0.2799;
    private static final double CUSTOMERIRR_28 = 0.2899;
    private static final double CUSTOMERIRR_29 = 0.2999;
    private static final double CUSTOMERIRR_30 = 0.3099;
    private static final double CUSTOMERIRR_31 = 0.3199;
    private static final double CUSTOMERIRR_32 = 0.3299;
    private static final double CUSTOMERIRR_33 = 0.3399;
    private static final double CUSTOMERIRR_34 = 0.3499;
    private static final double CUSTOMERIRR_35 = 0.3599;
}
