package cn.caijiajia.paymentengine.domain.context;

import cn.caijiajia.paymentengine.common.request.BindDefaultCardReq;
import cn.caijiajia.paymentengine.domain.bo.card.BindDefaultCardBo;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * @description: 设置默认卡上下文
 * @author: wuqingwu
 * @create: 2022/04/06 13:40
 */
@Getter
@Setter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class BindDefaultCardContext extends Context{

    private BindDefaultCardReq bindDefaultCardReq;

    private BindDefaultCardBo bindDefaultCardBo;
    private Integer hbCode;
    private String message;
    /**
     * bizflow控制流流水号，存在feature表的扩展域
     */
    private String bizControlSerial;
}
