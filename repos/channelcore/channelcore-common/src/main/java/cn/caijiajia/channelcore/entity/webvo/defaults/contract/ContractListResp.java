package cn.caijiajia.channelcore.entity.webvo.defaults.contract;

import cn.caijiajia.channelcore.facade.Response;
import lombok.Data;


/**
 * Created by xun.wang on 2021/4/12.
 */
@Data
//@NoArgsConstructor
public class ContractListResp  implements Response {

    /**
     * 用户ID
     */
    private String userId;

}
