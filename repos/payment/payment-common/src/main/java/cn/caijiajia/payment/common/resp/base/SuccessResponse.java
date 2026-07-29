package cn.caijiajia.payment.common.resp.base;

import cn.caijiajia.payment.common.enums.RespCodeEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 请求成功结果包装类
 *
 * @param <T>
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SuccessResponse<T> extends ResponseData<T> {

    public SuccessResponse() {
        super(Boolean.TRUE, RespCodeEnum.SUCCESS.getCode(), RespCodeEnum.SUCCESS.getDesc(), null);
    }

    public SuccessResponse(T data) {
        super(Boolean.TRUE, RespCodeEnum.SUCCESS.getCode(), RespCodeEnum.SUCCESS.getDesc(), data);
    }
}
