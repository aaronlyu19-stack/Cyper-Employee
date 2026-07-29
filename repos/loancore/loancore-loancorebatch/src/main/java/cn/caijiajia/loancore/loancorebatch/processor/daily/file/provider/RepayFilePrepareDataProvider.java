package cn.caijiajia.loancore.loancorebatch.processor.daily.file.provider;

import cn.caijiajia.loancore.common.constant.DailyParameterConstant;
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

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 还款文件数据准备
 *
 * @author wangzhicheng
 **/
@Component
public class RepayFilePrepareDataProvider extends AbstractRemotePrepareDataProvider<String, String> {


    protected String getFetchDataSql() {
        return "select uid from loan_repay_file where uid>:minOffset and batch_no=:batchNo and handle_status in('INIT','FAIL') group by uid order by uid limit :limitSize";
    }

    @Autowired
    private CommonParamUtil commonParamUtil;

    @Override
    protected QueryKeyResult<String, String> loadKeys(String minOffset, Integer limitSize, String databaseName, String tableIndex,
                                                      JdbcTemplate jdbcTemplate, Map<String, String> parameters) {
        if (minOffset == null) {
            minOffset = "";
        }
        String batchNo = parameters.get(DailyParameterConstant.BATCH_NO);
        // ~ 添加业务日期
        QueryKeyResult<String, String> queryKeyResult = new QueryKeyResult<>();
        List<String> keys = findKeys(minOffset, limitSize, jdbcTemplate, batchNo);
        if (CollectionUtils.isEmpty(keys)) {
            return null;
        }
        List<String> strings = keys.stream()
                .map(s -> batchNo + StringPool.COMMA + s)
                .collect(Collectors.toList());
        queryKeyResult.setKeys(strings);
        Optional<String> max = keys.stream().max(Comparator.comparing(uid -> uid));
        queryKeyResult.setOffset(max.orElseThrow(() -> ExceptionUtils.newArgumentException("获取最大id失败")));
        return queryKeyResult;
    }


    /**
     * 查询
     *
     * @param minOffset    最小id
     * @param limitSize    查询数量
     * @param jdbcTemplate jdbcTemplate
     * @param batchNo      batchNo
     * @return id列表
     */
    private List<String> findKeys(String minOffset, Integer limitSize, JdbcTemplate jdbcTemplate, String batchNo) {
        NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(jdbcTemplate);
        MapSqlParameterSource parameters = new MapSqlParameterSource()
                .addValue("minOffset", minOffset)
                .addValue("batchNo", batchNo)
                .addValue("limitSize", limitSize);

        return namedParameterJdbcTemplate.query(getFetchDataSql(), parameters,
                (rs, rowNum) -> rs.getString("uid"));
    }

    @Override
    protected FileOssConfig getFileOssConfig(JobExecution jobExecution) {
        String jobName = jobExecution.getJobInstance().getJobName();
        return commonParamUtil.getFileOssConfigByJobName(jobName);
    }

}
