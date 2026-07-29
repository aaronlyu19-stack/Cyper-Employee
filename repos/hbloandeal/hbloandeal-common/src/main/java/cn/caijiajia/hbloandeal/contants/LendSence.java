package cn.caijiajia.hbloandeal.contants;

import lombok.Getter;

/**
 * 借款场景
 * @author wangtingting
 * */
public enum LendSence {
    /**
     * 借款场景
     * */
    APP("APP发起"),
    PREFERRED_LEND("还呗代偿"),
    H5("H5渠道")
    ;

    @Getter
    private String caption;

    LendSence(String caption) {
        this.caption = caption;
    }

    public static boolean isApp(String value) {
        return APP.name().equals(value);
    }

    public static boolean isApp(LendSence value) {
        return APP.equals(value);
    }

    public static boolean isPreferedLend(String value) {
        return PREFERRED_LEND.name().equals(value);
    }

    public static boolean isPreferedLend(LendSence value) {
        return PREFERRED_LEND.equals(value);
    }

    public static boolean isH5(String value) {
        return H5.name().equals(value);
    }

    public static boolean isH5(LendSence value) {
        return H5.equals(value);
    }
}
