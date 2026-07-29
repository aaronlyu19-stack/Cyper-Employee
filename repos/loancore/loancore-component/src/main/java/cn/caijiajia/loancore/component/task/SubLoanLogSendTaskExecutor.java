package cn.caijiajia.loancore.component.task;

import cn.caijiajia.loancore.common.type.AdjustStatus;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.common.type.LoanStatus;
import cn.caijiajia.loancore.common.type.LoanTypeEnum;
import cn.caijiajia.loancore.component.bo.loanlog.SubLoanLogBo;
import cn.caijiajia.loancore.component.config.AppBizProperties;
import cn.caijiajia.loancore.component.gateway.StandingBookGatewayProxy;
import cn.caijiajia.loancore.component.mapper.StandingBookMapper;
import cn.caijiajia.loancore.component.task.base.ShardingTaskExecutor;
import cn.caijiajia.loancore.component.task.base.ShardingTaskFetchBo;
import cn.caijiajia.loancore.component.task.base.ShardingTaskUpdateBo;
import cn.caijiajia.loancore.dal.dao.ILoanLogDao;
import cn.caijiajia.loancore.dal.dao.ISubLoanDao;
import cn.caijiajia.loancore.dal.dao.ISubTermLogDao;
import cn.caijiajia.loancore.dal.dao.ITermLogDao;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * 子借据日志发送台账
 * @author zfl
 * @date 2025/5/21 16:48
 */
@Component
public class SubLoanLogSendTaskExecutor extends ShardingTaskExecutor<SubLoanLogDO> {

    @Autowired
    private StandingBookGatewayProxy standingBookGateway;
    @Autowired
    private AppBizProperties taskProperties;
    @Autowired
    private DaoFactory daoFactory;
    @Autowired
    private StandingBookMapper standingBookMapper;

    public static final String FETCH_SQL = "select * from `%s%s` where (`adjust_status`='%s' or `adjust_status` is null) and `id`>%d order by `id` limit %d ";
    public static final String UPDATE_SQL = "update `%s%s` set `adjust_status`='%s' where (`adjust_status`='%s' or `adjust_status` is null) and `id`=%d and `jpa_version`=%d ";

    @Override
    protected String buildFetchSql(ShardingTaskFetchBo<SubLoanLogDO> fetchBo) {
        Long id = fetchBo.getPreMax() == null ? -1 : fetchBo.getPreMax().getId();
        return String.format(FETCH_SQL, taskProperties.getSubLoanLog(), getTableSuffix(fetchBo.getTableIndex()),
                AdjustStatus.F.name(), id, fetchBo.getLimitSize());
    }

    @Override
    protected String buildUpdateSql(ShardingTaskUpdateBo<SubLoanLogDO> updateBo) {
        return String.format(UPDATE_SQL, taskProperties.getSubLoanLog(), getTableSuffix(updateBo.getTableIndex())
                , updateBo.getSuccess() ? AdjustStatus.S.name() : AdjustStatus.F.name(), AdjustStatus.F.name(), updateBo.getItem().getId(), updateBo.getItem().getJpaVersion());
    }

