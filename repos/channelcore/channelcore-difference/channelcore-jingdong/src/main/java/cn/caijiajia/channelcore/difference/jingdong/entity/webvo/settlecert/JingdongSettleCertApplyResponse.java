package cn.caijiajia.channelcore.difference.jingdong.entity.webvo.settlecert;

import cn.caijiajia.channelcore.difference.jingdong.entity.JingdongBizInfo;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 结清证明申请响应参数
 *
 * @author liuchenglong
 * @date 2025-09-03 10:27
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class JingdongSettleCertApplyResponse extends JingdongBizInfo {

    private static final long serialVersionUID = 6307853091557127909L;

    public static final String APPLY_SUCCESS = "1";
    public static final String APPLY_FAIL = "2";

    /**
     * 生成结果
     * 1：成功
     * 2：拒绝（不再重试）
     */
    private String result;

    /**
     * 拒绝原因
     * result 为 2 时不可为空
     */
    private String reason;
}
