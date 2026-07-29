package cn.caijiajia.hbloandeal.bo;

public enum RepayResultStatusEnum {

    RESULT_STATUS_FAILED("还款失败"), RESULT_STATUS_SUCCESS("还款成功"), RESULT_STATUS_PROCESSING("还款中");

    private String describe;


    RepayResultStatusEnum(String describe) {
        this.describe = describe;
    }

    public String getDescribe() {
        return describe;
    }
}
