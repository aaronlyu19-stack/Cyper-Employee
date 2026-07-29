package cn.caijiajia.channelcore.difference.tcfq.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.*;

import java.util.List;

/**
 * <pre>
 * 用户额度查询响应
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/24
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class TcfqQueryLimitResponse extends DefaultResponseBody {

    private static final long serialVersionUID = -2662878856870054393L;
    /**
     * 借款可选期限
     */
    private String userId;
    /**
     * 可用额度
     */
    private Integer availableAmount;
    /**
     * 账户状态
     * -ACTIVE:有效 INACTIVE:无效  FROZEN:冻结
     */
    private String accountStatus;
    /**
     * 借款可选期限
     */
    private List<Integer> loanTerm;

    @Builder(builderMethodName = "tcfqQueryLimitResponseBuilder")
    public TcfqQueryLimitResponse(String result, String reasonCode, String reasonMsg, String userId, Integer availableAmount, String accountStatus, List<Integer> loanTerm) {
        super(result, reasonCode, reasonMsg);
        this.userId = userId;
        this.availableAmount = availableAmount;
        this.accountStatus = accountStatus;
        this.loanTerm = loanTerm;
    }
}
