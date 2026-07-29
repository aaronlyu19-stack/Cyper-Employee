package cn.caijiajia.payment.common.resp.base;

import cn.caijiajia.payment.common.enums.RespCodeEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 请求失败结果包装类
 *
 * @param <T>
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class FailResponse<T> extends ResponseData<T> {

    public FailResponse(RespCodeEnum respCodeEnum) {
        super(Boolean.FALSE, respCodeEnum.getCode(), respCodeEnum.getDesc(), null);
    }

    /**
     * 失败响应
     *
     * @param msg 失败原因
     */
    public FailResponse(String msg) {
        super(Boolean.FALSE, RespCodeEnum.ERROR.getCode(), msg, null);
    }

    /**
     * 失败响应
     *
     * @param code 失败code
     * @param msg 失败原因
     */
    public FailResponse(String code,String msg) {
        super(Boolean.FALSE, code, msg, null);
    }

    public FailResponse(RespCodeEnum respCodeEnum, T data) {
        super(Boolean.FALSE, respCodeEnum.getCode(), respCodeEnum.getDesc(), data);
    }
}
