package cn.caijiajia.channelcore.difference.jingdong.entity.webvo.access;

import cn.caijiajia.channelcore.difference.jingdong.entity.JingdongBizInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class JingdongAccessResponse extends JingdongBizInfo {
    private static final long serialVersionUID = 612121233313221100L;

    /**用户 ID*/
    private String userId;
    /**查询状态
     * 正常:1 黑户:2 其他:3
     * */
    private String status;

}
