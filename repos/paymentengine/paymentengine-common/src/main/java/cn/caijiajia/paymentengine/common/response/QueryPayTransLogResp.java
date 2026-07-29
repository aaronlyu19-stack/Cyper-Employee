package cn.caijiajia.paymentengine.common.response;

import cn.caijiajia.paymentengine.common.response.base.BasePagingResp;
import cn.caijiajia.paymentengine.common.vo.PayTransLogVo;
import lombok.*;

import java.util.List;

/**
 * 支付交易记录响应对象
 * @author: wuqingwu
 * @create: 2024/06/14 16:59
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueryPayTransLogResp extends BasePagingResp {

    private List<PayTransLogVo> payTransLogVoList;
}
