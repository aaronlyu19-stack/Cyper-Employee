package cn.caijiajia.hbloandeal.common.enums;

public enum CardPointSceneEnums {

    H_REPAY_BIND_CARD("还款流程绑新卡"),H_OPEN_BIND_CARD("还享花绑新卡");

    String desc;

    CardPointSceneEnums(String desc){
        this.desc =desc;
    }

    public String getDesc() {
        return desc;
    }
}
