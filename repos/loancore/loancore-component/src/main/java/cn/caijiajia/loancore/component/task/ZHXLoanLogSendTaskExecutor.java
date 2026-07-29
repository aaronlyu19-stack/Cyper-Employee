package cn.caijiajia.loancore.component.task;

import cn.caijiajia.loancore.common.type.*;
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
public class ZHXLoanLogSendTaskExecutor extends LoanLogSendTaskExecutor {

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
            loanLogDO.setLoanPrin(rs.getInt("loan_prin"));
            loanLogDO.setBizType(rs.getString("product_cd"));
            loanLogDO.setBank(rs.getString("bank"));
            loanLogDO.setProductCd(rs.getString("product_cd"));
            loanLogDO.setInitTerm(rs.getInt("loan_term"));
            loanLogDO.setIntRate(rs.getBigDecimal("int_rate"));
            loanLogDO.setLendingDate(Optional.ofNullable(rs.getTimestamp("withdraw_date")).map(item -> item.toLocalDateTime().toLocalDate()).orElse(null));
            loanLogDO.setOrderCreateTime(Optional.ofNullable(rs.getTimestamp("created_at")).map(Timestamp::toLocalDateTime).orElse(null));
            loanLogDO.setAssetId(rs.getString("asset_id"));
            loanLogDO.setRefundedAmount(rs.getInt("refunded_amount"));
            loanLogDO.setRefundChannel(rs.getString("refund_channel"));
            loanLogDO.setDepositBal(rs.getInt("deposit_bal"));
            loanLogDO.setRepayAmount(rs.getInt("repay_amount"));
            loanLogDO.setChannel(rs.getString("channel"));
            loanLogDO.setInComeserial(rs.getString("in_comeserial"));
            loanLogDO.setOverdueDays(rs.getInt("overdue_days"));
            loanLogDO.setBatchNo(rs.getString("batch_no"));
            loanLogDO.setCoupInfo(rs.getString("coup_info"));
            loanLogDO.setTransDate(Optional.ofNullable(rs.getTimestamp("trans_date")).map(item -> item.toLocalDateTime().toLocalDate()).orElse(null));
            loanLogDO.setExtInfo(rs.getString("ext_info"));
            loanLogDO.setRefundType(rs.getString("refund_type"));
            loanLogDO.setAdjustTerm(rs.getString("adjust_term"));
            loanLogDO.setPaidOutType(PaidOutType.valueFrom(rs.getString("paid_out_type")));
            return loanLogDO;
        };
    }
}
