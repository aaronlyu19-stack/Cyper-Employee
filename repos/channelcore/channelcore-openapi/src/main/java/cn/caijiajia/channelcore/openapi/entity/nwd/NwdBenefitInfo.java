package cn.caijiajia.channelcore.openapi.entity.nwd;

import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;

/**
 * 你我贷权益对象
 */
@Getter
@Setter
@NoArgsConstructor
public class NwdBenefitInfo {


    /**
     * 权益卡名称（最多4个汉字）
     */
    private String benefitName;

    /**
     * 权益卡价格（单位：分，上限1200元）
     */
    private Integer benefitAmount;

    /**
     * 权益卡的权益介绍详情页链接
     */
    private String benefitUrl;

    /**
     * 生活类权益特权数量
     */
    private Integer discountNumber;

    /**
     * 生活类权益可省金额（单位：分）
     */
    private Integer discountAmount;

    /**
     * 包含的金融权益
     * 0:无
     * FAST:加速放款
     * PASS_RATE:高通过率
     * SERVICE:专属客服
     * REFUND7:7天可退
     * 多个权益用逗号分隔，0不允许和其他枚举值一起传回
     */
    private String financeBenefit;

    /**
     * 权益卡有效期天数
     */
    private Integer benefitExpireDay;


}