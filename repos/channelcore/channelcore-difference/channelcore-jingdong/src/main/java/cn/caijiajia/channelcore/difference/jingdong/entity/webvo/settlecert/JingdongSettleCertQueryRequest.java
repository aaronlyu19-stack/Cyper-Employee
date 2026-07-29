package cn.caijiajia.channelcore.difference.jingdong.entity.webvo.settlecert;

import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongRequestBody;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 结清证明申请结果查询请求参数
 *
 * @author liuchenglong
 * @date 2025-09-03 10:06
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class JingdongSettleCertQueryRequest extends JingdongRequestBody {
    private static final long serialVersionUID = -6155230143304973484L;


    /**
     * 用户 ID
     */
    private String userId;

    /**
     * 提现单号
     **/
    private String cashId;

    /**
     * 申请单号
     */
    private String applyNo;

}
