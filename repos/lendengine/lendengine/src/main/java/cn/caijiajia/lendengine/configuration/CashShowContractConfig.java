package cn.caijiajia.lendengine.configuration;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by wangyang on 2018/5/21.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CashShowContractConfig {

    private boolean needSelectContract;

    private boolean needShowBank;

}
