package cn.caijiajia.paymentengine.domain.context;

import cn.caijiajia.paymentengine.common.request.TryBindCardReq;
import cn.caijiajia.paymentengine.common.response.TryBindCardResp;
import cn.caijiajia.paymentengine.domain.bo.card.BindCardApplyBo;
import lombok.*;
import lombok.experimental.SuperBuilder;

/**
 * @description: 绑卡上下文
 * @author: wuqingwu
 * @create: 2021/11/24 11:31
 */
@Getter
@Setter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class BindCardApplyContext extends Context{

    private TryBindCardReq tryBindCardReq;

    private BindCardApplyBo bindCardApplyBo;

    private TryBindCardResp tryBindCardResp;

    private Integer hbCode;

    /**
     * bizflow控制流流水号，存在cardTrans表的扩展域
     */
    private String bizControlSerial;
}
