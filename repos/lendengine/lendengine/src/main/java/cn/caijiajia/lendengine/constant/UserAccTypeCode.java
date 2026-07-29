package cn.caijiajia.lendengine.constant;

import lombok.Getter;

public enum UserAccTypeCode {

    /**
     * userAccTypeCode
     */
    HEAVY_ASSET("重资产"),
    LIGHT_ASSET("轻资产");

    @Getter
    private final String caption;

    UserAccTypeCode(String caption) {
        this.caption = caption;
    }


    public static boolean isHeavyAsset(String value) {
        return HEAVY_ASSET.name().equals(value);
    }

    public static boolean isHeavyAsset(UserAccTypeCode value) {
        return HEAVY_ASSET.equals(value);
    }

    public static boolean isLightAsset(String value) {
        return LIGHT_ASSET.name().equals(value);
    }

    public static boolean isLightAsset(UserAccTypeCode value) {
        return LIGHT_ASSET.equals(value);
    }

    public boolean isHeavyAsset() {
        return HEAVY_ASSET.equals(this);
    }

    public boolean isLightAsset() {
        return LIGHT_ASSET.equals(this);
    }
}
