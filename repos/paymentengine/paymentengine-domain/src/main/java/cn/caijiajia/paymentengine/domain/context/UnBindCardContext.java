package cn.caijiajia.paymentengine.domain.context;

import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.request.UnBindCardReq;
import cn.caijiajia.paymentengine.domain.bo.card.UnBindCardBo;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * 解绑卡上下文
 *
 * @author: wuqingwu
 * @create: 2024/12/12 15:22
 */
@Getter
@Setter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class UnBindCardContext extends Context{

    /**
     * 请求对象
     */
    private UnBindCardReq unBindCardReq;


    /**
     * 解绑卡对象
     */
    private UnBindCardBo unBindCardBo;

    /**
     * 响应码
     */
    private HBCode hbCode;
    /**
     * 错误描述
     */
    private String desc;

}
