package cn.caijiajia.channelcore.difference.jingdong.absfactory.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 响应码枚举类，用于定义和管理业务处理过程中的各类返回码信息，
 * 包含返回码、对应的描述以及处理结果类型（成功、失败可重试、失败不可重试）。
 *
 * @author wangtaotao
 * @version 1.0
 */
@Getter
@AllArgsConstructor
public enum ResponseCode {
    /**
     * 处理成功的返回码。
     * 表示业务请求已成功处理。
     */
    CF0000("CF0000", "处理成功", ResultType.SUCCESS),
    /**
     * 数据参数错误的返回码。
     * 表示请求中携带的数据参数存在错误，该错误不可通过重试解决。
     */
    CF0002("CF0002", "数据参数错误", ResultType.FAILURE_NOT_RETRYABLE),
    /**
     * 贷款单不存在的返回码。
     * 表示请求中涉及的贷款单在系统中不存在，此错误不可重试。
     */
    CF0004("CF0004", "贷款单不存在", ResultType.FAILURE_NOT_RETRYABLE),
    /**
     * 贷款单合同号重复的返回码。
     * 表示提交的贷款单合同号在系统中已存在，不可通过重试解决。
     */
    CF0105("CF0105", "贷款单合同号重复", ResultType.FAILURE_NOT_RETRYABLE),
    /**
     * 处于时间管控期内的返回码。
     * 表示当前操作处于时间管控范围内，无法进行，此错误不可重试。
     */
    CF0902("CF0902", "处于时间管控期内", ResultType.FAILURE_NOT_RETRYABLE),
    /**
     * 处于流量管控期内的返回码。
     * 表示当前系统流量达到管控限制，请求失败，但可通过重试来尝试再次请求。
     */
    CF0903("CF0903", "处于流量管控期内", ResultType.FAILURE_RETRYABLE),
    /**
     * 未知异常的返回码。
     * 表示在业务处理过程中发生了未知异常，可通过重试来尝试解决。
     */
    CF9999("CF9999", "未知异常", ResultType.FAILURE_RETRYABLE);

    /**
     * 具体的返回码。
     */
    private final String code;
    /**
     * 返回码对应的详细描述信息。
     */
    private final String description;
    /**
     * 返回码对应的结果类型。
     */
    private final ResultType resultType;

    /**
     * 根据传入的返回码查找对应的响应码枚举实例。
     *
     * @param code 要查找的返回码
     * @return 对应的响应码枚举实例
     */
    public static ResponseCode fromCode(String code) {
        for (ResponseCode responseCode : values()) {
            if (responseCode.code.equals(code)) {
                return responseCode;
            }
        }
        return ResponseCode.CF9999;
    }


    /**
     * 结果类型的枚举，用于区分业务处理结果是成功、失败不可重试还是失败可重试。
     */
    public enum ResultType {
        /**
         * 表示业务处理成功。
         */
        SUCCESS,
        /**
         * 表示业务处理失败，且该失败情况不可通过重试解决。
         */
        FAILURE_NOT_RETRYABLE,
        /**
         * 表示业务处理失败，但该失败情况可通过重试来尝试解决。
         */
        FAILURE_RETRYABLE
    }
}