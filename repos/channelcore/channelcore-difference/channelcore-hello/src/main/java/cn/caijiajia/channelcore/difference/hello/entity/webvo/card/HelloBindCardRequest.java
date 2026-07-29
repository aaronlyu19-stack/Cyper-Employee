package cn.caijiajia.channelcore.difference.hello.entity.webvo.card;

import javax.validation.constraints.NotBlank;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.Data;

/**
 * @author xun.wang
 * @description BindCardRequest
 * @date 2020/7/17 11:26 上午
 */
@Data
public class HelloBindCardRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 1253948126009563625L;

    @NotBlank(message = "用户id不能为空")
    private String openId;//	合作方用户ID	String	Y
    @NotBlank(message = "绑卡申请编号不能为空")
    private String cardApplyId;
    @NotBlank(message = "客户姓名不能为空")
    private String custName;
    @NotBlank(message = "身份证号不能为空")
    private String idno;
    @NotBlank(message = "银行卡号不能为空")
    private String bankCardNo;
    @NotBlank(message = "银行卡预留手机号不能为空")
    private String mobileNo;


}
