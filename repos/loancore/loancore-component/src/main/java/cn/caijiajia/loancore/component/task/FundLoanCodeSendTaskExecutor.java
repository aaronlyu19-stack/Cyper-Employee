package cn.caijiajia.loancore.component.task;

import cn.caijiajia.loancore.common.type.ActualLabelEnum;
import cn.caijiajia.loancore.common.type.CompensateStatus;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.TagType;
import cn.caijiajia.loancore.component.config.AppBizProperties;
import cn.caijiajia.loancore.component.gateway.StandingBookGatewayProxy;
import cn.caijiajia.loancore.component.task.base.ShardingTaskExecutor;
import cn.caijiajia.loancore.component.task.base.ShardingTaskFetchBo;
import cn.caijiajia.loancore.component.task.base.ShardingTaskUpdateBo;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;
import cn.caijiajia.loancore.utils.DefaultUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Created by caijiajia on 2017/9/27.
 * 批量发送资金账单
 */

@Component
public class FundLoanCodeSendTaskExecutor extends ShardingTaskExecutor<LoanCodeDO> {
    public static final String FETCH_SQL = "select * from `%s%s` where (`send_accounting`='%s' or `send_accounting` is null) and `id`>%d order by `id` limit %d";
    public static final String UPDATE_SQL = "update `%s%s` set `send_accounting`='%s' where (`send_accounting`='%s'  or `send_accounting` is null) and `id`=%d and `jpa_version`=%d ";

    @Autowired
    private StandingBookGatewayProxy standingBookGateway;
    @Autowired
    private AppBizProperties taskProperties;

    @Override
    protected String buildFetchSql(ShardingTaskFetchBo<LoanCodeDO> fetchBo) {
        Long id = fetchBo.getPreMax() == null ? -1 : fetchBo.getPreMax().getId();
        return String.format(FETCH_SQL, taskProperties.getFundLoanCodeTable(), getTableEnd(fetchBo.getTableIndex()),
                Indicator.N.name(), id, fetchBo.getLimitSize());
    }

    private String getTableEnd(String tableIndex) {
        return StringUtils.isBlank(tableIndex) ? DefaultUtil.EMPTY : DefaultUtil.UNDERLINE + tableIndex;
    }

    @Override
    protected String buildUpdateSql(ShardingTaskUpdateBo<LoanCodeDO> updateBo) {
        return String.format(UPDATE_SQL, taskProperties.getFundLoanCodeTable(), getTableEnd(updateBo.getTableIndex())
                , updateBo.getSuccess() ? Indicator.Y.name() : Indicator.N.name(), Indicator.N.name(), updateBo.getItem().getId(), updateBo.getItem().getJpaVersion());
    }

    @Override
    protected RowMapper<LoanCodeDO> rowMapper() {
        return (rs, rowNum) -> {
            LoanCodeDO loanCodeDO = new LoanCodeDO();
            loanCodeDO.setAmount(rs.getInt("amount"));
            loanCodeDO.setAssetId(rs.getString("asset_id"));
            loanCodeDO.setBalanceComponent(rs.getString("balance_component"));
            loanCodeDO.setBizSerial(rs.getString("biz_serial"));
            loanCodeDO.setBillCutDayExceedStatus(rs.getString("bill_cut_day_exceed_status"));
            loanCodeDO.setBillNo(rs.getString("bill_no"));
            loanCodeDO.setChannel(rs.getString("channel"));
            loanCodeDO.setCompensatedStatus(CompensateStatus.valueFrom(rs.getString("compensated_status")));
            loanCodeDO.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
            loanCodeDO.setCreatedBy(rs.getString("created_by"));
            loanCodeDO.setExtraInfo(rs.getString("extra_info"));
            loanCodeDO.setId(rs.getLong("id"));
            loanCodeDO.setIncomeDate(rs.getTimestamp("income_date").toLocalDateTime());
            loanCodeDO.setJpaVersion(rs.getInt("jpa_version"));
            String actualLabel = rs.getString("actual_label");
            if(StringUtils.isNotEmpty(actualLabel)){
                if(ActualLabelEnum.buyback.name().equals(actualLabel)){
                    loanCodeDO.setLabelObtained(TagType.BUYBACK);
                } else if (ActualLabelEnum.compensatory.name().equals(actualLabel)) {
                    loanCodeDO.setLabelObtained(TagType.COMPENSATE);
                }
            }
            loanCodeDO.setLabelHandled(org.springframework.util.StringUtils.isEmpty(rs.getString("label_handled")) ? null : TagType.valueOf(rs.getString("label_handled")));

            loanCodeDO.setLabelOwned(rs.getString("label_owned"));
            loanCodeDO.setLabelProcess(org.springframework.util.StringUtils.isEmpty(rs.getString("label_process")) ? null : TagType.valueOf(rs.getString("label_process")));
            loanCodeDO.setLabelWriteOff(org.springframework.util.StringUtils.isEmpty(rs.getString("label_write_off")) ? null : TagType.valueOf(rs.getString("label_write_off")));
            loanCodeDO.setLoanCode(rs.getString("loan_code"));
            loanCodeDO.setLoanCodeId(rs.getString("loan_code_id"));
            loanCodeDO.setLoanCodeName(rs.getString("loan_code_name"));
            loanCodeDO.setOutAccountStatus(Indicator.valueFrom(rs.getString("out_account_status")));
            loanCodeDO.setProductCd(rs.getString("product_cd"));
            loanCodeDO.setSummary(rs.getString("summary"));
            loanCodeDO.setTermId(rs.getString("term_id"));
            loanCodeDO.setTermNo(rs.getInt("term_no"));
            loanCodeDO.setTradeDate(rs.getTimestamp("trade_date").toLocalDateTime());
            loanCodeDO.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
            loanCodeDO.setUpdatedBy(rs.getString("updated_by"));
            loanCodeDO.setUid(rs.getString("uid"));
            loanCodeDO.setSendAccounting(Indicator.valueFrom(rs.getString("send_accounting")));
            return loanCodeDO;
        };
    }

    @Override
    protected boolean process(List<LoanCodeDO> loanCodeDOS) {
        return standingBookGateway.sendLoanCode(loanCodeDOS);
    }
}
