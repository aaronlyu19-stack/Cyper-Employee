package cn.caijiajia.customercenter.base.algorithm;


import lombok.extern.slf4j.Slf4j;
import org.apache.shardingsphere.api.sharding.standard.PreciseShardingAlgorithm;
import org.apache.shardingsphere.api.sharding.standard.PreciseShardingValue;

import java.util.Collection;

/**
 * 根据uid分表的算法
 *
 * @author 黄士民
 * @date 2024/6/26 14:05
 */
@Slf4j
public class UidPreciseShardingAlgorithm implements PreciseShardingAlgorithm<String> {

    @Override
    public String doSharding(Collection<String> collection, PreciseShardingValue<String> preciseShardingValue) {
        String value = preciseShardingValue.getValue();
        return preciseShardingValue.getLogicTableName() + "_" + getIndex(collection.size(), value);
    }

    public int getIndex(int length, String value) {
        int h;
        if (value == null) {
            return 0;
        } else {
            h = value.hashCode();
            int hash = h ^ (h >>> 16);
            return (length - 1) & hash;
        }
    }

}

