package cn.caijiajia.loancore.component.task;

import cn.caijiajia.loancore.common.type.AdjustStatus;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.common.type.LoanStatus;
import cn.caijiajia.loancore.common.type.OverDueStage;
import cn.caijiajia.loancore.component.bo.loanlog.LoanLogBO;
import cn.caijiajia.loancore.component.config.AppBizProperties;
import cn.caijiajia.loancore.component.gateway.StandingBookGatewayProxy;
import cn.caijiajia.loancore.component.task.base.ShardingTaskExecutor;
import cn.caijiajia.loancore.component.task.base.ShardingTaskFetchBo;
import cn.caijiajia.loancore.component.task.base.ShardingTaskUpdateBo;
import cn.caijiajia.loancore.dal.dao.ILoanDao;
import cn.caijiajia.loancore.dal.dao.ITermLogDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanLogDO;
import cn.caijiajia.loancore.dal.dao.domain.TermLogDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Component
public class LoanLogSendTaskExecutor extends ShardingTaskExecutor<LoanLogDO> {
    public static final String FETCH_SQL = "select * from `%s%s` where (`adjust_status`='%s' or `adjust_status` is null) and `id`>%d order by `id` limit %d ";
    public static final String UPDATE_SQL = "update `%s%s` set `adjust_status`='%s' where (`adjust_status`='%s' or `adjust_status` is null) and `id`=%d and `jpa_version`=%d ";

    @Autowired
    private StandingBookGatewayProxy standingBookGateway;
    @Autowired
    private AppBizProperties taskProperties;
    @Autowired
    private DaoFactory daoFactory;

    @Override
    protected String buildFetchSql(ShardingTaskFetchBo<LoanLogDO> fetchBo) {
        Long id = fetchBo.getPreMax() == null ? -1 : fetchBo.getPreMax().getId();
        return String.format(FETCH_SQL, taskProperties.getLoanLogTable(), getTableSuffix(fetchBo.getTableIndex()),
                AdjustStatus.F.name(), id, fetchBo.getLimitSize());
    }

    @Override
    protected String buildUpdateSql(ShardingTaskUpdateBo<LoanLogDO> updateBo) {
        return String.format(UPDATE_SQL, taskProperties.getLoanLogTable(), getTableSuffix(updateBo.getTableIndex())
                , updateBo.getSuccess() ? AdjustStatus.S.name() : AdjustStatus.F.name(), AdjustStatus.F.name(), updateBo.getItem().getId(), updateBo.getItem().getJpaVersion());
    }

