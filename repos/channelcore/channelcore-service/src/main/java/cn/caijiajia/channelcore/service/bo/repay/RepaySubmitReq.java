package cn.caijiajia.channelcore.service.bo.repay;

import cn.caijiajia.channelcore.enums.RepayModeEnum;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepaySubmitReq {
    @NotBlank(message = "渠道不可为空")
    private String channel;

    @NotEmpty(message = "试算列表不能为空")
    private List<Integer> stages;

    @NotBlank(message = "订单号不能为空")
    private String thirdOrderNo;

    @NotNull(message = "还款模式不能为空")
    private RepayModeEnum repayMode;

    /**
     * 每次请求不可重复 , uuid
     */
    @NotBlank(message = "还款id")
    private String repaymentId;

    //翼支付开始需要的支付授权码
    private String authCode;

    private RepayWay repayFrom;

    @NotBlank(message = "还款卡不能为空")
    private String cardNo;


    private String innerSerial;

    private String orderNo;

    private String stagePlanNo;

    private Integer stageNo;

}
