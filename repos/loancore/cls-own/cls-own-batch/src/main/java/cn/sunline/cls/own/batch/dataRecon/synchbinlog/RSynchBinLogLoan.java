package cn.sunline.cls.own.batch.dataRecon.synchbinlog;

import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.batch.common.DataReconTypeEnum;
import cn.sunline.cls.infrastructure.shared.model.ClsRepayPlanRecon;
import cn.sunline.cls.infrastructure.shared.model.QClsRepayPlanRecon;
import cn.sunline.cls.own.batch.dataRecon.common.RReconLoan;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.Date;
import java.util.List;

/**
 * 读取对账表里的计划信息
 *
 */
public class RSynchBinLogLoan extends RReconLoan{
    private final Logger logger = LoggerFactory.getLogger(getClass());
    @PersistenceContext(unitName = "default")
    private EntityManager em;
    @Autowired
    private BatchStatusFacility batchStatusFacility;
    private QClsRepayPlanRecon qClsRepayPlanRecon = QClsRepayPlanRecon.clsRepayPlanRecon;


    @Override
    protected List<String> loadKeys() {
        Date bizDate = batchStatusFacility.getSystemStatus().getBizDate();
        logger.info("---------正常还款计划开始更新loan---------批量日期为:{}", bizDate);
        List<String> ids = new JPAQueryFactory(em).select(qClsRepayPlanRecon.orderId).from(qClsRepayPlanRecon)
                .where(qClsRepayPlanRecon.optFlag.in(DataReconTypeEnum.fetchBinlogReconTypeList())
                        .and(qClsRepayPlanRecon.bizDate.eq(bizDate))
                       // .and(qClsRepayPlanRecon.reconSource.eq(getReconParter()))
                )
                .distinct().fetch();
        return ids;
    }
    @Override
    protected List<ClsRepayPlanRecon> fetchClsRepayPlanRecon(String key, Date bizDate){
        return new JPAQueryFactory(em).selectFrom(qClsRepayPlanRecon)
                .where(qClsRepayPlanRecon.orderId.eq(key)
                                .and(qClsRepayPlanRecon.optFlag.in(DataReconTypeEnum.fetchBinlogReconTypeList()))
                                .and(qClsRepayPlanRecon.bizDate.eq(bizDate))
                )
                .fetch();
    }


}