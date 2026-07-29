package cn.caijiajia.channelcore.difference.vivo.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * vivo 借款准入请求体
 */
@Data
public class VivoLendAccessRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 6234497841913357965L;
    @JSONField(name="openId")
    @NotBlank(message = "vivo用户ID不能为空")
    private String openId;

    @JSONField(name="creditRefNo")
    @NotBlank(message = "用户授信申请案件编号")
    private String creditRefNo;

    @JSONField(name="bankCardNo")
    @NotBlank(message = "借款银行卡号")
    private String bankCardNo;

}
