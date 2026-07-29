package cn.caijiajia.hbloandeal.contants;

/**
 * 借款订单查询场景枚举
 *
 * @author: 黄昊
 * @date: 2025/8/14 2:47 PM
 */
public enum LendOrderQuerySceneEnum {

    HOME_PAGE_EQUITY("主页权益弹窗");

    private final String scene;

    LendOrderQuerySceneEnum(String scene) {
        this.scene = scene;
    }

    public String getScene() {
        return scene;
    }
}
