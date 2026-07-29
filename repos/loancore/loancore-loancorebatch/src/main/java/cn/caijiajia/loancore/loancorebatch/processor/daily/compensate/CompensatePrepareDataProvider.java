package cn.caijiajia.loancore.loancorebatch.processor.daily.compensate;

import cn.caijiajia.loancore.component.config.Configs;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.loancorebatch.processor.daily.utils.CommonParamUtil;
import cn.caijiajia.loancore.springbatch.config.StringPool;
import cn.caijiajia.loancore.springbatch.data.FileOssConfig;
import cn.caijiajia.loancore.springbatch.data.QueryKeyResult;
import cn.caijiajia.loancore.springbatch.ext.processor.provider.AbstractRemotePrepareDataProvider;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.springframework.batch.core.JobExecution;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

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
public class CompensatePrepareDataProvider extends AbstractRemotePrepareDataProvider<String, String> {


    @Autowired
    private Configs configs;
    @Autowired
    private CommonParamUtil commonParamUtil;
    private static final String FIND_CUT_DAY_DATA = "select uid,`bill_no` from cls_term_tableIndex where bill_no>:minOffset AND compensated='P' order by bill_no asc  limit :selectSize";
    private static final String CLS_TERM = "cls_term";


    @Override
    protected QueryKeyResult<String, String> loadKeys(String minOffset, Integer limitSize, String databaseName, String tableIndex, JdbcTemplate jdbcTemplate, Map<String, String> parameters) {
        if (minOffset == null) {
            minOffset = "";
        }
        // ~ 添加业务日期
        QueryKeyResult<String, String> queryKeyResult = new QueryKeyResult<>();
        List<ImmutablePair<String, String>> keys = findKeys(minOffset, limitSize, tableIndex, jdbcTemplate);
        if (CollectionUtils.isEmpty(keys)) {
            return null;
        }
        List<String> strings = keys.stream()
                .map(pair -> pair.getLeft() + StringPool.COMMA + pair.getRight())
                .distinct()
                .collect(Collectors.toList());
        queryKeyResult.setKeys(strings);
        Optional<String> max = keys.stream().map(ImmutablePair::getLeft).max(Comparator.comparing(id -> id));
        queryKeyResult.setOffset(max.orElseThrow(() -> ExceptionUtils.newArgumentException("获取最大id失败")));
        return queryKeyResult;
    }


    /**
     * 查询
     *
     * @param minOffset    最小id
     * @param limitSize    查询数量
     * @param tableIndex   表后缀
     * @param jdbcTemplate jdbcTemplate
     * @return id列表
     */
    private List<ImmutablePair<String, String>> findKeys(String minOffset, Integer limitSize, String tableIndex, JdbcTemplate jdbcTemplate) {
        NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(jdbcTemplate);
        MapSqlParameterSource parameters = new MapSqlParameterSource()
                .addValue("minOffset", minOffset)
                .addValue("selectSize", limitSize);

        return namedParameterJdbcTemplate.query(getFundDataSql().replace("tableIndex", tableIndex), parameters,
                (rs, rowNum) -> ImmutablePair.of(rs.getString("bill_no"), rs.getString("uid"))
        );
    }

    @Override
    protected FileOssConfig getFileOssConfig(JobExecution jobExecution) {
        String jobName = jobExecution.getJobInstance().getJobName();
        return commonParamUtil.getFileOssConfigByJobName(jobName);
    }

    protected String getFundDataSql(){
        return FIND_CUT_DAY_DATA;
    }

    @Override
    protected List<String> getTableShardingValue(String databaseName) {
        Map<String, List<String>> databaseTableIndexConfig = configs.getDatabaseTableIndexConfig();
        List<String> databaseIndexList = databaseTableIndexConfig.get(databaseName + StringPool.UNDERSCORE + CLS_TERM);
        ExceptionUtils.checkNotNull(databaseIndexList, "cls_loan databaseIndex is null");
        return databaseIndexList;
    }
}
