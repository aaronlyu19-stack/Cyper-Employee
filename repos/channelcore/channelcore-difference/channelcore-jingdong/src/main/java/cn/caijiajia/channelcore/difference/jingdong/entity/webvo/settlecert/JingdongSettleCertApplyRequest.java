package cn.caijiajia.channelcore.difference.jingdong.entity.webvo.settlecert;

import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongRequestBody;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;

/**
 * 结清证明申请请求参数
 *
 * @author liuchenglong
 * @date 2025-09-03 10:06
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class JingdongSettleCertApplyRequest extends JingdongRequestBody {
    private static final long serialVersionUID = -6155230143304973484L;

    /**
     * 用户 ID
     */
    private String userId;

    /**
     * 提现单号
     **/
    @NotBlank(message = "‘提现单号’必填")
    private String cashId;

    /**
     * 申请单号
     */
    @NotBlank(message = "申请单号不能为空")
    private String applyNo;

    /**
     * 申请日期
     */
    @NotBlank(message = "申请日期不能为空")
    private String applyDate;

}
