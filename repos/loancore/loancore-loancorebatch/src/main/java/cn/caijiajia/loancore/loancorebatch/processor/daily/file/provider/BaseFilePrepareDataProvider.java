package cn.caijiajia.loancore.loancorebatch.processor.daily.file.provider;

import cn.caijiajia.loancore.common.constant.DailyParameterConstant;
import cn.caijiajia.loancore.common.type.FileTaskStatusEnum;
import cn.caijiajia.loancore.dal.dao.domain.BaseDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanLendFileDO;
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

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 文件通用Provider
 *
 * @author wangzhicheng
 **/
public abstract class BaseFilePrepareDataProvider extends AbstractRemotePrepareDataProvider<String, Long> {

    @Autowired
    private CommonParamUtil commonParamUtil;

    @Override
    protected QueryKeyResult<String, Long> loadKeys(Long minOffset,
                                                  Integer limitSize,
                                                  String databaseName,
                                                  String tableIndex,
                                                  JdbcTemplate jdbcTemplate,
                                                  Map<String, String> parameters) {
        QueryKeyResult<String, Long> queryKeyResult = new QueryKeyResult<>();

        if (minOffset == null) {
            minOffset = 0L;
        }

        String batchNo = parameters.get(DailyParameterConstant.BATCH_NO);
        List<ImmutablePair<Long, String>> keys = findKeys(
                minOffset,
                limitSize,
                batchNo,
                jdbcTemplate
        );
        if (CollectionUtils.isEmpty(keys)) {
            return null;
        }

        List<String> strings = keys.stream()
                .map(pair -> pair.getLeft() + StringPool.COMMA + pair.getRight())
                .collect(Collectors.toList());
        queryKeyResult.setKeys(strings);

        Optional<Long> maxId = keys.stream()
                .map(ImmutablePair::getLeft)
                .max(Comparator.comparing(id -> id));
        queryKeyResult.setOffset(maxId.orElseThrow(
                () -> ExceptionUtils.newArgumentException("获取最大id失败"))
        );
        return queryKeyResult;
    }

    /**
     * findKeys
     *
     * @param minOffset 最小偏移量
     * @param limitSize 查询数量
     * @param batchNo 批次号
     * @param jdbcTemplate jdbcTemplate
     * @return List<ImmutablePair<Long, String>>
     */
    private List<ImmutablePair<Long, String>> findKeys(long minOffset,
                                          Integer limitSize,
                                          String batchNo,
                                          JdbcTemplate jdbcTemplate) {
        NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(jdbcTemplate);
        MapSqlParameterSource parameters = new MapSqlParameterSource()
                .addValue(DailyParameterConstant.MIN_OFFSET, minOffset)
                .addValue(DailyParameterConstant.LIMIT_SIZE, limitSize)
                .addValue(DailyParameterConstant.BATCH_NO, batchNo);

        return namedParameterJdbcTemplate.query(
                getFetchDataSql(),
                parameters,
                (rs, rowNum) -> ImmutablePair.of(rs.getLong(DailyParameterConstant.ID), rs.getString(DailyParameterConstant.UID)));
    }

    protected abstract String getFetchDataSql();

    @Override
    protected FileOssConfig getFileOssConfig(JobExecution jobExecution) {
        String jobName = jobExecution.getJobInstance().getJobName();
        return commonParamUtil.getFileOssConfigByJobName(jobName);
    }
}
