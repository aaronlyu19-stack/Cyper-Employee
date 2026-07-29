package cn.caijiajia.channelcore.entity.webvo.defaults;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepaySubmitRequest extends RestFulRequestBody {
	private static final long serialVersionUID = 7524560783141686356L;

	@NotBlank
    private String userId;

    @NotBlank
    private String thirdOrderNo;

    @NotBlank
    private String repaymentId;

    @NotBlank
    private String periodNos;

    private String cardNo;

    private String bankCode;

    private String bankName;

    private String extInfo;

    //还款来源(默认主动还款)
    private RepayWay repayFrom=RepayWay.MANUAL_REPAY;

    //代扣授权码
    private String authCode;

    private String verifyCode;

    private String mobile;

    private String userName;

    private String certificateNo;

    /**
     * 授信流水号
     */
    private String applyNo;

    /**
     * DXM渠道传入的还款金额
     */
    private Long realRepaymentAmount;


    private List<Integer> stages;

}
