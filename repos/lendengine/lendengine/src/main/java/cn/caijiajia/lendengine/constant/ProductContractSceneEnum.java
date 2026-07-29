package cn.caijiajia.lendengine.constant;

import lombok.Getter;

/**
 * 协议场景枚举
 *
 * @author fuxiaofei
 * at 2022/6/23 11:45 上午
 */
@Getter
public enum ProductContractSceneEnum {

    LEND_PRODUCT("产品借款"),
    CREDIT_PRODUCT("产品授信");

    private String des;

    ProductContractSceneEnum(String des) {
        this.des = des;
    }

}
