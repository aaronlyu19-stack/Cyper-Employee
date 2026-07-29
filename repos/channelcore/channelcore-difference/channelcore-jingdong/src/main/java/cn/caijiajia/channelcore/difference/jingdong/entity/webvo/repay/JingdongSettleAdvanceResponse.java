package cn.caijiajia.channelcore.difference.jingdong.entity.webvo.repay;

import cn.caijiajia.channelcore.difference.jingdong.entity.JingdongBizInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 代客结清响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JingdongSettleAdvanceResponse extends JingdongBizInfo {
    private static final long serialVersionUID = -8411055875495147925L;
    /**
     * 生成结果
     * 1：成功
     * 2：拒绝
     */
    private String result;
    /**
     * 拒绝原因
     * result 为 2 时不可为空
     */
    private String reason;
}
