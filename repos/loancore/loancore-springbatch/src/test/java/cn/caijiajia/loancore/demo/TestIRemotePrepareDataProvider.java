package cn.caijiajia.loancore.demo;

import cn.caijiajia.loancore.springbatch.data.FileOssConfig;
import cn.caijiajia.loancore.springbatch.data.QueryKeyResult;
import cn.caijiajia.loancore.springbatch.ext.processor.provider.AbstractRemotePrepareDataProvider;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.springframework.batch.core.JobExecution;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class TestIRemotePrepareDataProvider extends AbstractRemotePrepareDataProvider<Long,Long> {


    private static final String FIND_BY_JOB = "select id,uid from customer_summary_:tableIndex where id>:minOffset limit :selectSize";


    @Override
    protected QueryKeyResult<Long,Long> loadKeys(Long minOffset, Integer selectSize, String databaseName, String tableIndex,JdbcTemplate jdbcTemplate, Map<String, String> parameters) {
        if (minOffset == null) {
            minOffset = 0L;
        }
        QueryKeyResult<Long,Long> queryKeyResult = new QueryKeyResult<>();
        List<ImmutablePair<Long, String>> keys = findKeys(minOffset, selectSize,tableIndex,jdbcTemplate);
        if (CollectionUtils.isEmpty(keys)) {
            return null;
        }
        List<java.lang.Long> ids = keys.stream().map(ImmutablePair::getLeft).collect(Collectors.toList());
        queryKeyResult.setKeys(ids);
        Optional<Long> min = ids.stream().max(Comparator.comparing(id -> id));
        queryKeyResult.setOffset(min.get());
        return queryKeyResult;

    }

    @Override
    protected List<String> getTableShardingValue(String databaseName) {
        if ("ds_0".equals(databaseName)) {
            return Lists.newArrayList("0", "1", "2");
        } else {
            return Lists.newArrayList("3", "4", "5");
        }
    }

    @Override
    protected FileOssConfig getFileOssConfig(JobExecution jobExecution) {
        FileOssConfig fileOssConfig = new FileOssConfig();
        fileOssConfig.setBucketName("lattebank-loancore-sit");
        fileOssConfig.setFolderName("SHUHE/loancorejob/data/test");
        return fileOssConfig;
    }

    public List<ImmutablePair<Long, String>> findKeys(long minOffset, Integer selectSize, String tableIndex,JdbcTemplate jdbcTemplate) {
        NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(jdbcTemplate);
        MapSqlParameterSource parameters = new MapSqlParameterSource()
                .addValue("tableIndex", Integer.valueOf(tableIndex))
                .addValue("minOffset", minOffset)
                .addValue("selectSize", selectSize);
        return namedParameterJdbcTemplate.query(FIND_BY_JOB, parameters,
                (rs, rowNum) -> ImmutablePair.of(rs.getLong("id"), rs.getString("uid"))
        );
    }
}
