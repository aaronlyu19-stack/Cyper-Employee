package cn.caijiajia.feecalculator.common.constant;

/**
 * @author zhangxin
 * @date 2020-01-02 15:39
 */
public enum EarlySettleJudgeTypeEnum {

    ALL("全部结清"),
    PRINCIPAL_AND_FEE("本息结清"),
    PRINCIPAL_AND_FEE_AND_WARRANTY_IN_SETTLE("本息及切点内子保费结清");

    private String desc;

    EarlySettleJudgeTypeEnum(String desc){
        this.desc = desc;
    }
}
