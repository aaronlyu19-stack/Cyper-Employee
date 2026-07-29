package cn.caijiajia.hbloandeal.lend.v3;


import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotBlank;


/**
 * SecurityPreLendReq - securityPreLendReq
 *
 * @author: gyk
 * @date: 2021/07/23
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SecurityPreLendReq {

    @NotBlank(message = "借款生命周期不能为空")
    @ApiModelProperty("借款生命周期")
    private String loanLifeToken;

    @ApiModelProperty("用户id（客户端不用传）")
    private String uid;

    @ApiModelProperty("借款金额")
    private Integer lendAmount;

    @ApiModelProperty("seqNo")
    private String seqNo;

    @ApiModelProperty("vcode码")
    private String vcode;

    @ApiModelProperty("交易密码流水")
    private String otpSerial;

    @ApiModelProperty("是否已经设置快捷交易:是、否")
    private String setUpQuickTrade;

    @ApiModelProperty("反欺诈交易安全唯一标志，基于借款提交生成")
    private String tradeSafeToken;

    @ApiModelProperty("借款卡ID")
    private String lendCardId;

    @ApiModelProperty("借款类型:预借款流程会传，正常借款不用传")
    private String lendType;

    @ApiModelProperty("资方:预借款流程会传，正常借款不用传")
    private String banks;

    @ApiModelProperty("放款产品:预借款流程会传，正常借款不用传")
    private String assetIds;

    @ApiModelProperty("业务类型:预借款流程会传，正常借款不用传")
    private String businessType;

    @ApiModelProperty("交易密码流程流水")
    private String passWordProcessToken;
}
