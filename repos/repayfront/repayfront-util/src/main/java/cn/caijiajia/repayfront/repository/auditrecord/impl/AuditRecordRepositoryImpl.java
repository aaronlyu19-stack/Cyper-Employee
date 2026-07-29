package cn.caijiajia.repayfront.repository.auditrecord.impl;

import cn.caijiajia.repayfront.common.req.paging.RFBasePagingWithTimeReq;
import cn.caijiajia.repayfront.repository.auditrecord.IAuditRecordRepository;
import cn.caijiajia.repayfront.repository.auditrecord.dto.AuditRecordUpdateForAuditReq;
import cn.caijiajia.repayfront.repository.auditrecord.po.AuditRecordPo;
import cn.caijiajia.repayfront.repository.auditrecord.service.AuditRecordService;
import cn.caijiajia.repayfront.util.RepayPropertyValidator;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import com.github.pagehelper.PageInfo;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * @author liMingLiang
 * @date 2020/3/2
 */
@Repository
public class AuditRecordRepositoryImpl implements IAuditRecordRepository {

    @Autowired
    private AuditRecordService auditRecordService;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private RepayPropertyValidator validator;

    @Override
    public void insertOne(AuditRecordPo po) {
        auditRecordService.insertOne(po);
    }

    @Override
    public Optional<AuditRecordPo> selectOneUpToDate(String uid, String repayElementNo) {
        return auditRecordService.selectByRepayElementNoUpToDate(uid, repayElementNo);
    }

    @Override
    public List<AuditRecordPo> selectByRepayElementNoOneDay(String uid, String repayElementNo, LocalDate submitTime) {
        return auditRecordService.selectRepayElementNoOneDay(uid, repayElementNo, submitTime);
    }

    @Override
    public Optional<AuditRecordPo> selectByAuditSubmitNo(String auditSubmitNo) {
        return auditRecordService.selectByAuditSubmitNo(auditSubmitNo);
    }

    @Override
    public void updateForAudit(AuditRecordUpdateForAuditReq req) {
        validator.validate(req);

        AuditRecordPo po = modelMapper.map(req, AuditRecordPo.class);
        po.setAuditFinishTime(Date.from(Instant.now()));
        auditRecordService.updateForAuditByAuditSubmitNo(po);
    }

    @Override
    public PageInfo<AuditRecordPo> selectRange(AuditRecordPo po, RFBasePagingWithTimeReq pagingWithTimeReq) {
        return auditRecordService.selectRange(po, pagingWithTimeReq);
    }
}
