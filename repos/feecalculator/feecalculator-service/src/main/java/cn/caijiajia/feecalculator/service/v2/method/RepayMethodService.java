package cn.caijiajia.feecalculator.service.v2.method;

import cn.caijiajia.feecalculator.common.v2.bo.CalcTrialPlanBo;
import cn.caijiajia.feecalculator.common.v2.bo.TrialPlanDetail;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author yinjiaqi
 * @Date 2020/5/9 14:43
 */
@Service
public interface RepayMethodService {

    List<TrialPlanDetail> trialPlans(CalcTrialPlanBo calcTrialPlanBo);

}
