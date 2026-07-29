package cn.caijiajia.payment.domain.bo.common.context;

import cn.caijiajia.payment.common.constant.UserPayPassThroughKeys;
import cn.caijiajia.payment.domain.bo.common.BankCardInfoBo;
import cn.caijiajia.payment.domain.bo.common.PayRouterResultBo;
import cn.caijiajia.payment.domain.bo.common.TransInfoBo;
import cn.caijiajia.payment.domain.bo.common.UserInfoBo;
import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotNull;

/**
 * @description：代扣业务流上下文
 * @date 2021-08-31
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserPayContext {

    /**
     * 交易信息
     */
    @NotNull
    private TransInfoBo transInfo;

    /**
     * 用户信息
     */
    @NotNull
    private UserInfoBo userInfo;

    /**
     * 银行卡信息
     */
    @NotNull(message = "bankCardInfo 银行卡信息不能为空")
    private BankCardInfoBo bankCardInfo;

    /**
     * 请求参数
     * todo：此字段不合理，但是废弃前需要统计各个支付渠道过滤规则都使用了哪些字段
     */
    @Deprecated
    private UserPayForm userPayForm;

    /**
     * 支付路由路由结果
     */
    private PayRouterResultBo payRouterResultFullParam;

    /**
     * 请求参数透传到 支付渠道 key 集合{@link UserPayPassThroughKeys}
     */
    private JSONObject passThroughJson;

}
