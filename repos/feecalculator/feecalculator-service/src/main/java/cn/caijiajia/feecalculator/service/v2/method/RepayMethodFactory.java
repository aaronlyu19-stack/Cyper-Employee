package cn.caijiajia.feecalculator.service.v2.method;

import cn.caijiajia.feecalculator.service.v2.method.impl.CalcInterestByDayService;
import cn.caijiajia.feecalculator.service.v2.method.impl.EqualPrincipalAndInterestService;
import cn.caijiajia.feecalculator.service.v2.method.impl.TradePlanCalcService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.def.ProductSub;
import cn.sunline.cls.param.enums.ProductGroupType;
import cn.sunline.cls.param.enums.RepayMethod;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author yinjiaqi
 * @Date 2020/5/9 14:33
 */
@Service
public class RepayMethodFactory {

    @Autowired
    private CalcInterestByDayService calcInterestByDayService;
    @Autowired
    private EqualPrincipalAndInterestService equalPrincipalAndInterestService;
    @Autowired
    private TradePlanCalcService transPlanAdjustFirstService;

    public RepayMethodService getRepayMethodFactory(ProductGroup productGroup, ProductSub productSub) {
        if (productSub.repayMethod == RepayMethod.AI) {
            if (productGroup.productGroupType == ProductGroupType.Z) {
                return transPlanAdjustFirstService;
            } else {
                return equalPrincipalAndInterestService;
            }
        } else if (productSub.repayMethod == RepayMethod.OT) {
            return calcInterestByDayService;
        } else {
            throw new CjjClientException();
        }
    }
}
