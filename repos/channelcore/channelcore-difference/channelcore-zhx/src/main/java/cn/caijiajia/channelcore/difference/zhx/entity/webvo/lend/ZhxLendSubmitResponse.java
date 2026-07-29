package cn.caijiajia.channelcore.difference.zhx.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class ZhxLendSubmitResponse extends DefaultResponseBody {
    private static final long serialVersionUID = 111267380123549081L;
    private String userId;
    private String thirdOrderNo;
    /**资方用户id */
    private String uid;
    /**资方订单号 */
    private String fundsOrderNo;
    private Long resultTime;
    private Long applyTime;
    private LendOrderStatusEnum loanStatus;
    private String auditStatus;
    private String message;
    private Integer amount;

}
