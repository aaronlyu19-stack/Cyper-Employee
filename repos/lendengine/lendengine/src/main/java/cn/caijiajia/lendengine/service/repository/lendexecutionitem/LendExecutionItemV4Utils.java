package cn.caijiajia.lendengine.service.repository.lendexecutionitem;

import cn.caijiajia.lendengine.service.lend.v4.constants.LendPhaseConstants;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;

/**
 * @author limingliang
 */
public class LendExecutionItemV4Utils {

    private static final String KEY_VERSION = "version";
    private static final String VERSION_VALUE = "V4";

    private LendExecutionItemV4Utils() {
    }

    public static String buildExtInfoForV4LendMatchV2() {
        JSONObject josn = buildExtInfoForV4(null);
        josn.put(LendPhaseConstants.KEY_LEND_MATCH_V2, "insert");
        return josn.toJSONString();
    }

    public static String buildExtInfoForV4LendSubmit(String extInfo) {
        JSONObject json = null;
        if (StringUtils.isNotBlank(extInfo)) {
            json = JSON.parseObject(extInfo);
        }
        json = buildExtInfoForV4(json);
        json.put(LendPhaseConstants.KEY_LEND_SUBMIT, "insert");
        return json.toJSONString();
    }

    public static JSONObject buildExtInfoForV4(JSONObject json) {
        if (json == null) {
            json = new JSONObject();
        }
        json.put(KEY_VERSION, VERSION_VALUE);
        return json;
    }

    public static boolean isVersionV4(String extInfo) {
        JSONObject json = JSON.parseObject(extInfo);
        if (json == null) {
            return false;
        }
        String version = json.getString(KEY_VERSION);
        return VERSION_VALUE.equals(version);
    }
}
