package cn.caijiajia.lendengine.controller.util;

import cn.caijiajia.lendengine.base.LELogger;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.resp.LendengineBaseResp;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * @author : wangtingting
 * @version V1.0
 * @Project: lendengine-parent
 * @Package cn.caijiajia.lendengine.controller.util
 * @Description:
 * @date Date : 2018年07月13日 上午10:54
 */
@Slf4j
public class LERespUtil {

    /**
     * 借款确认特殊处理code
     */
    public static List<Integer> confirmsErrorCods = Lists.newArrayList(ErrorRspCode.LEND_LIMIT_TRANSFINITE.getCode(),
            ErrorRspCode.EXISTS_OTHER_PRECESSING_ORDER_ERROR.getCode(), ErrorRspCode.PRICING_TRANSFINITE_PRODUCT_FEE_LIMIT.getCode());

    public static <T extends LendengineBaseResp> T respSuccess(T resp) {
        resp.success();
        return resp;
    }

    public static <T extends LendengineBaseResp> T respFail(Throwable t, Class<T> tClass) {
        try {
            if (t != null)
                LELogger.getInstance().logWarn(t, "处理错误：" + t.getMessage());
            T baseResp = tClass.newInstance();
            baseResp.fail(t);
            return baseResp;
        } catch (Exception e) {
            throw ExceptionUtils.innerError(e.getMessage());
        }
    }

    public static <T extends LendengineBaseResp> T respFail(T t, ErrorRspCode errorRspCode) {
        if (t != null) {
            t.setRespCode(errorRspCode.getCode());
            t.setRespMsg(errorRspCode.getMsg());
        }
        return t;
    }
}
