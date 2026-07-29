package cn.sunline.cls.base.facility.query;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.param.enums.TermType;
import cn.sunline.cls.param.enums.TxnCode;
import cn.sunline.cls.param.enums.TxnGroup;
import org.springframework.stereotype.Service;

import cn.sunline.dbs.KD;
import cn.sunline.yer.dictionary.enums.OrderType;

@Service
public class TxnGlInquirer {
    @PersistenceContext(unitName = "default")
    private EntityManager em;
    QClsTxnGl qClsTxnGl = QClsTxnGl.clsTxnGl;
    QClsTxn qClsTxn = QClsTxn.clsTxn;
    static OrderType[] repayOrderType = null;
    static OrderType[] payOrderType = null;
    static OrderType[] txnOrderType = null;
    static {
        OrderType[] enumConstants = OrderType.class.getEnumConstants();
        List<OrderType> repayOrderTypeList = Arrays.stream(enumConstants)
                .filter(orderType -> orderType.isRepay())//根据是否是还款类型过滤
                .collect(Collectors.toList());
        repayOrderType = new OrderType[repayOrderTypeList.size()];
        for (int i = 0; i < repayOrderTypeList.size(); i++) {
            repayOrderType[i]=repayOrderTypeList.get(i);
        }
        //添加放款交易
        payOrderType = new OrderType[]{OrderType. WITHDRAW, OrderType. LENDING,OrderType. RETURN ,OrderType. DEPOSIT};
        txnOrderType = new OrderType[repayOrderType.length+payOrderType.length];
        for (int i = 0; i < repayOrderType.length; i++) {
            txnOrderType[i]=repayOrderType[i];
        }
        for (int i = repayOrderType.length,j=0; i < txnOrderType.length; i++,j++) {
            txnOrderType[i]=payOrderType[j];
        }
    }

    /**
     * 获取batchDate当天的放款、还款交易
     * @param billNo
     * @param txnDate
     * @return
     */
    public List<ClsTxnGl> findTxnGls(String billNo, Date txnDate){
        return  KD.jpaQueryFactory(em).selectFrom(qClsTxnGl)
                .where(qClsTxnGl.billNo.eq(billNo).and(qClsTxnGl.txnDate.eq(txnDate))
                        .and(qClsTxnGl.termType.notIn(TermType.D)) //过滤溢缴款信息
//                        .and(qClsTxnGl.orderType.in(txnOrderType))
                )
                .fetch();
    }

    /**
     * 根据order查询gl
     * @param billNo
     * @param orders
     * @return
     */
    public List<ClsTxnGl> findTxnGLsByOrders(String billNo, List<ClsOrder> orders){
        List<String> orderIdList = orders.stream().map(order -> order.getOrderId()).collect(Collectors.toList());
        String[] ordersArr = new String[orderIdList.size()];
        for (int i = 0; i < orderIdList.size(); i++) {
            ordersArr[i]=orderIdList.get(i);
        }
        return KD.jpaQueryFactory(em).selectFrom(qClsTxnGl)
                .where(qClsTxnGl.billNo.eq(billNo).and(qClsTxnGl.orderId.in(ordersArr)))
                .fetch();
    }

    /**
     * 获取batchDate当天的放款、还款交易
     * @param billNo
     * @param txnDate
     * @return
     */
    public List<ClsTxn> findTxn(String billNo, Date txnDate){
        return  KD.jpaQueryFactory(em).selectFrom(qClsTxn)
                .where(qClsTxn.billNo.eq(billNo).and(qClsTxn.txnDate.eq(txnDate).and(qClsTxn.txnGroup.eq(TxnGroup.REPAY))
                        .and(qClsTxn.txnCode.in(TxnCode.T804,TxnCode.T807,TxnCode.T804,TxnCode.T814)))
                )
                .fetch();
    }
}
