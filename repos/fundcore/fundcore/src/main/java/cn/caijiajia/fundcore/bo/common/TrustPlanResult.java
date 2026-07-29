package cn.caijiajia.fundcore.bo.common;

import lombok.*;

/**
 * 信托计划结果类
 *
 * @Author wangjingyuan
 * @Date 2019-04-10 16:51
 * @Version 1.0
 **/
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrustPlanResult {

    /**
     * 授权许可
     */
    private Boolean success;

    /**
     * 错误码
     */
    private String retCode;

    /**
     * 错误消息
     */
    private String retMsg;

    /**
     * 产品编码
     */
    private String productCode;

    /**
     * 产品名称
     */
    private String prodName;
}
