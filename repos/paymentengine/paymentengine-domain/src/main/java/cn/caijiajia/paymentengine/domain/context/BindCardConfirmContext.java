package cn.caijiajia.paymentengine.domain.context;

import cn.caijiajia.paymentengine.common.request.ConfirmBindCardReq;
import cn.caijiajia.paymentengine.common.response.ConfirmBindCardResp;
import cn.caijiajia.paymentengine.domain.bo.card.BindCardConfirmBo;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * @description: 确认绑卡上下文
 * @author: wuqingwu
 * @create: 2021/12/06 10:50
 */
@Getter
@Setter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class BindCardConfirmContext extends Context{

    private ConfirmBindCardReq confirmBindCardReq;

    private BindCardConfirmBo bindCardConfirmBo;

    private ConfirmBindCardResp confirmBindCardResp;

    private Integer hbCode;
    /**
     * bizflow控制流流水号，存在verifyInfo表的扩展域
     */
    private String bizControlSerial;
}
