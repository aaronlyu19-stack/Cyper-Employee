package cn.caijiajia.paymentengine.common.enums;

/**
 * @program paymentcore-parent
 * @description: 打款过程涉及的步骤
 * @author: moruihai
 * @create: 2019/04/18 14:56
 */
public enum DepositHandleSubStatusEnum {
    /**
     * 初始
     */
    ININT("初始"),
    PRDEPOSIT("预打款"),
    PAYING("支付处理"),
    PAYSUCESS("支付成功"),
    PAYFAIL("支付失败"),
    NOTICESETTLEMENTRESULT("通知结算系统结果"),
    AFTERDEPOSIT("打款后处理"),

    FINAL("流程结束");

    private String caption;

    private DepositHandleSubStatusEnum(String caption) {
        this.caption = caption;
    }

    public String getCaption() {
        return this.caption;
    }

    public static boolean isFinal(String value) {
        return FINAL.equals(DepositHandleSubStatusEnum.valueOf(value));
    }

    public static boolean isFinal(DepositHandleSubStatusEnum value) {
        return FINAL.equals(value);
    }

    public static boolean paying(String value) {
        return PAYING.equals(DepositHandleSubStatusEnum.valueOf(value));
    }

    public static boolean paying(DepositHandleSubStatusEnum value) {
        return PAYING.equals(value);
    }

    public static boolean payFinal(String value) {
        return (PAYSUCESS.equals(DepositHandleSubStatusEnum.valueOf(value)) || (PAYFAIL.equals(DepositHandleSubStatusEnum.valueOf(value))));
    }

    public static boolean payFinal(DepositHandleSubStatusEnum value) {
        return (PAYSUCESS.equals(value) || PAYFAIL.equals(value));
    }

    public static boolean isPreDeposit(String value) {
        return PRDEPOSIT.equals(DepositHandleSubStatusEnum.valueOf(value));
    }

    public static boolean isPreDeposit(DepositHandleSubStatusEnum value) {
        return PRDEPOSIT.equals(value);
    }

    public static boolean isAfterDeposit(String value) {
        return AFTERDEPOSIT.equals(DepositHandleSubStatusEnum.valueOf(value));
    }

    public static boolean isAfterDeposit(DepositHandleSubStatusEnum value) {
        return AFTERDEPOSIT.equals(value);
    }

    public static boolean isPaySuccess(String value) {
        return PAYSUCESS.equals(DepositHandleSubStatusEnum.valueOf(value));
    }

    public static boolean isPaySuccess(DepositHandleSubStatusEnum value) {
        return PAYSUCESS.equals(value);
    }

    public static boolean isPayFail(String value) {
        return PAYFAIL.equals(DepositHandleSubStatusEnum.valueOf(value));
    }

    public static boolean isPayFail(DepositHandleSubStatusEnum value) {
        return PAYFAIL.equals(value);
    }

    public static boolean isInit(String value) {
        return ININT.equals(DepositHandleSubStatusEnum.valueOf(value));
    }

    public static boolean isInit(DepositHandleSubStatusEnum value) {
        return ININT.equals(value);
    }

}
