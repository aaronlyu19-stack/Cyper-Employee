package cn.caijiajia.channelcore.difference.jingdong.entity.webvo.credit;

import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongRequestBody;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class JingdongQueryCreditRequest extends JingdongRequestBody {
	private static final long serialVersionUID = -656936097872645414L;
    @NotBlank(message = "申请单号不能为空")
    private String applyNo;

    @NotBlank(message = "用户 ID不能为空")
    private String userId;

    @NotBlank(message = "身份证号不能为空")
    private String certNo;

    @NotBlank(message = "联系电话不能为空")
    private String userTel;

    /**申请时间 */
    private String applyTime;

    /**产品 ID */
    private String productId;

    /**申请金额 */
    private String applyAmount;

    /**申请期数 */
    private String applyPeriod;
}
