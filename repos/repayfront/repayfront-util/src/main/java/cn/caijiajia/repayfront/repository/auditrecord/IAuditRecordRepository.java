package cn.caijiajia.repayfront.repository.auditrecord;

import cn.caijiajia.repayfront.common.req.paging.RFBasePagingWithTimeReq;
import cn.caijiajia.repayfront.repository.auditrecord.dto.AuditRecordUpdateForAuditReq;
import cn.caijiajia.repayfront.repository.auditrecord.po.AuditRecordPo;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import com.github.pagehelper.PageInfo;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * @author liMingLiang
 * @date 2020/3/2
 */
public interface IAuditRecordRepository {

    void insertOne(AuditRecordPo po);

    Optional<AuditRecordPo> selectOneUpToDate(String uid, String repayElementNo);

    List<AuditRecordPo> selectByRepayElementNoOneDay(String uid, String repayElementNo, LocalDate submitTime);

    Optional<AuditRecordPo> selectByAuditSubmitNo(String auditSubmitNo);

    void updateForAudit(AuditRecordUpdateForAuditReq req);

    PageInfo<AuditRecordPo> selectRange(AuditRecordPo po, RFBasePagingWithTimeReq pagingWithTimeReq);

}
