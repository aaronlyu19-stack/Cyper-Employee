package cn.caijiajia.hbloandeal.common.constant;

public enum RepaySceneEnum {

    NORMAL("主营还款"), H5("H5流程");

    private String desc;

    RepaySceneEnum(String desc) {
        this.desc = desc;
    }

    public String getDesc(){
        return desc;
    }
}
