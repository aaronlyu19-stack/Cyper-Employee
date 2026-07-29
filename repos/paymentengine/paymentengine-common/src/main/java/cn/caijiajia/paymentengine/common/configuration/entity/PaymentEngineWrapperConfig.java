package cn.caijiajia.paymentengine.common.configuration.entity;

import cn.caijiajia.paymentengine.common.enums.TransResultStatus;
import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

/**
 * @description payment engine wrapper module相关配置
 * @autor GengZhuozhuo
 * @date 2021-10-22
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PaymentEngineWrapperConfig {

    /**
     * 外部服务交易状态映射为 payment engine 内部交易状态， key：外部服务交易状态，value：TransResultStatus
     */
    private Map<String, TransResultStatus> transResultStatusMap = Maps.newHashMap();

    /**
     * @param tradeResult
     * @return
     */
    public TransResultStatus transResultString2Enum(String tradeResult) {
        TransResultStatus transResultStatus = transResultStatusMap.get(tradeResult);
        return transResultStatus;
    }
}
