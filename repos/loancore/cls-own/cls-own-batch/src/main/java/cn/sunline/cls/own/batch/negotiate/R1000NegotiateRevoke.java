package cn.sunline.cls.own.batch.negotiate;

import cn.sunline.cls.base.facility.context.NegotiateInfo;
import cn.sunline.cls.base.facility.query.NegotiateInquirer;
import org.springframework.beans.factory.annotation.Autowired;

import com.querydsl.jpa.impl.JPAQuery;

import cn.sunline.batch.task.reader.db.DBLargeReader;
import cn.sunline.batch.utils.BatchStatusFacility;

/**
 * 协商还款逾期撤销数据加载
 *
 * @author mast
 */
public class R1000NegotiateRevoke extends DBLargeReader<String, NegotiateInfo> {

    @Autowired
    private NegotiateRevokeService negotiateRevokeService;
    @Autowired
    private NegotiateInquirer negotiateInquirer;
    @Autowired
    private BatchStatusFacility batchFacility;


    @Override
    protected JPAQuery<String> loadKeysJPAQuery() {
        return negotiateInquirer.queryOverdueClsTermNegotiate(batchFacility.getBatchDate());
    }


    @Override
    protected NegotiateInfo loadItemByKey(String key) {
        return negotiateRevokeService.loadItemByKey(key);
    }


}
