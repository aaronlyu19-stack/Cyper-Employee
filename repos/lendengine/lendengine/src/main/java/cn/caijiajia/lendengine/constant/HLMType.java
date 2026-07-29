package cn.caijiajia.lendengine.constant;

import lombok.Getter;

/**
 * 客群类型标识
 *
 * @author 付晓飞
 * @date 2022/11/17 3:03 下午
 */
@Getter
public enum HLMType {

    // 客群标识
    H("重资产"),
    L("轻资产"),
    M("轻重资产"),
    ;

    /**
     * 描述
     */
    private String desc;

    HLMType(String desc) {
        this.desc = desc;
    }

    /**
     * 是否有重资产类型
     *
     * @param type 资产类型
     * @return 是否有
     */
    public static boolean hasHeavyType(String type) {
        return H.name().equals(type) || M.name().equals(type);
    }

}
