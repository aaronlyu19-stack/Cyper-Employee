package cn.caijiajia.payment.domain.bo.common.card;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.SignCardTypeEnum;
import cn.caijiajia.payment.common.constant.TransType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * 同步绑卡结果job的请求参数
 * @date 2021/11/12
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SyncBindCardResultParam {

    @NotNull(message = "transType 交易类型不能为空")
    private TransType transType;

    /**
     * 支付渠道
     */
    @NotNull(message = "payChannel 不能为空")
    private PayChannelEnum payChannel;

    /**
     * 绑卡类型
     */
    @NotNull(message = "bindType 不能为空")
    private SignCardTypeEnum bindType;

    /**
     * 每次同步数量
     */
    private int limit = 2000;

    private int delayMinutes = 24 * 60;

}
