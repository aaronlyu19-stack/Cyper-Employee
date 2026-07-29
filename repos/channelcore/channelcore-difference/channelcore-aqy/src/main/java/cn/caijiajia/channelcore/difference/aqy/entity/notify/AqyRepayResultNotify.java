package cn.caijiajia.channelcore.difference.aqy.entity.notify;

import cn.caijiajia.channelcore.difference.aqy.entity.webvo.repay.RepayInfo;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

/**
 * <pre>
 * 还款结果回调
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/24
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AqyRepayResultNotify extends RestFulRequestBody {

    private static final long serialVersionUID = -7105514415376061795L;

    /**
     * 合作方用户ID
     */
    private String userId;
    /**
     * 还款流水号
     */
    private String repaySerial;
    /**
     * 接收结果
     */
    private String result;
    /**
     * 结果说明
     */
    private String reasonMsg;
    /**
     * 还款类型
     */
    private Integer repayType;
    /**
     * 还款来源
     */
    private String repayFrom;
    /**
     * 还款完成时间
     */
    private Long repayTime;

    private RepayInfo repayInfo;

    private String  thirdOrderNo;

}
