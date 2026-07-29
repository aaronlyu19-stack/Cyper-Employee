package cn.caijiajia.paymentengine.domain.context;

import cn.caijiajia.paymentengine.common.request.OneClickBindCardApplyReq;
import cn.caijiajia.paymentengine.common.response.OneClickBindCardApplyResp;
import cn.caijiajia.paymentengine.domain.bo.card.OneClickBindCardApplyBo;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * @description: 一键绑卡上下文
 * @author: wuqingwu
 * @create: 2021/11/01 15:39
 */
@Getter
@Setter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class OneClickBindCardContext extends Context{

    /**
     * 一键绑卡请求对象
     */
    private OneClickBindCardApplyReq oneClickBindCardApplyReq;

    /**
     * 一键绑卡处理对象
     */
    private OneClickBindCardApplyBo oneClickBindCardApplyBo;

    /**
     * 一键绑卡响应对象
     */
    private OneClickBindCardApplyResp oneClickBindCardApplyResp;


    private Integer hbCode;

}
