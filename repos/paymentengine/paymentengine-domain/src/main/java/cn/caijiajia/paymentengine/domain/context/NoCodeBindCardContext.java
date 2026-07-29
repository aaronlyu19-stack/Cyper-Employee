package cn.caijiajia.paymentengine.domain.context;

import cn.caijiajia.paymentengine.common.request.NoCodeBindCardReq;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * 静默绑卡
 * @description: 静默绑卡
 * @author: wuqingwu
 * @create: 2024/08/11 17:15
 */
@Getter
@Setter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class NoCodeBindCardContext extends Context{

    /**
     * 请求对象
     */
    private NoCodeBindCardReq noCodeBindCardReq;

    /**
     * 错误码
     */
    private Integer hbCode;
    /**
     * 卡ID
     */
    private String cardId;
}
