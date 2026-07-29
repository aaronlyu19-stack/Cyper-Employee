package cn.caijiajia.channelcore.difference.zhx.entity.webvo.repay;

import java.util.List;

import javax.validation.constraints.NotBlank;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ZhxRepaySubmitRequest extends RestFulRequestBody {
	private static final long serialVersionUID = 1L;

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
    @Builder.Default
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


    private List<Integer> stages;
}
