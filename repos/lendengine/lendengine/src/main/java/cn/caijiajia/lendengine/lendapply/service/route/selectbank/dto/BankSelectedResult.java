package cn.caijiajia.lendengine.lendapply.service.route.selectbank.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author limingliang
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BankSelectedResult {

    private String bank;

    private String assetId;


    /**
     * 资方放款模式(断直连tag)
     */
    private String fundLendMode;

    /**
     * 是否可以使用权益
     */
    private Boolean canUseEquity;
}
