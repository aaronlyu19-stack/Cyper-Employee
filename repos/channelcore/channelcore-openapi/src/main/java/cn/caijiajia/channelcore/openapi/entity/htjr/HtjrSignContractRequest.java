package cn.caijiajia.channelcore.openapi.entity.htjr;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import com.alibaba.fastjson.JSONObject;
import lombok.*;

/**
 * 签章协议查询请求
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HtjrSignContractRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 4567722596479167579L;

    /**
     * 用户ID
     */
    private String userId;

    /**
     * 合同Id
     */
    private String contractId;

    /**
     * 扩展字段
     */
    private JSONObject extendInfo;


}
