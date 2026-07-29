package cn.caijiajia.loancore.dal.sharding;

import com.google.common.base.Joiner;
import org.apache.shardingsphere.api.sharding.standard.PreciseShardingAlgorithm;
import org.apache.shardingsphere.api.sharding.standard.PreciseShardingValue;

import java.util.Collection;

/**
 * uid 分表算法
 *
 * @author wangtaotao
 */
public class UidShardingTableAlgorithm implements PreciseShardingAlgorithm<String> {

    @Override
    public String doSharding(Collection<String> collection, PreciseShardingValue<String> preciseShardingValue) {
        String value = preciseShardingValue.getValue();
        final int i = (value.hashCode() & 0x7FFFFFFF) % ShardingConfig.TABLE_NUM;
        final String tableName = Joiner.on("_").join(preciseShardingValue.getLogicTableName(), i);
        return collection.stream()
                .filter(s -> s.equals(tableName))
                .findFirst().orElse(null);
    }
}
