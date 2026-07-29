package cn.caijiajia.channelcore.entity.webvo.defaults.userinfo;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.AccountStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class QueryUserInfoResponse extends DefaultResponseBody {
    private static final long serialVersionUID = 6902544815476889L;
    private String userId;
    private String channel;
    private AccountStatusEnum accountStatus;
    private QueryCreditResponse creditResponse;
}
