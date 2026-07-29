package cn.caijiajia.lendengine.common.constant;

import lombok.Getter;

/**
 * Created by heshuyuan on 17/5/17.
 */
@Deprecated
public enum VcodeSceneCode {
    //数禾发，第三方发,不发
    DEFAULT("DEFAULT"), THIRD_PARTY("DEFAULT"),NONE("NONE");

    @Getter
    private String caption;

    private VcodeSceneCode(String caption) {
        this.caption = caption;
    }

    public static boolean isDefault(String value) {
        return DEFAULT.name().equals(value);
    }

    public static boolean isDefault(VcodeSceneCode value) {
        return DEFAULT.equals(value);
    }

    public boolean isDefault() {
        return DEFAULT.equals(this);
    }

    public static boolean isThirdParty(String value) {
        return THIRD_PARTY.name().equals(value);
    }

    public static boolean isThirdParty(VcodeSceneCode value) {
        return THIRD_PARTY.equals(value);
    }

    public boolean isThirdParty() {
        return THIRD_PARTY.equals(this);
    }

    public static boolean isNone(String value) {
        return NONE.name().equals(value);
    }

    public static boolean isNone(VcodeSceneCode value) {
        return NONE.equals(value);
    }

    public boolean isNone() {
        return NONE.equals(this);
    }
}
