package cn.caijiajia.fundcore.bo.account;

import com.alibaba.fastjson.JSONObject;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PerAccountReq {
    private String uid;
    private JSONObject data;
}
