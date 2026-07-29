package cn.caijiajia.repayfront.repository.auditrecord.service;

import cn.caijiajia.repayfront.common.req.paging.RFBasePagingWithTimeReq;
import cn.caijiajia.repayfront.constants.RFInnerCode;
import cn.caijiajia.repayfront.mysql.domain.TAuditRecord;
import cn.caijiajia.repayfront.mysql.domain.TAuditRecordExample;
import cn.caijiajia.repayfront.mysql.mapper.TAuditRecordMapper;
import cn.caijiajia.repayfront.repository.auditrecord.po.AuditRecordPo;
import cn.caijiajia.repayfront.util.RepayPagingUtils;
import cn.caijiajia.repayfront.util.RepayPropertyValidator;
import cn.caijiajia.tradecommon.tradeutil.ConvertUtils;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.page.PageMethod;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.util.Args;
import org.assertj.core.util.Lists;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/3/2
 */
@Repository
public class AuditRecordService {

    @Autowired
    private TAuditRecordMapper mapper;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private RepayPropertyValidator validator;

    public void insertOne(AuditRecordPo po) {
        validator.validate(po);

        TAuditRecord tAuditRecord = modelMapper.map(po, TAuditRecord.class);
        tAuditRecord.setExtend("{}");
        tAuditRecord.setCreatedBy(RFInnerCode.REPAYFRONT);
        tAuditRecord.setUpdatedBy(RFInnerCode.REPAYFRONT);
        mapper.insertSelective(tAuditRecord);
    }

    public Optional<AuditRecordPo> selectByAuditSubmitNo(String auditSubmitNo) {
        Args.notBlank(auditSubmitNo, "auditSubmitNo");

        TAuditRecordExample example = new TAuditRecordExample();
        example.createCriteria()
            .andAuditSubmitNoEqualTo(auditSubmitNo);
        List<TAuditRecord> tAuditRecordList = mapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tAuditRecordList)) {
            return Optional.empty();
        }
        return Optional.of(modelMapper.map(tAuditRecordList.get(0), AuditRecordPo.class));
    }

    public List<AuditRecordPo> selectRepayElementNoOneDay(String uid, String repayElementNo, LocalDate submitTime) {
        Args.notBlank(uid, "uid");
        Args.notBlank(repayElementNo, "repayElementNo");
        Args.notNull(submitTime, "submitTime");

        TAuditRecordExample example = new TAuditRecordExample();
        example.createCriteria()
            .andUidEqualTo(uid)
            .andRepayElementNoEqualTo(repayElementNo)
            .andAuditSubmitTimeBetween(Date.from(submitTime.atStartOfDay().toInstant(ZoneOffset.ofHours(8))), Date.from(submitTime.plusDays(1).atStartOfDay().toInstant(ZoneOffset.ofHours(8))));
        List<TAuditRecord> tAuditRecordList = mapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tAuditRecordList)) {
            return Lists.newArrayList();
        }
        return tAuditRecordList.stream()
            .map(t -> modelMapper.map(t, AuditRecordPo.class))
            .collect(Collectors.toList());
    }

    public Optional<AuditRecordPo> selectByRepayElementNoUpToDate(String uid, String repayElementNo) {
        Args.notBlank(uid, "uid");
        Args.notBlank(repayElementNo, "repayElementNo");

        TAuditRecordExample example = new TAuditRecordExample();
        example.createCriteria()
            .andUidEqualTo(uid)
            .andRepayElementNoEqualTo(repayElementNo);
        example.setOrderByClause("audit_finish_time DESC limit 1");
        List<TAuditRecord> tAuditRecordList = mapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tAuditRecordList)) {
            return Optional.empty();
        }
        return Optional.of(modelMapper.map(tAuditRecordList.get(0), AuditRecordPo.class));

    }

    public int updateForAuditByAuditSubmitNo(AuditRecordPo po) {
        Args.notBlank(po.getAuditSubmitNo(), "auditSubmitNo");

        TAuditRecord tAuditRecord = modelMapper.map(po, TAuditRecord.class);
        TAuditRecordExample example = new TAuditRecordExample();
        example.createCriteria().andAuditSubmitNoEqualTo(po.getAuditSubmitNo());
        tAuditRecord.setApproverRemark(StringUtils.left(tAuditRecord.getApproverRemark(), 250));
        return mapper.updateByExampleSelective(tAuditRecord, example);
    }

    public PageInfo<AuditRecordPo> selectRange(AuditRecordPo po, RFBasePagingWithTimeReq pagingWithTimeReq) {
        Args.notBlank(po.getUid(), "uid 不能为空");
        Args.notNull(pagingWithTimeReq.getPageNum(), "pageNum 不能为空");
        Args.notNull(pagingWithTimeReq.getPageSize(), "pageSize 不能为空");
        Args.notNull(pagingWithTimeReq.getTimeStart(), "timeStart 不能为空");
        Args.notNull(pagingWithTimeReq.getTimeEnd(), "timeEnd 不能为空");

        TAuditRecordExample example = new TAuditRecordExample();
        example.setOrderByClause("audit_submit_time DESC");
        TAuditRecordExample.Criteria criteria = example.createCriteria()
                .andUidEqualTo(po.getUid())
                .andAuditSubmitTimeBetween(pagingWithTimeReq.getTimeStart(), pagingWithTimeReq.getTimeEnd());
        if (po.getAuditStatus() != null) {
            criteria.andAuditStatusEqualTo(po.getAuditStatus().name());
        }
        if (po.getRepayElementNo() != null) {
            criteria.andRepayElementNoEqualTo(po.getRepayElementNo());
        }
        PageInfo<TAuditRecord> pageInfo = PageMethod.startPage(pagingWithTimeReq.getPageNum(), pagingWithTimeReq.getPageSize())
                .doSelectPageInfo(() -> mapper.selectByExample(example));
        PageInfo<AuditRecordPo> pageInfoResult = RepayPagingUtils.convert(pageInfo);
        pageInfoResult.setList(ConvertUtils.convertByMapper(pageInfo.getList(), AuditRecordPo.class, modelMapper));
        return pageInfoResult;
    }
}
