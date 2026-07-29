package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.holdfuseautomic.dto;

import cn.caijiajia.lendengine.lendcommonservice.bo.StrategyBankInfoBo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author handian
 * @Date 2022/8/19 13:41
 * @Description:
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BizDecisionHoldFuseAutomaticParamResp {

    /**
     * 是否执行
     */
    private Boolean isHanding;

    /**
     * 资方信息
     */
    private List<StrategyBankInfoBo> bankInfoBos;

}
