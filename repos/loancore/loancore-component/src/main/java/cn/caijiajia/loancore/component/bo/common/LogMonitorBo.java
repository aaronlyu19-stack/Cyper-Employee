package cn.caijiajia.loancore.component.bo.common;

import lombok.*;

/**
 * @author yinjiaqi
 * @Date 2020/11/2 16:57
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
public class LogMonitorBo {

    /**
     * 调用方
     */
    private String caller;

    /**
     * 请求id
     */
    private String requestId;

    /**
     * 指标key
     */
    private String bizKey;

    /**
     * 借据号
     */
    private String billNo;

    /**
     * 分期号
     */
    private String termId;

    /**
     * 指标描述
     */
    private String desc;

    /**
     * 是否资方试算
     */
    private Boolean fundCoreTrial;

    /**
     * 优惠券类型
     */
    private String couponType;

    /**
     * 是否会异常拦截
     */
    private boolean throwException;

    /**
     * 试算场景
     */
    private String lendTrialScene;

    private String bank;

    private String assetId;

    private String productCd;

    private String orderNo;

    /**
     * 扩展信息
     */
    private String ext;
}
