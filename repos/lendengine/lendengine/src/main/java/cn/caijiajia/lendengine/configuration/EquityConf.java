package cn.caijiajia.lendengine.configuration;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 24权益配置
 *
 * @author 黄昊
 * @date 2025/6/5 3:56 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EquityConf {

    /**
     * 是否开启
     */
    private Boolean isOpen = false;

    /**
     * 权益利率
     */
    private String equityRate;

    /**
     * 借款是否开启hold单
     */
    private Boolean isHold = false;

    /**
     * 借款提交开启hold单等待秒数
     */
    private Integer holdSecond = 10;

    /**
     * 借款放款等待延迟间隔秒数
     */
    private Integer lendDelaySecond = 10;

    /**
     * 权益订单创建重试次数
     */
    private int createRetryCount = 5;

}
