package cn.caijiajia.channelcore.difference.vivo.entity.webvo.card;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class VivoSigningCardResponse extends RestFulRequestBody {
    private static final long serialVersionUID = 1263646126009563623L;
    @JSONField(name="bankCardId")
    @NotBlank(message = "用户在合作方绑定的银行卡的id不能为空")
    private String bankCardId;

}
