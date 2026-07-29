package cn.caijiajia.lendengine.common.resp;

import cn.caijiajia.lendengine.common.bo.block.BlockLend;
import cn.caijiajia.lendengine.common.bo.paging.PagingResult;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BlockLendOrderListResp extends LendengineBaseResp {
    private PagingResult<BlockLend> pagingResult;
}
