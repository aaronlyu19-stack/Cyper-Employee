package cn.caijiajia.channelcore.difference.tcfq.entity.webvo.user;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.*;


/**
 * <pre>
 * 用户信息查询请求
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/24
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class TcfqQueryUserInfoResponse extends DefaultResponseBody {

    private static final long serialVersionUID = 8895111579939405031L;
    /**
     * 合作方用户ID
     */
    private String userId;
    /**
     * 授信额度
     * 接口成功有值
     */
    private Integer amount;
    /**
     * 可用额度
     * 接口成功有值
     */
    private Integer availableAmount;
    /**
     * 账户状态
     * ACTIVE:有效
     * INACTIVE:无效
     * FROZEN:冻结
     */
    private String accountStatus;

    @Builder(builderMethodName = "tcfqQueryUserInfoResponseBuilder")
    public TcfqQueryUserInfoResponse(String result, String reasonCode, String reasonMsg, String userId, Integer amount, Integer availableAmount, String accountStatus) {
        super(result, reasonCode, reasonMsg);
        this.userId = userId;
        this.amount = amount;
        this.availableAmount = availableAmount;
        this.accountStatus = accountStatus;
    }
}
