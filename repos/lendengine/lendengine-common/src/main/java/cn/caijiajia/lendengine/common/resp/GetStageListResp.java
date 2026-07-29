package cn.caijiajia.lendengine.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GetStageListResp extends LendengineBaseResp{
    private List<Integer> stages;

  //  private List<Stage>
}
