package cn.caijiajia.channelcore.difference.skzx.entity.vo;

import lombok.*;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * <pre>
 * 360数科智信授信产品信息
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SkzxProductInfo implements Serializable {

    private static final long serialVersionUID = 414645507427209542L;
    /**
     * 支持期数
     * 如： 3|6|12
     */
    @NotBlank(message = "支持期数不能为空")
    private String term;
    /**
     * 利率
     */
    @Builder.Default
    @NotBlank(message = "利率不能为空")
    private Float intRate = 0F;
    /**
     * 手续费率
     */
    @Builder.Default
    @NotBlank(message = "手续费率不能为空")
    private Float feeRate = 0F;
    /**
     * 逾期费率
     */
    @Builder.Default
    @NotBlank(message = "逾期费率不能为空")
    private Float ointRate = 0F;
    /**
     * 违约金
     */
    private String lateFeeRate;
    /**
     * 还款方式
     * 00-等额本金， 01-等额本息， 02- 先息后本，03-等本等息
     */
    @Builder.Default
    @NotBlank(message = "还款方式不能为空")
    private String repayMethod = "01";
    /**
     * 单笔最小
     */
    @NotBlank(message = "单笔最小不能为空")
    private String minLoanAmt;
    /**
     * 单笔最大
     */
    @NotBlank(message = "单笔最大不能为空")
    private String maxLoanAmt;
    /**
     * 步长
     */
    @Builder.Default
    @NotBlank(message = "步长不能为空")
    private String stepAmt = "500";
    /**
     * 提前还款
     * 是否支持提前还款
     * Y 支持 N 不支持
     */
    @Builder.Default
    @NotBlank(message = "提前还款不能为空")
    private String earlyRepay = "N";
    /**
     * 利率
     */
    private Float yearRate = 0F;
    /**
     * 利率类型
     * 0 单利 1 复利,默认 0
     */
    @Builder.Default
    private String rateType = "0";

}
