package cn.caijiajia.loancore.springbatch.sharding;

import org.apache.shardingsphere.api.sharding.standard.PreciseShardingAlgorithm;
import org.apache.shardingsphere.api.sharding.standard.PreciseShardingValue;

import java.util.Collection;

/**
 * uid 分库算法
 *
 * @author wangtaotao
 */
public class DefaultShardingDatabaseAlgorithm implements PreciseShardingAlgorithm<String> {


    @Override
    public String doSharding(Collection<String> collection, PreciseShardingValue<String> preciseShardingValue) {
        return preciseShardingValue.getValue();
    }
}
