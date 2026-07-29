package cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank;

/**
 * <pre>
 *
 * </pre>
 * Created by maxinyu on 2021-04-15.
 */
public enum RepayTrialTypeEnum {

    RETURN_BANK("资方回灌"),
    INNER_COMPUTE("内部计算");

    private String desc;

    RepayTrialTypeEnum(String desc) {
        this.desc = desc;
    }
}
