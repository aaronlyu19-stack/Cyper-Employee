package cn.caijiajia.channelcore.difference.ppd.entity.webvo.card;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PPdSigningCardResponse extends RestFulResponseBody {

    private static final long serialVersionUID = 11111112222223331L;
    @JSONField(name = "need_verify_code")
    private Integer needVerifyCode;

}
