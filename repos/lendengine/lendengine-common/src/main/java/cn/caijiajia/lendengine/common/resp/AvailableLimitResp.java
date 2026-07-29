package cn.caijiajia.lendengine.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AvailableLimitResp extends LendengineBaseResp {

    private Integer availableLimit;
    private Integer assetAvailableLimit;
}
