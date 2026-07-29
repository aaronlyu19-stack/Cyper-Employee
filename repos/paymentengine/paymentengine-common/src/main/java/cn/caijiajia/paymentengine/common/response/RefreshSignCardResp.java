package cn.caijiajia.paymentengine.common.response;

import cn.caijiajia.paymentengine.common.response.base.BaseResp;
import cn.caijiajia.paymentengine.common.vo.SignCardVo;
import lombok.*;

import java.util.List;

/**
 * 更新协议签约响应
 *
 * @author: wuqingwu
 * @create: 2025/04/10 17:58
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefreshSignCardResp extends BaseResp {

    private List<SignCardVo> signCardVoList;
}
