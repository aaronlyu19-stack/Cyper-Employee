package cn.caijiajia.channelcore.entity.webvo.defaults.account;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.Data;

/**
 * @author xun.wang
 * @description QueryCreditRequest
 * @date 2020/7/17 3:12 下午
 */
@Data
public class QueryLimitResponse extends DefaultResponseBody {
	private static final long serialVersionUID = 6902538571315476889L;
	private String userId;
    private Integer availableAmount;//可用额度


    private String accountStatus;//	账户状态-ACTIVE:有效 INACTIVE:无效  FROZEN:冻结
}
