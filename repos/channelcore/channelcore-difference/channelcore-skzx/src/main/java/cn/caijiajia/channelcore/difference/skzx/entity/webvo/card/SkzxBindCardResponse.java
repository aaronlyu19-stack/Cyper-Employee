package cn.caijiajia.channelcore.difference.skzx.entity.webvo.card;

import cn.caijiajia.channelcore.difference.skzx.constants.CommonResult;
import cn.caijiajia.channelcore.difference.skzx.constants.card.BindCardReasonCode;
import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;



/**
 * <pre>
 * 360数科智信绑卡响应
 *
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SkzxBindCardResponse extends RestFulResponseBody {

    private static final long serialVersionUID = -6439613582996599109L;
    /**
     * 用户ID
     */
    private String userId;
    /**
     * 绑卡申请单号
     */
    private String certificationApplyNo;
    /**
     * 结果
     * @see CommonResult
     */
    private String result;
    /**
     * 原因码
     * 失败必填
     * 若返回已鉴权，则会认为银行 卡已经可用，后续不会校验验 证码，且用户可以在前端选择 此卡发起借款/还款
     * @see BindCardReasonCode
     */
    private String reasonCode;
    /**
     * 原因描述
     */
    private String reasonMsg;
    /**
     * 短信流水号
     * 成功有值
     */
    private String cdKey;

}
