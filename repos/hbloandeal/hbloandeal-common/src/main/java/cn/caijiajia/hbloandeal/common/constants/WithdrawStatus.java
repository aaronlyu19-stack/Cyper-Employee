package cn.caijiajia.hbloandeal.common.constants;

public enum WithdrawStatus {

    ABORT,

    PROCESSING,

    SUCCESS,

    FAILURE;

    public String getDesc(String name) {
        switch (name) {
            case "PROCESSING":
                return "提现处理中";
            case "SUCCESS":
                return "提现成功";
            case "ABORT":
            case "FAILURE":
                return "提现失败";
            default:
                return null;
        }

    }
}
