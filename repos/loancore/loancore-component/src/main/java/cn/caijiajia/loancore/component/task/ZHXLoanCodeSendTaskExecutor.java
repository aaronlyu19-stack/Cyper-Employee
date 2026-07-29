package cn.caijiajia.loancore.component.task;

import cn.caijiajia.loancore.common.type.CompensateStatus;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.TagType;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class ZHXLoanCodeSendTaskExecutor extends LoanCodeSendTaskExecutor {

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
            loanCodeDO.setLabelHandled(StringUtils.isEmpty(rs.getString("label_handled")) ? null : TagType.valueOf(rs.getString("label_handled")));
            loanCodeDO.setLabelObtained(StringUtils.isEmpty(rs.getString("label_obtained")) ? null : TagType.valueOf(rs.getString("label_obtained")));
            loanCodeDO.setLabelOwned(rs.getString("label_owned"));
            loanCodeDO.setLabelProcess(StringUtils.isEmpty(rs.getString("label_process")) ? null : TagType.valueOf(rs.getString("label_process")));
            loanCodeDO.setLabelWriteOff(StringUtils.isEmpty(rs.getString("label_write_off")) ? null : TagType.valueOf(rs.getString("label_write_off")));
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

}
