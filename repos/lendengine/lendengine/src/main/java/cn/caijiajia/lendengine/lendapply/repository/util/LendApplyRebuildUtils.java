package cn.caijiajia.lendengine.lendapply.repository.util;

import cn.caijiajia.lendengine.service.lendapply.LendApply;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * @author handian
 * @Date 2022/3/29 11:08
 * @Description:
 */
public class LendApplyRebuildUtils {

    public static String REBUILD_KEY = "derivedType";
    public static String REBUILD_LEND_FAILED = "rebuildOrder_lendFailed";
    public static String REBUILD_LEND_OVER = "rebuildOrder_overLend";
    public static String LEND_LOCATION_LABEL = "lendLocationLabel";//借款所在地
    public static void extendFiledPutRebuildInfo(LendApply lendApply, String type) {
        Map<String, Object> extend = Optional.ofNullable(lendApply.getExtField()).orElseGet(HashMap::new);
        extend.put(REBUILD_KEY, type);
        lendApply.setExtField(extend);
    }

    /**
     * 扩展表 新增借款所在地信息
     *
     * @param lendApply 借款申请表
     * @param lendLocationLabel 借款所在地信息
     */
    public static void extendFiledPutLocation(LendApply lendApply,String lendLocationLabel) {
        Map<String, Object> extend = Optional.ofNullable(lendApply.getExtField()).orElseGet(HashMap::new);
        extend.put(LEND_LOCATION_LABEL, lendLocationLabel);
        lendApply.setExtField(extend);
    }
}
