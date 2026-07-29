package cn.caijiajia.fundcore.bo.common;

import com.alibaba.fastjson.JSONObject;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditCommonReq {
    String bank;
    String assetId;
    String actionType;
    String uid;
    String applyNo;
    Integer adjustCreditLimit;
    Integer maxCreditlimit;
    JSONObject dataJson;
    String cutLineMode;

    String shareGroup;

    /**
     *  提额返回的信息
     */
    CreditCommonResult creditCommonResult;
}
