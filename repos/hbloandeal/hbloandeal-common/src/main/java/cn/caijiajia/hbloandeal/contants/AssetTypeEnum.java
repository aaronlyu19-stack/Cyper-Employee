package cn.caijiajia.hbloandeal.contants;

public enum AssetTypeEnum {
    HEAVY_ASSET("重资产"),
    LIGHT_ASSET("轻资产"),
    TOTAL_ASSET("轻重资产");

    private String desc;

    AssetTypeEnum(String desc) {
        this.desc = desc;
    }
}
