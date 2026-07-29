package cn.caijiajia.channelcore.difference.bairong.entity.webvo.card;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class BaiRongBindCardRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 1121212333131132L;

    @NotBlank(message = "平台授信流水号不能为空")
    private String applyId;

    @NotBlank(message = "银行卡号不能为空")
    private String bankCardNum;

    @NotBlank(message = "预留手机号不能为空")
    private String phone;

    @NotBlank(message = "身份证号不能为空")
    private String cid;

    @NotBlank(message = "姓名不能为空")
    private String name;

    /**
     * 绑卡环节
     * 1:借款;2:还款
     */
    private Integer stage;

}
