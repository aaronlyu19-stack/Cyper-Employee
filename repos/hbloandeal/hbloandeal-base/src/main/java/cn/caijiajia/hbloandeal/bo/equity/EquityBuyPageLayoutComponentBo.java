package cn.caijiajia.hbloandeal.bo.equity;

import cn.caijiajia.hbloandeal.lend.resp.EquityBuyPageResp;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 权益购买页组件配置bo
 *
 * @author: 黄昊
 * @date: 2025/7/14 10:08 AM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EquityBuyPageLayoutComponentBo {

    /**
     * 权益购买页组件
     */
    private List<EquityBuyPageResp.LayoutComponent> equityBuyLayoutComponent;

    /**
     * 权益开通页组件
     */
    private List<EquityBuyPageResp.LayoutComponent> equityOpenLayoutComponent;

}
