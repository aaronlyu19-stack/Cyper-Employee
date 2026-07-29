package cn.caijiajia.lendengine.service.lend.v4.service.riskbizblock.util;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.lendengine.util.ExceptionUtils;

/**
 * @author limingliang
 */
public class RiskBizBlockV4Utils {

    private RiskBizBlockV4Utils() {
    }

    public static String convertAssetScene(UserAccTypeCode userAccType) {
        if (UserAccTypeCode.LIGHT_ASSET == userAccType) {
            return "Light";
        }
        if (UserAccTypeCode.HEAVY_ASSET == userAccType) {
            return "Heavy";
        }
        throw ExceptionUtils.newClientException(ErrorRspCode.ENUM_CONVERT_EXCEPTION, UserAccTypeCode.class.getSimpleName(), userAccType);
    }
}
