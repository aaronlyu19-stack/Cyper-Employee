package cn.caijiajia.loancore.component.task.base;

import cn.caijiajia.loancore.config.DalJdbcTemplateConfig;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.utils.DefaultUtil;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.util.List;
import java.util.function.Supplier;

@Slf4j
public abstract class ShardingTaskExecutor<DATA> {
    @Autowired
    private DalJdbcTemplateConfig dalJdbcTemplateConfig;

    public void execute(ShardingTaskBo shardingTaskBo) {
        JdbcTemplate jdbcTemplate = dalJdbcTemplateConfig.jdbcTemplateMap().get(shardingTaskBo.getDsName());
        ExceptionUtils.checkArgument(jdbcTemplate != null, shardingTaskBo.getDsName() + " not found.");
        for (String tableIndex : shardingTaskBo.getTableIndexes()) {
            executeSingleTable(jdbcTemplate, tableIndex, shardingTaskBo);
        }
    }

    protected DATA preMax(List<DATA> preData) {
        return CollectionUtils.isNotEmpty(preData) ? preData.get(preData.size() - 1) : null;
    }

    protected abstract String buildFetchSql(ShardingTaskFetchBo<DATA> fetchBo);

    protected abstract String buildUpdateSql(ShardingTaskUpdateBo<DATA> updateBo);

    protected abstract RowMapper<DATA> rowMapper();

    protected abstract boolean process(List<DATA> dataList);

    protected boolean processItem(DATA item) {
        return true;
    }

    private void executeSingleTable(JdbcTemplate jdbcTemplate,
                                    String tableIndex,
                                    ShardingTaskBo shardingTaskBo) {
        List<DATA> preData = Lists.newArrayList();
        do {

            preData = jdbcTemplate.query(buildFetchSql(new ShardingTaskFetchBo<DATA>()
                    .setPreMax(preMax(preData))
                    .setTableIndex(tableIndex)
                    .setLimitSize(shardingTaskBo.getLimitSize())), rowMapper());
            if (CollectionUtils.isEmpty(preData)) {
                break;
            }
            //批量处理 批量更新
            if (shardingTaskBo.isBatchProcess()) {
                batchProcess(jdbcTemplate, tableIndex, preData);
            } else {
                singleProcess(jdbcTemplate, tableIndex, preData);
            }
        } while (CollectionUtils.isNotEmpty(preData));
    }


    private void batchProcess(JdbcTemplate jdbcTemplate, String tableIndex, List<DATA> dataList) {
        boolean result = exceptionFalse(() -> process(dataList));
        //事物？
        jdbcTemplate.batchUpdate(dataList.stream().map(it -> buildUpdateSql(new ShardingTaskUpdateBo<DATA>()
                .setItem(it).setTableIndex(tableIndex).setSuccess(result))).toArray(String[]::new));
    }

    private void singleProcess(JdbcTemplate jdbcTemplate, String tableIndex, List<DATA> dataList) {
        for (DATA item : dataList) {
            boolean result = exceptionFalse(() -> processItem(item));
            jdbcTemplate.update(buildUpdateSql(new ShardingTaskUpdateBo<DATA>()
                    .setItem(item).setTableIndex(tableIndex).setSuccess(result)));
        }
    }

    protected boolean exception2False() {
        return true;
    }

    private boolean exceptionFalse(Supplier<Boolean> supplier) {
        if (exception2False()) {
            try {
                return supplier.get();
            } catch (Exception ex) {
                log.error("executeSingleTable error.", ex);
                return false;
            }
        }
        return supplier.get();
    }

    /**
     * 获取表尾缀
     *
     * @param tableIndex 表编号
     * @return 表后缀
     */
    protected String getTableSuffix(String tableIndex) {
        return StringUtils.isBlank(tableIndex) ? DefaultUtil.EMPTY : DefaultUtil.UNDERLINE + tableIndex;
    }
}
