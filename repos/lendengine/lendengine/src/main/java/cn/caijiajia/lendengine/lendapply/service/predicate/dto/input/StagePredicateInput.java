package cn.caijiajia.lendengine.lendapply.service.predicate.dto.input;

import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateInput;
import cn.caijiajia.lendengine.service.stage.StageDom;
import lombok.Getter;
import lombok.Setter;

/**
 * @author liMingLiang
 */
@Getter
@Setter
public class StagePredicateInput extends SimpleLendApplyPredicateInput {

    private StageDom stageDom;

    private UserAccTypeCode userAccTypeCode;

}
