package cn.caijiajia.loancore.sharding;

import org.apache.shardingsphere.api.sharding.standard.PreciseShardingAlgorithm;
import org.apache.shardingsphere.api.sharding.standard.PreciseShardingValue;

import java.util.Collection;

/**
 * uid 分库算法
 *
 * @author wangtaotao
 */
public class UidShardingDatabaseAlgorithm implements PreciseShardingAlgorithm<String> {


    @Override
    public String doSharding(Collection<String> collection, PreciseShardingValue<String> preciseShardingValue) {
        String value = preciseShardingValue.getValue();
        final int i = (value.hashCode() & 0x7FFFFFFF) % ShardingConfig.TABLE_NUM;
        final int databaseIndex = i / (ShardingConfig.TABLE_NUM / collection.size());
        if(databaseIndex == 1){
            return "ds_1";
        }else{
            return "ds_0";
        }
//        return Lists.newArrayList(collection).get(databaseIndex);
    }
}
