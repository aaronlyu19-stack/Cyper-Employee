package cn.caijiajia.loancore.loancorebatch.processor.daily.cutday;

import cn.caijiajia.loancore.common.util.DateUtil;
import cn.caijiajia.loancore.component.config.Configs;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.loancorebatch.processor.daily.utils.CommonParamUtil;
import cn.caijiajia.loancore.springbatch.config.StringPool;
import cn.caijiajia.loancore.springbatch.data.FileOssConfig;
import cn.caijiajia.loancore.springbatch.data.QueryKeyResult;
import cn.caijiajia.loancore.springbatch.ext.processor.provider.AbstractRemotePrepareDataProvider;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.ImmutablePair;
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
 * 日切数据准备
 *
 * @author zfl
 * @date 2024/10/29 10:16
 */
@Component
public class CutDayPrepareDataProvider extends AbstractRemotePrepareDataProvider<String, Long> {


    @Autowired
    private Configs configs;
    @Autowired
    private CommonParamUtil commonParamUtil;
    private static final String FIND_CUT_DAY_DATA = "select id,uid from cls_loan_tableIndex force index(idx_loan_status_id) where id>:minOffset AND loan_status in('N','O','T') AND bank != 'FOCUS_LOAN' AND lending_date<:deadline order by id limit :selectSize";
    private static final String CLS_LOAN = "cls_loan";


    @Override
    protected QueryKeyResult<String, Long> loadKeys(Long minOffset, Integer limitSize, String databaseName, String tableIndex, JdbcTemplate jdbcTemplate, Map<String, String> parameters) {
        if (minOffset == null) {
            minOffset = 0L;
        }
        // ~ 添加业务日期
        LocalDate bizDate = commonParamUtil.getBizDate();
        QueryKeyResult<String, Long> queryKeyResult = new QueryKeyResult<>();
        List<ImmutablePair<Long, String>> keys = findKeys(minOffset, limitSize, tableIndex, jdbcTemplate, bizDate);
        if (CollectionUtils.isEmpty(keys)) {
            return null;
        }
        List<String> strings = keys.stream().map(pair -> pair.getLeft() + StringPool.COMMA + pair.getRight()).collect(Collectors.toList());
        queryKeyResult.setKeys(strings);
        Optional<Long> min = keys.stream().map(ImmutablePair::getLeft).max(Comparator.comparing(id -> id));
        queryKeyResult.setOffset(min.orElseThrow(() -> ExceptionUtils.newArgumentException("获取最大id失败")));
        return queryKeyResult;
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
    private List<ImmutablePair<Long, String>> findKeys(long minOffset, Integer limitSize, String tableIndex, JdbcTemplate jdbcTemplate, LocalDate bizDate) {
        NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(jdbcTemplate);
        MapSqlParameterSource parameters = new MapSqlParameterSource()
                .addValue("minOffset", minOffset)
                .addValue("deadline", DateUtil.convertString(bizDate))
                .addValue("selectSize", limitSize);
        String cutDaySelectSql = FIND_CUT_DAY_DATA;
        if (StringUtils.isNotEmpty(configs.getCutDaySelectSql())) {
            cutDaySelectSql = configs.getCutDaySelectSql();
        }
        return namedParameterJdbcTemplate.query(cutDaySelectSql.replace("tableIndex", tableIndex), parameters,
                (rs, rowNum) -> ImmutablePair.of(rs.getLong("id"), rs.getString("uid"))
        );
    }

    @Override
    protected FileOssConfig getFileOssConfig(JobExecution jobExecution) {
        String jobName = jobExecution.getJobInstance().getJobName();
        return commonParamUtil.getFileOssConfigByJobName(jobName);
    }

    @Override
    protected List<String> getTableShardingValue(String databaseName) {
        Map<String, List<String>> databaseTableIndexConfig = configs.getDatabaseTableIndexConfig();
        List<String> databaseIndexList = databaseTableIndexConfig.get(databaseName + StringPool.UNDERSCORE + CLS_LOAN);
        ExceptionUtils.checkNotNull(databaseIndexList, "cls_loan databaseIndex is null");
        return databaseIndexList;
    }
}
