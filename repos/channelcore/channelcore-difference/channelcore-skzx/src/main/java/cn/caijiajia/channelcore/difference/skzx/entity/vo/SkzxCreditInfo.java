package cn.caijiajia.channelcore.difference.skzx.entity.vo;

import lombok.*;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * <pre>
 * 360数科智信授信授信信息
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
public class SkzxCreditInfo implements Serializable {

    private static final long serialVersionUID = 6574485676655551029L;
    /**
     * 授信时间
     * yyyyMMddHHmmss
     */
    @NotBlank(message = "授信时间不能为空")
    private String creditTime;
    /**
     * 授信额度
     */
    @NotBlank(message = "授信额度不能为空")
    private String creditAmt;
    /**
     * 已用额度
     */
    @NotBlank(message = "已用额度不能为空")
    private String usedAmt;
    /**
     * 授信类型
     * T :一次性额度； C 循环额度
     */
    @Builder.Default
    @NotBlank(message = "授信类型不能为空")
    private String creditType = "C";
    /**
     * 授信状态
     * NR-正常， TF-临时冻结
     */
    @Builder.Default
    @NotBlank(message = "授信状态不能为空")
    private String status = "NR";
    /**
     * 额度生效日期 (含)
     * yyyyMMdd
     */
    @NotBlank(message = "额度生效日期不能为空")
    private String beginDate;
    /**
     * 额度失效日期 (含)
     * yyyyMMdd
     */
    @NotBlank(message = "额度失效日期不能为空")
    private String endDate;

}
