package cn.caijiajia.fundcore.bo.fundgw;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CreditLimitAdjustQueryReq {

    @JSONField(name = "applyNo")
    private String applyNo;

    @JSONField(name = "creditApplyNo")
    private String creditApplyNo;

    @JSONField(name = "channel")
    private String channel;

    @JSONField(name = "merchantNo")
    private String merchantNo;

    @JSONField(name = "userId")
    private String userId;

    @JSONField(name = "dataJson")
    private JSONObject dataJson;

    @JSONField(name = "creditNo")
    private String creditNo;

    @JSONField(name = "token")
    private String token;
}
