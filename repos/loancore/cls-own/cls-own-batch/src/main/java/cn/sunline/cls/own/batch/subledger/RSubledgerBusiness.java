package cn.sunline.cls.own.batch.subledger;

import cn.sunline.batch.task.reader.db.DBLargeReader;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.infrastructure.shared.model.ClsSubLoanLog;
import cn.sunline.cls.infrastructure.shared.model.QClsSubLoanLog;
import cn.sunline.common.DateUtils;
import cn.sunline.common.KC;
import cn.sunline.yer.dictionary.enums.AdjustType;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <pre>
 * 子借据推送台账数据加载
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/2/21
 */
public class RSubledgerBusiness  extends DBLargeReader<String, SubLedgerRecItem> {
    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private BatchStatusFacility batchFacility;

    @PersistenceContext(unitName = "default")
    private EntityManager em;

    QClsSubLoanLog qClsSubLoanLog = QClsSubLoanLog.clsSubLoanLog;


    @Override
    protected JPAQuery<String> loadKeysJPAQuery() {
        logger.debug("batchDate ------------" + KC.date.format(batchFacility.getSystemStatus().getBizDate(), KC.datetimePattern.DATE));
        return new JPAQueryFactory(em).select(qClsSubLoanLog.subBillNo).from(qClsSubLoanLog).where(qClsSubLoanLog.adjustStatus.eq("F")).groupBy(qClsSubLoanLog.subBillNo);

    }

    @Override
    protected SubLedgerRecItem loadItemByKey(String key) {
        SubLedgerRecItem item = new SubLedgerRecItem();
        List<ClsSubLoanLog> unLedgerList=new JPAQueryFactory(em).select(qClsSubLoanLog).from(qClsSubLoanLog).where(qClsSubLoanLog.subBillNo.eq(key).and(qClsSubLoanLog.adjustStatus.eq("F"))).orderBy(qClsSubLoanLog.eventId.asc()).fetch();

        item.setBillNo(key);

        // 过滤数据修复事件
        if (CollectionUtils.isNotEmpty(unLedgerList)) {
            List<ClsSubLoanLog> repairLedgerList = unLedgerList.stream().filter(l -> AdjustType.valueOf(l.getAdjustType()).isDataRepair()).collect(Collectors.toList());
            item.setRepairLedgerList(repairLedgerList);
            unLedgerList = unLedgerList.stream().filter(l -> !AdjustType.valueOf(l.getAdjustType()).isDataRepair()).collect(Collectors.toList());
        }

        item.setUnLedgerList(unLedgerList);
//        Date failTime = DateUtils.addHours(new Date(), -1);
//        boolean match = unLedgerList.stream().anyMatch(it -> it.getCreatedAt().compareTo(failTime) < 0);
//        if(match){
//            item.setFailLedgerList(unLedgerList);
//        }else{
//
//        }
        return item;
    }
}
