package cn.caijiajia.hbloandeal.bo.equity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 24权益hold单配置
 *
 * @author: 黄昊
 * @date: 2025/6/5 3:56 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EquityHoldConfBo {

    /**
     * 24权益+借款是否开启hold单
     */
    private Boolean isHold = true;

    /**
     * 24权益+借款提交开启hold单等待秒数
     */
    private Integer holdSecond = 10;
}
