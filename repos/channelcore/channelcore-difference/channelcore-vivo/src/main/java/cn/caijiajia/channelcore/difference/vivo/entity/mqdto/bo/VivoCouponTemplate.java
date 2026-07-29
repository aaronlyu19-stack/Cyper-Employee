package cn.caijiajia.channelcore.difference.vivo.entity.mqdto.bo;

import lombok.*;

import java.io.Serializable;

/**
 * <pre>
 * 优惠券模板信息
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/2/22
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VivoCouponTemplate implements Serializable {
    private static final long serialVersionUID = -4462996376321718018L;
    /**
     * 优惠券模板编码
     **/
    private String couponTemplateId;
    /**
     * 优惠券模板名称
     **/
    private String couponTemplateName;
    /**
     * 优惠券类型
     * 1：借款券，2：还款券
     **/
    @Builder.Default
    private Integer couponType = 1;
    /**
     * 券面名称
     **/
    private String couponDisplayTitle;
    /**
     * 优惠券规则说明
     **/
    private String useRuleNote;
    /**
     * 优惠券规则文本描述列表
     **/
    private String useRuleList;
    /**
     * 优惠期限
     **/
    private VivoPeriodEffect periodEffect;
    /**
     * 折扣规则
     **/
    private VivoDiscountRule discountRule;
    /**
     * 借款规则
     **/
    private VivoLoanStrategy loanStrategy;
    /**
     * 还款规则
     **/
    private VivoRepayStrategy repayStrategy;

}