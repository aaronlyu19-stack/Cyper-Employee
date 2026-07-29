package cn.caijiajia.channelcore.difference.aqy.entity.webvo.user;

import cn.caijiajia.channelcore.difference.aqy.entity.webvo.AqyFeeRateInfo;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.*;

import java.util.List;


/**
 * <pre>
 * 用户信息查询请求
 * </pre>
 *
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class AqyQueryUserInfoResponse extends DefaultResponseBody {

    private static final long serialVersionUID = 6134383316762148956L;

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

    /**
     * 借款期限单位 1：日、2：月
     */
    private List<Integer> loanTerm;

    /**
     *  费率信息列表
     */
    private List<AqyFeeRateInfo> feeRateInfoList;

}
