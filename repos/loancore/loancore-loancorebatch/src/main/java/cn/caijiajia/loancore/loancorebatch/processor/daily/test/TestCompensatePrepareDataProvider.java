package cn.caijiajia.loancore.loancorebatch.processor.daily.test;

import cn.caijiajia.loancore.component.config.Configs;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.loancorebatch.context.BatchGlobalContext;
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
 * @author zfl
 * @date 2024/10/31 16:43
 */
@Component
public class TestCompensatePrepareDataProvider extends AbstractRemotePrepareDataProvider<String, String> {


    @Autowired
    private CommonParamUtil commonParamUtil;
    @Autowired
    private Configs configs;

    private static final String FIND_CUT_DAY_DATA = "select bill_no,uid from cls_loantableIndex where bill_no>:minOffset AND bill_no=:billNo limit :selectSize";

    private static final String CLS_LOAN = "cls_loan";

    @Override
    protected QueryKeyResult<String, String> loadKeys(String minOffset, Integer limitSize, String databaseName, String tableIndex, JdbcTemplate jdbcTemplate, Map<String, String> parameters) {
        if (minOffset == null) {
            minOffset = "";
        }
        QueryKeyResult<String, String> queryKeyResult = new QueryKeyResult<>();
        String billNo = BatchGlobalContext.getBillNo();
        List<ImmutablePair<String, String>> clsLoans = findKeysFromClsLoan(minOffset, limitSize, tableIndex, jdbcTemplate, billNo);
        if (CollectionUtils.isEmpty(clsLoans)) {
            return null;
        }

        List<String> strings = clsLoans.stream()
                .map(pair -> pair.getLeft() + StringPool.COMMA + pair.getRight())
                .distinct()
                .collect(Collectors.toList());

        Optional<String> min = clsLoans.stream().map(ImmutablePair::getLeft).max(Comparator.comparing(id -> id));
        minOffset = min.orElseThrow(() -> ExceptionUtils.newArgumentException("获取最大id失败"));
        queryKeyResult.setKeys(strings);
        queryKeyResult.setOffset(minOffset);
        return queryKeyResult;

    }

    protected String getFundDataSql(){
        return FIND_CUT_DAY_DATA;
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
    private List<ImmutablePair<String, String>> findKeysFromClsLoan(String minOffset, Integer limitSize, String tableIndex,
                                                                    JdbcTemplate jdbcTemplate, String billNo) {
        NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(jdbcTemplate);
        MapSqlParameterSource parameters = new MapSqlParameterSource()
                .addValue("minOffset", minOffset)
                .addValue("billNo", billNo)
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


    @Override
    protected List<String> getTableShardingValue(String databaseName) {
        Map<String, List<String>> databaseTableIndexConfig = configs.getDatabaseTableIndexConfig();
        List<String> databaseIndexList = databaseTableIndexConfig.get(databaseName + StringPool.UNDERSCORE + CLS_LOAN);
        ExceptionUtils.checkNotNull(databaseIndexList, "cls_loan databaseIndex is null");
        return databaseIndexList;
    }
}
