package cn.caijiajia.fundcore.bo.fundgw;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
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
public class CreditLimitAdjustReq {

    @JSONField(name = "applyNo")
    private String applyNo;

    @JSONField(name = "creditApplyNo")
    private String creditApplyNo;

    @JSONField(name = "creditInfo")
    private CreditInfo creditInfo;

    @JSONField(name = "userInfo")
    private UserApplyInfoResp userInfo;

    @JSONField(name = "adjustCreditLimit")
    private Integer adjustCreditLimit;

    @JSONField(name = "channel")
    private String channel;

    @JSONField(name = "merchantNo")
    private String merchantNo;

    @JSONField(name = "dataJson")
    private JSONObject dataJson;

    @JSONField(name = "lendForm")
    private LendForm lendForm;

    @JSONField(name = "cutLineMode")
    private String cutLineMode;

    @JSONField(name = "token")
    private String token;
}
