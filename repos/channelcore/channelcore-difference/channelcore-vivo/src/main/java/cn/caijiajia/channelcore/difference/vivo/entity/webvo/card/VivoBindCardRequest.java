package cn.caijiajia.channelcore.difference.vivo.entity.webvo.card;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class VivoBindCardRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 1263646126009563623L;
    @JSONField(name="openId")
    @NotBlank(message = "vivo用户ID不能为空")
    private String openId;

    @JSONField(name="userName")
    @NotBlank(message = "账户名不能为空")
    private String userName;

    @JSONField(name="idNo")
    @NotBlank(message = "用户身份证号码不能为空")
    private String idNo;

    @JSONField(name="bankCardNo")
    @NotBlank(message = "账户号不能为空")
    private String bankCardNo;

    @JSONField(name="bankMobile")
    @NotBlank(message = "银行卡预留手机号不能为空")
    private String bankMobile;

    @JSONField(name="orgCode")
    @NotBlank(message = "对应业务字典-银行机构中的银行机构号不能为空")
    private String orgCode;

    @JSONField(name="orgName")
    @NotBlank(message = "对应业务字典-银行机构中的银行名称不能为空")
    private String orgName;

    //业务流水号（借款阶段不传，还款阶段传借据流水号）
    private String bizRefNo;

    //业务场景 借款：loan 借款二次绑卡：loanTwice 还款：repay
    private String scene;



}
