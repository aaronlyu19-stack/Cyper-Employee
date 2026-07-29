package cn.caijiajia.loancore.loancorebatch.processor.daily.summary;

import cn.caijiajia.loancore.common.util.DateUtil;
import cn.caijiajia.loancore.component.config.Configs;
import cn.caijiajia.loancore.dal.dao.domain.CustomerSummaryDO;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.loancorebatch.processor.daily.utils.CommonParamUtil;
import cn.caijiajia.loancore.springbatch.config.StringPool;
import cn.caijiajia.loancore.springbatch.data.FileOssConfig;
import cn.caijiajia.loancore.springbatch.data.QueryKeyResult;
import cn.caijiajia.loancore.springbatch.ext.processor.provider.AbstractRemotePrepareDataProvider;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.batch.core.JobExecution;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author zfl
 * @date 2024/10/31 16:43
 */
@Component
public class SummaryPrepareDataProvider extends AbstractRemotePrepareDataProvider<String,Long> {


    @Autowired
    private CommonParamUtil commonParamUtil;
    @Autowired
    private Configs configs;

    private static final String FIND_SUMMARY_DATA = "select id,uid,loan_principal from customer_summary_tableIndex where id>:minOffset AND created_at<:deadline limit :selectSize";

    private static final String CUSTOMER_SUMMARY = "customer_summary";

    @Override
    protected QueryKeyResult<String,Long> loadKeys(Long minOffset, Integer limitSize, String databaseName, String tableIndex, JdbcTemplate jdbcTemplate, Map<String, String> parameters) {
        if (minOffset == null) {
            minOffset = 0L;
        }
        QueryKeyResult<String,Long> queryKeyResult = new QueryKeyResult<>();
        LocalDate bizDate = commonParamUtil.getBizDate();
        List<CustomerSummaryDO> customerSummaryDOS;
        while (true) {
            customerSummaryDOS = findKeys(minOffset, limitSize, tableIndex, jdbcTemplate, bizDate);
            if (CollectionUtils.isEmpty(customerSummaryDOS)) {
                return null;
            }
            Optional<Long> min = customerSummaryDOS.stream().map(CustomerSummaryDO::getId).max(Comparator.comparing(id -> id));
            minOffset = min.orElseThrow(() -> ExceptionUtils.newArgumentException("获取最大id失败"));
            // ~ 过滤
            customerSummaryDOS = customerSummaryDOS.stream().filter(customerSummaryDO -> customerSummaryDO.getLoanPrincipal() > 0).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(customerSummaryDOS)) {
                continue;
            }
            List<String> uidList = customerSummaryDOS.stream().map(CustomerSummaryDO::getUid).collect(Collectors.toList());
            queryKeyResult.setKeys(uidList);
            queryKeyResult.setOffset(minOffset);
            return queryKeyResult;
        }

    }

    /**
     * 查询
     *
     * @param minOffset    最小id
     * @param limitSize    查询数量
     * @param tableIndex   表后缀
     * @param jdbcTemplate jdbcTemplate
     * @param bizDate      业务日期
     * @return id列表
     */
    private List<CustomerSummaryDO> findKeys(long minOffset, Integer limitSize, String tableIndex, JdbcTemplate jdbcTemplate, LocalDate bizDate) {
        NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(jdbcTemplate);
        MapSqlParameterSource parameters = new MapSqlParameterSource()
                .addValue("deadline", DateUtil.convertString(bizDate))
                .addValue("minOffset", minOffset)
                .addValue("selectSize", limitSize);
        return namedParameterJdbcTemplate.query(FIND_SUMMARY_DATA.replace("tableIndex",tableIndex), parameters,
                (rs, rowNum) -> {
                    CustomerSummaryDO customerSummaryDO = new CustomerSummaryDO();
                    customerSummaryDO.setUid(rs.getString("uid"))
                            .setLoanPrincipal(rs.getInt("loan_principal"))
                            .setId(rs.getLong("id"));
                    return customerSummaryDO;
                });
    }

    @Override
    protected FileOssConfig getFileOssConfig(JobExecution jobExecution) {
        String jobName = jobExecution.getJobInstance().getJobName();
        return commonParamUtil.getFileOssConfigByJobName(jobName);
    }


    @Override
    protected List<String> getTableShardingValue(String databaseName) {
        Map<String, List<String>> databaseTableIndexConfig = configs.getDatabaseTableIndexConfig();
        List<String> databaseIndexList = databaseTableIndexConfig.get(databaseName + StringPool.UNDERSCORE + CUSTOMER_SUMMARY);
        ExceptionUtils.checkNotNull(databaseIndexList, "customer_summary databaseIndex is null");
        return databaseIndexList;
    }
}
