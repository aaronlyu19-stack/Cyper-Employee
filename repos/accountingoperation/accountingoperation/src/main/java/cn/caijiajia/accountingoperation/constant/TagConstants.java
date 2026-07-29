package cn.caijiajia.accountingoperation.constant;

import cn.caijiajia.accountingoperation.common.constants.tag.TagGroupEnum;

/**
 * @author yuyizhao
 */
public class TagConstants {

    public static boolean orderLevelTagGroup(TagGroupEnum groupEnum) {
        return groupEnum == TagGroupEnum.HANDLE || groupEnum == TagGroupEnum.OUT_TABLE;
    }
}
