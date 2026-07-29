package cn.caijiajia.lendengine.common.constant;

import lombok.Getter;

/**
 * 借款阻断来源
 * create by fuxiaofei
 * at 2022/4/4 4:14 下午
 * @author fuxiaofei
 */
@Getter
public enum LendBlockSupplierEnum {

    /**
     * 补件项为风险返回
     */
    RISK("风险"),
    /**
     * 补件项为资方返回
     */
    BANK("资方"),
    /**
     * 补件项为产品配置
     */
    PRODUCT("产品"),
    ;

    LendBlockSupplierEnum(String desc) {
        this.desc = desc;
    }

    /**
     * 描述
     */
    private String desc;

}
