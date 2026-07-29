package cn.caijiajia.feecalculator.service.lendtrial;

import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import cn.caijiajia.feecalculator.common.req.LendTrialReq;
import cn.caijiajia.feecalculator.common.resp.LendTrialResp;
import cn.caijiajia.feecalculator.service.interest.CalculationMethod;
import cn.caijiajia.loanutil.util.more.preconditions.CjjClientPreconditions;
import cn.caijiajia.productconfig.common.constant.CalculationMethodEnum;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.ListableBeanFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Created by wangzhiwei on 17/9/5.
 */
@Service
public class CalculationMethodFactory implements InitializingBean {
    @Autowired
    private ListableBeanFactory beanFactory;
    private Map<String, CalculationMethod> calculationMethodMap;

    public CalculationMethod getCalculationMethod(CalculationMethodEnum calculationMethod) {
        String types = calculationMethod.toString();
        return CjjClientPreconditions.notNull(calculationMethodMap.get(types), ErrorCode.ERR_NO_CALC_TYPE.getValue(), types);
    }

    public List<LendTrialResp> getLendTrialList(CalculationMethodEnum calculationMethod, LendTrialReq lendTrialReq) {
        return getCalculationMethod(calculationMethod).getLendTrialList(lendTrialReq);
    }

    @Override
    public void afterPropertiesSet() {
        calculationMethodMap = this.beanFactory.getBeansOfType(CalculationMethod.class).values().stream().
                collect(Collectors.toMap(e -> e.fitMethodName().toString(), Function.identity()));
    }
}
