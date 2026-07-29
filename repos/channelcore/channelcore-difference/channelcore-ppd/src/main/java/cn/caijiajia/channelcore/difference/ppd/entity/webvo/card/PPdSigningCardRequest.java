package cn.caijiajia.channelcore.difference.ppd.entity.webvo.card;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class PPdSigningCardRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 11111112222223313L;
    @JSONField(name="order_no")
    @NotBlank(message = "订单编号不能为空")
    private String orderNo;

    @JSONField(name="bank_card")
    @NotBlank(message = "绑卡卡号不能为空")
    private String bankCard;

    @JSONField(name="open_bank")
    @NotBlank(message = "开户行不能为空")
    private String openBank;

    @JSONField(name="user_name")
    @NotBlank(message = "用户姓名不能为空")
    private String userName;

    @JSONField(name="id_number")
    @NotBlank(message = "用户身份证号不能为空")
    private String idNumber;

    @JSONField(name="user_mobile")
    @NotBlank(message = "银行卡预留手机号不能为空")
    private String userMobile;

    @JSONField(name="bankCardType")
    private Integer bankCardType;

    @JSONField(name="verify_code")
    @NotBlank(message = "验证码不能为空")
    private String verifyCode;


}
