package cn.caijiajia.channelcore.entity.webvo.defaults;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.enums.ApiBusinessTypeEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendTrialRequest extends RestFulRequestBody {
	private static final long serialVersionUID = 224109240112638760L;

    /**
     * 合作方用户ID
     */
	@NotBlank
    private String userId;

    /**
     * 请求流水号
     */
    @NotBlank
    private String requestNo;

    /**
     * 产品ID
     */
    private String productId;

    /**
     * 用户选择的金额/分
     */
    @NotNull
    @Min(value = 500 , message = "借款金额必须大于 500元")
    private Integer amount;

    /**
     * 用户选择的期限
     */
    @NotNull
    private Integer stage;

    /**
     * 期限单位
     */
    private Integer termUnit;

    private String extInfo;
    
    private String businessType;
    /**
     * 优惠券ID
     */
    private String couponId;

    private List<Integer> stages;

    /**
     * 授信流水号
     */
    private String applyNo;

    private String loanLifeToken;

    /**
     * 是否无uid试算场景
     */
    private Indicator lendTrialWithoutUid;

    /**
     * 年化利率
     */
    private BigDecimal annualFeeRate;

    /**
     * 业务类型
     */
    private ApiBusinessTypeEnum apiBusinessTypeEnum;

    /**
     * 外部渠道是否支持权益借款
     */
    private Indicator channelSupportEquityLend = Indicator.N;
}
