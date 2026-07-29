package cn.caijiajia.lendengine.service.loan;

public enum TFBPPSynStatusEnum {
    /**
     * 交易成功
     */
    S_000("SUCCESS"),
    /**
     * 交易失败
     */
    E_000("交易失败");

    private String desc;

    TFBPPSynStatusEnum(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }

}
