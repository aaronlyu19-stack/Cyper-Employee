package cn.caijiajia.customeroperation.common.resp;

import cn.caijiajia.customeroperation.common.enums.CodeEnum;
import lombok.Data;

/**
 * 功能描述:客户中心注销结果
 *
 * @author 刘豪
 * @date 2024/5/24 10:36
 */
@Data
public class CustomerCloseResp {

    /**
     * 失败message
     */
    private String failedReason;
    /**
     * 失败Code
     */
    private Integer failedCode;
    /**
     * 注销成功状态:通过;拒绝(默认)
     */
    private Boolean success = true;

    /**
     * 私有构造器,防止外部直接实例化
     */
    private CustomerCloseResp() {
    }

    /**
     * 构造成功响应
     *
     * @return 成功的客户注销响应
     */
    public static CustomerCloseResp success() {
        return new CustomerCloseResp();
    }

    /**
     * 构造失败响应
     *
     * @param codeEnum 错误码枚举
     * @return 失败的客户注销响应
     */
    public static CustomerCloseResp fail(CodeEnum codeEnum) {
        CustomerCloseResp resp = new CustomerCloseResp();
        resp.failedReason = codeEnum.getDesc();
        resp.failedCode = codeEnum.getCode();
        resp.success = false;
        return resp;
    }

    /**
     * 构造失败响应
     *
     * @param failedReason 失败原因
     * @param failedCode   失败码
     * @return 失败的客户注销响应
     */
    public static CustomerCloseResp fail(String failedReason, int failedCode) {
        CustomerCloseResp resp = new CustomerCloseResp();
        resp.failedReason = failedReason;
        resp.failedCode = failedCode;
        resp.success = false;
        return resp;
    }
}
