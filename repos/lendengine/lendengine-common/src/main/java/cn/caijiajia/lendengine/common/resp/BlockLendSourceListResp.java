package cn.caijiajia.lendengine.common.resp;

import cn.caijiajia.lendengine.common.bo.block.LendSource;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BlockLendSourceListResp extends LendengineBaseResp {
    /**
     * 可用的借款源列表
     */
    private List<LendSource> lendSourceList;
}
