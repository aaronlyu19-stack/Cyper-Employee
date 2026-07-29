package cn.caijiajia.paymentengine.common.enums;

/**
 * 子流程处理结果
 */
public enum DepositProcessCodeEnum {

    PROCESSING("处理中"),
    SUCCESS("成功"),
    FAILURE("失败");
    private String caption;

    private DepositProcessCodeEnum(String caption) {
        this.caption = caption;
    }

    public String getCaption() {
        return this.caption;
    }

    public static boolean isSucess(String value) {
        return SUCCESS.equals(DepositProcessCodeEnum.valueOf(value));
    }

    public static boolean isSucess(DepositProcessCodeEnum value) {
        return SUCCESS.equals(value);
    }

    public static boolean isProcessing(String value) {
        return PROCESSING.equals(DepositProcessCodeEnum.valueOf(value));
    }

    public static boolean isProcessing(DepositProcessCodeEnum value) {
        return PROCESSING.equals(value);
    }

}
