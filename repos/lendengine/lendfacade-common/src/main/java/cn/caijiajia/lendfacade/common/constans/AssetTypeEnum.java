package cn.caijiajia.lendfacade.common.constans;

public enum AssetTypeEnum {

    HEAVY("重资产"),
    LIGHT("轻资产"),

    ;
    private String desc;

    AssetTypeEnum(String desc) {
        this.desc = desc;
    }
}
