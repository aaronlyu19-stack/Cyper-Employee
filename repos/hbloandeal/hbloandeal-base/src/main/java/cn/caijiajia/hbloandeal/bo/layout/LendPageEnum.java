package cn.caijiajia.hbloandeal.bo.layout;

/**
 * 主营借款页面布局枚举
 *
 * @author 郭永康
 * @date 2022/04/11 下午2:22
 */
public enum LendPageEnum {

    LEND_SCHEME_HEAVY_PAGE("借款试算重资产页面"),
    LEND_SCHEME_LIGHT_PAGE("借款试算轻资产页面");

    String describe;

    LendPageEnum(String describe) {
        this.describe = describe;
    }
}
