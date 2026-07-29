package cn.caijiajia.channelcore.difference.vivo.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * vivo 借款准入请求体
 */
@Data
public class VivoRepayAccessRequest extends RestFulRequestBody {
    @JSONField(name="openId")
    @NotBlank(message = "vivo用户ID不能为空")
    private String openId;

    @JSONField(name="creditRefNo")
    @NotBlank(message = "用户授信申请案件编号")
    private String creditRefNo;

    @JSONField(name="transRefNoList")
    @NotNull(message = "借据号不能为空")
    private List<String> transRefNoList;

    @JSONField(name="bankCardNo")
    @NotBlank(message = "借款银行卡号")
    private String bankCardNo;

}
