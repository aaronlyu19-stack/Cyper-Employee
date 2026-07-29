package cn.caijiajia.paymentengine.util;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.paymentengine.common.enums.HBCode;

/**
 * @description: 异常处理类
 * @author: wuqingwu
 * @create: 2021/11/06 11:15
 */
public class PEExceptionUtils {

    public static CjjServerException newServerException(HBCode hbCode) {
        if (hbCode != null) {
            return new CjjServerException(hbCode.getCode(), hbCode.getMsg());
        }
        return new CjjServerException();
    }

    public static CjjServerException newServerException(HBCode hbCode, Throwable e) {
        if (hbCode != null) {
            return new CjjServerException(hbCode.getCode(), hbCode.getMsg(), e);
        }
        return new CjjServerException();
    }

    public static CjjServerException newServerException(Integer code, String msg) {
        if (code != null) {
            return new CjjServerException(code, msg);
        }
        return new CjjServerException();
    }

    public static CjjServerException newServerException(HBCode hbCode, Object... arguments) {
        if (hbCode != null) {
            return new CjjServerException(hbCode.getCode(),
                    String.format(hbCode.getMsg(), arguments));
        }
        return new CjjServerException();
    }
}
