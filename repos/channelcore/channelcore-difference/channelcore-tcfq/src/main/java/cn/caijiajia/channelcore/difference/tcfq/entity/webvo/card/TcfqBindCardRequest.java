package cn.caijiajia.channelcore.difference.tcfq.entity.webvo.card;

import cn.caijiajia.channelcore.difference.tcfq.constants.card.BindCardBizType;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * <pre>
 * 甜橙分期绑卡列表请求
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TcfqBindCardRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 3230318064118093169L;
    /**
     * 用户ID
     */
    @NotBlank(message = "用户ID不能为空")
    private String userId;
    /**
     * 绑卡流水号
     */
    @NotBlank(message = "绑卡流水号不能为空")
    private String bindNo;
    /**
     * 绑卡卡号
     */
    @NotBlank(message = "绑卡卡号不能为空")
    private String cardNo;
    /**
     * 姓名
     */
    @NotBlank(message = "用户姓名不能为空")
    private String userName;
    /**
     * 身份证号
     */
    @NotBlank(message = "身份证号不能为空")
    private String idNo;
    /**
     * 银行预留手机号
     */
    @NotBlank(message = "银行预留手机号不能为空")
    private String mobile;
    /**
     * 绑卡开户行
     */
    private String bankNo;
    /**
     * 绑卡的卡类型
     */
    private String cardType;
    /**
     * 业务类型
     *
     * @see BindCardBizType
     */
    @NotBlank(message = "业务类型不能为空")
    private String sceneType;
    /**
     * 外部订单号
     */
    @Deprecated
    private String thirdOrderNo;
    /**
     * 还款流水号
     */
    @Deprecated
    private String repaySerial;
    /**
     * 最近一条试算成功流水号
     * sceneType=LEND时为借款试算流水号
     * sceneType=REPAY时为还款试算流水号
     */
    private String lastTrialSerial;


}
