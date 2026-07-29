package cn.caijiajia.channelcore.difference.jingdong.entity.webvo.card;

import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongBankCardInfo;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongRequestBody;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class JingdongChangeCardRequest extends JingdongRequestBody {
    private static final long serialVersionUID = 1121212333321000L;

    @NotBlank(message = "变更单号不能为空")
    private String changeNo;

    private String userId;

    @NotBlank(message = "申请单号不能为空")
    private String applyNo;

    @NotBlank(message = "提现单号不能为空")
    private String paymentNo;

    @NotBlank(message = "变更时间不能为空")
    private String changeTime;

    @NotNull(message = "银行卡信息不能为空")
    private JingdongBankCardInfo bankCardInfo;

}