    @Override
    protected RowMapper<LoanLogDO> rowMapper() {
        return (rs, rowNum) -> {
            LoanLogDO loanLogDO = new LoanLogDO();
            loanLogDO.setId(rs.getLong("id"));
            loanLogDO.setCreatedAt(Optional.ofNullable(rs.getTimestamp("created_at")).map(Timestamp::toLocalDateTime).orElse(null));
            loanLogDO.setUpdatedAt(Optional.ofNullable(rs.getTimestamp("updated_at")).map(Timestamp::toLocalDateTime).orElse(null));
            loanLogDO.setCreatedBy(rs.getString("created_by"));
            loanLogDO.setUpdatedBy(rs.getString("updated_by"));
            loanLogDO.setJpaVersion(rs.getInt("jpa_version"));
            loanLogDO.setUid(rs.getString("uid"));
            loanLogDO.setBillNo(rs.getString("bill_no"));
            loanLogDO.setEventId(rs.getInt("event_id"));
            loanLogDO.setLogUnionId(rs.getString("log_union_id"));
            loanLogDO.setAdjustId(rs.getString("adjust_id"));
            loanLogDO.setAdjustType(LoanEventEnum.valueFrom(rs.getString("adjust_type")));
            loanLogDO.setAdjustStatus(AdjustStatus.valueFrom(rs.getString("adjust_status")));
            loanLogDO.setPreOverdueStatus(OverDueStage.valueFrom(rs.getString("pre_overdue_status")));
            loanLogDO.setPostOverdueStatus(OverDueStage.valueFrom(rs.getString("post_overdue_status")));
            loanLogDO.setPreLoanStatus(LoanStatus.valueFrom(rs.getString("pre_loan_status")));
            loanLogDO.setPostLoanStatus(LoanStatus.valueFrom(rs.getString("post_loan_status")));
            loanLogDO.setPreCutdayExceedStatus(OverDueStage.valueFrom(rs.getString("pre_cutday_exceed_status")));
            loanLogDO.setPostCutdayExceedStatus(OverDueStage.valueFrom(rs.getString("post_cutday_exceed_status")));
            loanLogDO.setOrderId(rs.getString("order_id"));
            loanLogDO.setLoanPrin(rs.getInt("loan_prin"));
            loanLogDO.setBizType(rs.getString("biz_type"));
            loanLogDO.setBank(rs.getString("bank"));
            loanLogDO.setProductCd(rs.getString("product_cd"));
            loanLogDO.setInitTerm(rs.getInt("init_term"));
            loanLogDO.setIntRate(rs.getBigDecimal("int_rate"));
            loanLogDO.setLendingDate(Optional.ofNullable(rs.getTimestamp("lending_date")).map(item -> item.toLocalDateTime().toLocalDate()).orElse(null));
            loanLogDO.setOrderCreateTime(Optional.ofNullable(rs.getTimestamp("order_create_time")).map(Timestamp::toLocalDateTime).orElse(null));
            loanLogDO.setAssetId(rs.getString("asset_id"));
            loanLogDO.setLendFundId(rs.getString("lend_fund_id"));
            loanLogDO.setRefundedAmount(rs.getInt("refunded_amount"));
            loanLogDO.setRefundChannel(rs.getString("refund_channel"));
            loanLogDO.setDepositBal(rs.getInt("deposit_bal"));
            loanLogDO.setRepayAmount(rs.getInt("repay_amount"));
            loanLogDO.setChannel(rs.getString("channel"));
            loanLogDO.setInComeserial(rs.getString("in_comeserial"));
            loanLogDO.setWorkOrderType(rs.getString("work_order_type"));
            loanLogDO.setOverdueDays(rs.getInt("overdue_days"));
            loanLogDO.setBatchNo(rs.getString("batch_no"));
            loanLogDO.setCoupInfo(rs.getString("coup_info"));
            loanLogDO.setTransDate(Optional.ofNullable(rs.getTimestamp("trans_date")).map(item -> item.toLocalDateTime().toLocalDate()).orElse(null));
            loanLogDO.setExtInfo(rs.getString("ext_info"));
            loanLogDO.setRefundType(rs.getString("refund_type"));
            loanLogDO.setRebateDetails(rs.getString("rebate_details"));
            loanLogDO.setDockingIncomeDate(Optional.ofNullable(rs.getTimestamp("docking_income_date")).map(Timestamp::toLocalDateTime).orElse(null));
            loanLogDO.setAdjustTerm(rs.getString("adjust_term"));
            return loanLogDO;
        };
    }

    @Override
    protected boolean process(List<LoanLogDO> loanLogDOS) {
        Map<String, List<TermLogDO>> map = Maps.newHashMap();
        Map<String, LoanDO> loanDOMap = Maps.newHashMap();
        for (LoanLogDO loanLogDO : loanLogDOS) {
            ITermLogDao termLogDao = daoFactory.getDao(ITermLogDao.class);
            List<TermLogDO> termLogDOS = termLogDao.findByLoanUnionId(loanLogDO.getUid(), loanLogDO.getLogUnionId());
            map.put(loanLogDO.getLogUnionId(), termLogDOS);
            if(Objects.isNull(loanDOMap.get(loanLogDO.getBillNo()))){
                ILoanDao dao = daoFactory.getDao(ILoanDao.class);
                LoanDO loan = dao.findLoan(loanLogDO.getUid(), loanLogDO.getBillNo());
                loanDOMap.put(loanLogDO.getBillNo(), loan);
            }
        }
        return standingBookGateway.sendLoanEvent(new LoanLogBO().setLoanLogs(loanLogDOS).setLoanDOMap(loanDOMap).setTermLogMap(map));
    }
}
