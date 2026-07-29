package cn.caijiajia.channelcore.difference.hello.entity.webvo.account;

import cn.caijiajia.channelcore.difference.hello.entity.webvo.HelloResponseBody;
import lombok.Data;

/**
 * @author xun.wang
 * @description QueryCreditRequest
 * @date 2020/7/17 3:12 下午
 */
@Data
public class QueryLimitResponse extends HelloResponseBody {
    private static final long serialVersionUID = 1253948126009563626L;

    private String userId;
    private Integer availableAmount;//可用额度


    private String accountStatus;//	账户状态-ACTIVE:有效 INACTIVE:无效  FROZEN:冻结
}
