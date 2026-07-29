package cn.caijiajia.lendengine.lendapply.service.predicate.dto.input;

import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateInput;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @author liMingLiang
 */
@Getter
@Setter
public class BankFailedRepeatPredicateInput extends SimpleLendApplyPredicateInput {

    List<LendApplyBo.BankRoute.RouteBankInfo> lendFailedBankList;
}
