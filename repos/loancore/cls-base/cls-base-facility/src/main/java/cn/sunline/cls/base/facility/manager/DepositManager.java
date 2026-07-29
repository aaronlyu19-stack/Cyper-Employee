package cn.sunline.cls.base.facility.manager;

import java.math.BigDecimal;
import java.util.Objects;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.springframework.stereotype.Component;

import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.cls.infrastructure.shared.model.ClsAcct;
import cn.sunline.cls.infrastructure.shared.model.QClsAcct;
import cn.sunline.cls.param.enums.AcctType;

/**
 * @Author: Qin Ling
 * @Description:  溢缴款管理员
 * @Date:Create：in 2020/4/15 13:48
 */
@Component
public class DepositManager {
    @PersistenceContext(unitName = "default")
    private EntityManager em;

    private QClsAcct qClsAcct = QClsAcct.clsAcct;

    /**
     * 根据客户编号查询当前客户溢缴款
     * @param custId
     * @return
     */
    public ClsAcct findClsAcctDepositByCustId(String custId){
        ClsAcct clsAcct = new JPAQueryFactory(em).selectFrom(qClsAcct).where(qClsAcct.custId.eq(custId), qClsAcct.acctType.eq(AcctType.D)).fetchOne();
        if (Objects.isNull(clsAcct)){
            clsAcct = new ClsAcct();
            clsAcct.setCurrBal(BigDecimal.ZERO);
        }
        return  clsAcct;
    }
}
