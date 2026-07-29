package cn.caijiajia.lendengine.common.constant;

/**
 * 还款计划计算途径
 */
public enum RepayPlanWay {

    /**
     * 还款方式
     */
    SELF("还呗试算"),
    BANK("资方试算");


    private String caption;

    RepayPlanWay(String caption) {
        this.caption = caption;
    }

    public static boolean isSelf(String value) {
        return SELF.name().equals(value);
    }

    public static boolean isSelf(RepayPlanWay value) {
        return SELF.equals(value);
    }

    public boolean isSelf() {
        return SELF.equals(this);
    }

    public static boolean isBank(String value) {
        return BANK.name().equals(value);
    }

    public static boolean isBank(RepayPlanWay value) {
        return BANK.equals(value);
    }

    public boolean isBank() {
        return BANK.equals(this);
    }

    public boolean isValid(String value) {
        for (RepayPlanWay way : RepayPlanWay.values()) {
            if (way.name().equals(value)) {
                return true;
            }
        }
        return false;
    }
}
