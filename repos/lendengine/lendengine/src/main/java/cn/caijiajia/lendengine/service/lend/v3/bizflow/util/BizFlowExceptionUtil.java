package cn.caijiajia.lendengine.service.lend.v3.bizflow.util;

import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.lendfront.util.LFExceptionUtils;
import cn.caijiajia.lendengine.service.lend.light.LightLendRouteContext;

import java.util.Optional;

public class BizFlowExceptionUtil {

    public static void throwException(LendRouteContextV3 context, ErrorRspCode errorRspCode) {
        throwException(context, errorRspCode.getCode(), errorRspCode.getMsg());
    }

    public static void throwException(LightLendRouteContext context, ErrorRspCode errorRspCode) {
        throwException(context, errorRspCode.getCode(), errorRspCode.getMsg());
    }


    public static void throwException(LendRouteContextV3 context, int code, String message) {
        context.getLendRouteV3Resp().setRespCode(code);
        context.getLendRouteV3Resp().setRespMsg(message);
        context.getLendRouteV3Resp().setStageList(null);
        context.getLendRouteV3Resp().setRepayTypList(null);
        throw LFExceptionUtils.newClientException(code, message);
    }

    public static void throwException(LightLendRouteContext context, int code, String message) {
        LendRouteV3Resp lightLendRouteResp = Optional.ofNullable(context.getLendRouteResp()).orElseGet(LendRouteV3Resp::new);
        context.setLendRouteResp(lightLendRouteResp);

        context.getLendRouteResp().setRespCode(code);
        context.getLendRouteResp().setRespMsg(message);

        throw LFExceptionUtils.newClientException(code, message);
    }

    public static void throwException(int code, String message) {
        throw LFExceptionUtils.newClientException(code, message);
    }

    public static void throwException(ErrorRspCode errorRspCode) {
        throwException(errorRspCode.getCode(), errorRspCode.getMsg());

    }
}
