package cn.caijiajia.paymentengine.common.response;

import cn.caijiajia.paymentengine.common.response.base.BaseResp;
import lombok.*;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/08/24 18:50
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditBindCardResp extends BaseResp {
    private String cardId;
}
