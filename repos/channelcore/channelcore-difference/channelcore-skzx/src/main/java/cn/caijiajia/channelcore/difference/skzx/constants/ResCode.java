package cn.caijiajia.channelcore.difference.skzx.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 公共错误码
 * 200即成功，非200即为失败，失败响应码合作方可自行定义
 * 只有在内部系统处理请求出现异常时返回非 200 值。
 * 其他错误情况请返回 200，具体错误信息使用各个接口内的状态字段返
 * 返回非 200 时，智信系统会认为有异常，不再处理 output 中的内容，并且后续会进行重试
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/26
 */
@Getter
@AllArgsConstructor
public enum ResCode {
    /**
     * 成功
     */
    SUCCESS("200", "success"),
    /**
     * 业务异常
     */
    BIZ_ERROR("500", "业务异常"),
    /**
     * 缺少参数
     */
    PARAM_ERROR("400", "缺少参数"),

    ;

    /**
     * 响应码
     */
    private final String code;
    /**
     * 响应信息
     */
    private final String msg;
}