    @Override
    protected RowMapper<SubLoanLogDO> rowMapper() {
        return (rs, rowNum) -> {
            SubLoanLogDO subLoanLogDO = new SubLoanLogDO();


            subLoanLogDO.setCreatedAt(Optional.ofNullable(rs.getTimestamp("created_at")).map(Timestamp::toLocalDateTime).orElse(null));
            subLoanLogDO.setId(rs.getLong("id"));
            subLoanLogDO.setCreatedBy(rs.getString("created_by"));
            subLoanLogDO.setUpdatedAt(Optional.ofNullable(rs.getTimestamp("updated_at")).map(Timestamp::toLocalDateTime).orElse(null));
            subLoanLogDO.setUpdatedBy(rs.getString("updated_by"));
            subLoanLogDO.setJpaVersion(rs.getInt("jpa_version"));

            subLoanLogDO.setUid(rs.getString("uid"));
            subLoanLogDO.setBillNo(rs.getString("bill_no"));
            subLoanLogDO.setEventId(rs.getInt("event_id"));
            subLoanLogDO.setLogUnionId(rs.getString("log_union_id"));
            subLoanLogDO.setAdjustId(rs.getString("adjust_id"));

            subLoanLogDO.setAdjustType(
                    rs.getString("adjust_type") != null
                            ? LoanEventEnum.valueOf(rs.getString("adjust_type"))
                            : null
            );
            subLoanLogDO.setAdjustStatus(
                    rs.getString("adjust_status") != null
                            ? AdjustStatus.valueOf(rs.getString("adjust_status"))
                            : null
            );
            subLoanLogDO.setPreLoanStatus(
                    rs.getString("pre_loan_status") != null
                            ? LoanStatus.valueOf(rs.getString("pre_loan_status"))
                            : null
            );
            subLoanLogDO.setPostLoanStatus(
                    rs.getString("post_loan_status") != null
                            ? LoanStatus.valueOf(rs.getString("post_loan_status"))
                            : null
            );
            subLoanLogDO.setLoanType(rs.getString("loan_type") != null ? LoanTypeEnum.valueOf(rs.getString("loan_type")) : null);

            subLoanLogDO.setBank(rs.getString("bank"));
            subLoanLogDO.setAssetId(rs.getString("asset_id"));
            subLoanLogDO.setRepayAmount(rs.getInt("repay_amount"));
            subLoanLogDO.setChannel(rs.getString("channel"));
            subLoanLogDO.setInComeSerial(rs.getString("in_comeserial"));

            subLoanLogDO.setTransDate(Optional.ofNullable(rs.getTimestamp("trans_date")).map(item -> item.toLocalDateTime().toLocalDate()).orElse(null));

            subLoanLogDO.setExtInfo(rs.getString("ext_info"));
            subLoanLogDO.setAdjustTerm(rs.getString("adjust_term"));

            return subLoanLogDO;
        };
    }
    @Override
    protected boolean process(List<SubLoanLogDO> subLoanLogDOS) {
        Map<String, List<SubTermLogDO>> subTermDoMap = Maps.newHashMap();
        Map<String, LoanLogDO> loanLogMap = Maps.newHashMap();
        Map<String, SubLoanDO> subLoanDOMap = Maps.newHashMap();
        Map<String, List<TermLogDO>> termLogMap = Maps.newHashMap();
        for (SubLoanLogDO subLoanLogDO : subLoanLogDOS) {
            // ~ 加载子期供日志
            ISubTermLogDao subTermLogDao = daoFactory.getDao(ISubTermLogDao.class);
            List<SubTermLogDO> subTermLogDOS = subTermLogDao.findByLoanSubLogUnionId(subLoanLogDO.getUid(), subLoanLogDO.getLogUnionId());
            subTermDoMap.put(subLoanLogDO.getLogUnionId(), subTermLogDOS);
            // ~ 加载子借据
            SubLoanDO subLoanDO = subLoanDOMap.get(subLoanLogDO.getBillNo());
            if(Objects.isNull(subLoanDO)){
                ISubLoanDao dao = daoFactory.getDao(ISubLoanDao.class);
                subLoanDO = dao.findLoanBySubBillNo(subLoanLogDO.getUid(), subLoanLogDO.getBillNo());
                subLoanDOMap.put(subLoanDO.getSubBillNo(), subLoanDO);
            }
            LoanLogDO loanLog = loanLogMap.get(standingBookMapper.getLoanLogMapKey(subLoanDO.getMainBillNo(),subLoanLogDO.getAdjustId()));
            // ~ 加载主借据日志
            if(Objects.isNull(loanLog)){
                ILoanLogDao loanLogDao = daoFactory.getDao(ILoanLogDao.class);
                loanLog = loanLogDao.findLoanLog(subLoanLogDO.getUid(), subLoanDO.getMainBillNo(), subLoanLogDO.getAdjustId());
                loanLogMap.put(standingBookMapper.getLoanLogMapKey(subLoanDO.getMainBillNo(),subLoanLogDO.getAdjustId()),loanLog);
            }
            //  ~ 加载主期供日志
            if(CollectionUtils.isEmpty(termLogMap.get(standingBookMapper.getLoanLogMapKey(loanLog.getBillNo(),loanLog.getAdjustId())))){
                ITermLogDao termLogDao = daoFactory.getDao(ITermLogDao.class);
                List<TermLogDO> termLogDos = termLogDao.findByLoanUnionId(subLoanLogDO.getUid(), loanLog.getLogUnionId());
                termLogMap.put(standingBookMapper.getLoanLogMapKey(loanLog.getBillNo(),loanLog.getAdjustId()),termLogDos);
            }
        }
        return standingBookGateway.sendLoanEvent(new SubLoanLogBo()
                .setSubLoanLogs(subLoanLogDOS)
                .setSubTermLogDoMap(subTermDoMap)
                .setSubLoanMap(subLoanDOMap)
                .setLoanLogDoMap(loanLogMap)
                .setMainTermLogMa(termLogMap));
    }

}
