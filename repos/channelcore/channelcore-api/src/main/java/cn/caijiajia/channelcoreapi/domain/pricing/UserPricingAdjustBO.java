package cn.caijiajia.channelcoreapi.domain.pricing;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;

/**
 * <pre>
 * 调价记录
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/10
 */
@Setter
@Getter
@ToString
public class UserPricingAdjustBO {

    /**
     * 用户uid
     */
    private String uid;

    /**
     * 产品代码
     */
    private String productCd;

    /**
     * 渠道
     */
    private String channel;

    /**
     * 营销定价值
     */
    private Double marketing;

    /**
     * 用户费率等级前值
     */
    private String preUserLevel;

    /**
     * 用户费率等级后值
     */
    private String postUserLevel;

    /**
     * 分期
     */
    private String stageNo;

    /**
     * 费率前值
     */
    private Double preFeeValue;

    /**
     * 费率后值
     */
    private Double postFeeValue;

    /**
     * 更新时间
     */
    private Date updateDate;

}
