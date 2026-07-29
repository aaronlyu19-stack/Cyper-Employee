package cn.caijiajia.lendengine.common.resp;

import cn.caijiajia.lendengine.common.bo.StrategyItemBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 策略返回响应对象
 *
 * @author zengxiaojie
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendStrategyResp extends LendengineBaseResp {

    private List<StrategyItemBo> executeItems;

}
