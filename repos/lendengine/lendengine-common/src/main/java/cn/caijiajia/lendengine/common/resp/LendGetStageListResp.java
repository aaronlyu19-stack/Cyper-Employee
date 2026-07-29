package cn.caijiajia.lendengine.common.resp;

import cn.caijiajia.lendengine.common.bo.StageBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendGetStageListResp extends LendengineBaseResp {
    /**
     * 分期列表
     */
    private List<StageBo> stageBos;

    /**
     * 分期列表
     */
    @Deprecated
    private List<Integer> stages;
}
