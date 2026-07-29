package cn.caijiajia.loancore.job;

import cn.caijiajia.loancore.component.task.base.ShardingTaskBo;
import cn.caijiajia.loancore.component.task.base.ShardingTaskExecutor;
import cn.caijiajia.loancore.dal.sharding.ShardingConfig;
import cn.caijiajia.loancore.utils.DefaultUtil;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.ShardingContext;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Value;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 通用推台账
 * @author zfl
 * @date 2025/5/22 19:30
 */
@Slf4j
public abstract class BaseSyncStandingBook<DATA> extends JobExecutor {

    @Value("${loan.dal.dsNames}")
    private String dsNames;

    public abstract ShardingTaskExecutor<DATA> getShardingTaskExecutor();

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        try {
            final ShardingTaskBo shardingTaskBo = JSON.parseObject(externalData,ShardingTaskBo.class);
            // 分片信息
            int shardingItem = Optional.ofNullable(shardingContext.getShardingItem()).orElse(0);
            int shardingTotal = Optional.ofNullable(shardingContext.getShardingTotal()).orElse(1);
            int tableNum = ShardingConfig.TABLE_NUM;
            log.info(String.format("分片总数=%s, 当前分片=%s", shardingTotal, shardingItem));
            if(shardingContext.getShardingTotal()>tableNum){
                throw new CjjServerException(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "分片总数不能大于表数");
            }
            if(StringUtils.isEmpty(dsNames)){
                throw new CjjServerException(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "数据源配置不能为空");
            }
            String[] split = dsNames.split(DefaultUtil.COMMA);
            int dsTotalNum = split.length;

            if(tableNum%dsTotalNum !=0){
                throw new CjjServerException(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "表数不能整除数据源数");
            }
            if(dsTotalNum>shardingTotal){
                throw new CjjServerException(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "分片总数不能大于数据源数");
            }
            // ~ 获取数据库连接信息
            Pair<Integer, List<String>> assignment = getAssignment(shardingItem, shardingTotal, dsTotalNum, tableNum);
            ShardingTaskExecutor<DATA> shardingTaskExecutor = getShardingTaskExecutor();
            shardingTaskBo.setTableIndexes(assignment.getRight());
            shardingTaskBo.setDsName(split[assignment.getLeft()]);
            shardingTaskExecutor.execute(shardingTaskBo);
        } catch (Exception e) {
            log.error("发生中断异常", e);
            throw new CjjServerException(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "发生中断异常" + e.getMessage());
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * 获取库和表
     * @param shardingItem 分片下标
     * @param shardingTotal 总分片数
     * @param dsTotalNum 总数据库数
     * @param tableNum 总表数
     * @return 当前pod
     */
    public Pair<Integer, List<String>> getAssignment(int shardingItem, int shardingTotal, int dsTotalNum, int tableNum) {
        // 每个库的基础Pod数
        int k = shardingTotal / dsTotalNum;
        // 前r个库需要多分配1个Pod
        int r = shardingTotal % dsTotalNum;
        // 每个库的表数量
        int x = tableNum / dsTotalNum;

        // Step 1: 确定当前Pod属于哪个库
        int databaseNum;
        if (shardingItem < r * (k + 1)) {
            databaseNum = shardingItem / (k + 1);
        } else {
            int adjustedIdx = shardingItem - r * (k + 1);
            databaseNum = r + adjustedIdx / k;
        }

        // Step 2: 计算该库分配的Pod数量
        int podsInDatabase = (databaseNum < r) ? (k + 1) : k;

        // Step 3: 计算当前Pod在库内的局部索引
        int localIdx;
        if (databaseNum < r) {
            localIdx = shardingItem % (k + 1);
        } else {
            int adjustedIdx = shardingItem - r * (k + 1);
            localIdx = adjustedIdx % k;
        }

        // Step 4: 在该库内分配表
        int base = x / podsInDatabase;
        int remainder = x % podsInDatabase;

        int tableCount = (localIdx < remainder) ? (base + 1) : base;
        int start = (localIdx * base + Math.min(localIdx, remainder)) + databaseNum*x;
        int end = start + tableCount;

        // 生成表索引列表
        List<String> tableIndices = new ArrayList<>(tableCount);
        for (int i = start; i < end; i++) {
            tableIndices.add(String.valueOf(i));
        }
        return Pair.of(databaseNum,tableIndices);
    }
}
