package cn.sunline.cls.own.batch.penAcru;

import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.QClsOrder;
import cn.sunline.common.KC;
import cn.sunline.common.constant.Constants;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.ArrayList;
import java.util.List;

/**
 * @program: cls-parent
 * @description:
 * @author: moruihai
 * @create: 2022-08-30 20:41
 **/

@Service
@Slf4j
public class PenAcruService {
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private BatchStatusFacility batchFacility;

    @PersistenceContext(unitName = "default")
    protected EntityManager em;

    private QClsOrder qClsOrder = QClsOrder.clsOrder;

    public List<LoanInfo> loadItemByKey(String key) {
        KC.threadLocal.setCurrentOrg(Constants.ORG);
        List<LoanInfo> loanInfoList = new ArrayList<>();
        LoanInfo info = new LoanInfo();
        info.setProcessDate(batchFacility.getBatchDate());
        ClsOrder clsOrder = new JPAQueryFactory(em).select(qClsOrder).from(qClsOrder).where(qClsOrder.orderId.eq(key)).fetchOne();
        //处理撤销的订单
        info.setOrder(clsOrder);
        //撤销借据对应的当天的还款订单
        List<ClsOrder> clsOrderList = new JPAQueryFactory(em)
                .select(qClsOrder)
                .from(qClsOrder)
                .where(qClsOrder.orderStatus.eq(OrderStatus.S),
                        qClsOrder.billNo.eq(clsOrder.getBillNo()),
                        qClsOrder.setupDate.eq(batchFacility.getSystemStatus().getBizDate())
                        ,qClsOrder.repayInfo.isNotNull()
                        ,qClsOrder.orderType.ne(OrderType.REPAY_REVOKE))
                .fetch();
        info.setClsOrderList(clsOrderList);
        loanInfoList.add(info);;

        return loanInfoList;
    }
}
