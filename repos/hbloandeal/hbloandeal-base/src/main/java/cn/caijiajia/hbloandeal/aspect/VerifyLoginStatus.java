package cn.caijiajia.hbloandeal.aspect;

/**
 * @author wangtingting
 */

public enum  VerifyLoginStatus {
    VERIFY_SESSION("验session"), VERIFY_TOKEN("验token");
    VerifyLoginStatus(String caption){
        this.caption = caption;
    }

    private String caption;
}
