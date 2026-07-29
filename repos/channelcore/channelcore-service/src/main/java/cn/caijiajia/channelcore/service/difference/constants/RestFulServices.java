package cn.caijiajia.channelcore.service.difference.constants;


import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 通用流程服务名
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/25
 */
@Getter
@AllArgsConstructor
public enum RestFulServices {

    /**
     * 渠道请求加解密服务
     */
    CRYPT_REQUEST("cryptRequest", "渠道请求加解密服务"),
    /**
     * 服务降级
     */
    SERVICE_DEGRADATION("serviceDegradation", "服务降级"),
    /**
     * 公参校验
     */
    PUBLIC_PARAM_CHECK("publicParamCheck", "公参校验"),
    /**
     * 授信回调
     */
    CREDIT_APPLY_NOTIFY("creditApplyNotify", "授信回调"),
    /**
     * 订单回调
     */
    LEND_ORDER_NOTIFY("lendOrderNotify", "订单状态回调"),
    /**
     * 还款计划回调
     */
    REPAY_PLAN_NOTIFY("repayPlanNotify", "还款计划回调"),
    /**
     * 管制码
     */
    BLOCK_CODE("blockCode","管制码"),
    /**
     * 重资产账户有效期过期
     */
    ACCOUNT_EXPIRE("accountExpire","重资产账户有效期过期"),
    /**
     * API渠道发放优惠券
     */
    CREATE_COUPON("createCoupon","API渠道发放优惠券"),
    /**
     * 参数映射服务
     */
    SERVICE_CONVERT("serviceConvert","参数映射服务"),
    /**
     * 参数映射服务_接口
     */
    SERVICE_CONVERT_INTERFACE_CODE("serviceConvertInterfaceCode","参数映射服务_接口"),

    /**
     * 参数-字段映射服务
     */
    FIELD_HANDLE("fieldHandle","参数-字段映射服务"),
    /**
     * 异常处理
     */
    EXCEPTION_HANDLE("exceptionHandle","异常处理"),
    /**
     * 文件映射服务
     */
    FILE_CONVERT("fileConvert","文件映射服务"),
    /**
     * 文件加解密服务
     */
    FILE_CRYPT("fileCrypt","文件加解密服务"),
    /**
     * 文件处理服务
     */
    FILE_HANDLE("fileHandle","文件处理服务"),

    /**
     * 账户注销
     */
    CLOSE_ACCOUNT("closeAccount","账户注销处理服务"),

    ;

    /**
     * 服务名
     */
    private final String serviceId;
    /**
     * 服务描述
     */
    private final String desc;
}
