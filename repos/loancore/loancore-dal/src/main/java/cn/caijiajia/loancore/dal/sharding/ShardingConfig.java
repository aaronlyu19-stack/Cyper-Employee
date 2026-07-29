package cn.caijiajia.loancore.dal.sharding;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2024/9/3.
 */
@Component
public class ShardingConfig {

    public static int TABLE_NUM = 32;

    @Value("${loan_Sharding_table_num:32}")
    public void setTableNum(Integer tableNum) {
        ShardingConfig.TABLE_NUM = tableNum;
    }
}
