package cn.caijiajia.loancore;

import cn.caijiajia.loancore.springbatch.config.SpringBatchConfig;
import cn.caijiajia.loancore.springbatch.config.SpringBatchConfigBo;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;

@Configuration
@EnableTransactionManagement
public class TestSpringBatchConfig extends SpringBatchConfig {


    public TestSpringBatchConfig(@Qualifier("shardingDataSource1") DataSource shardingDataSource1,
                                 PlatformTransactionManager platformTransactionManager) {
        super(new SpringBatchConfigBo()
                .setTablePrefix("BATCH_")
                .setIsolationLevelForCreate("ISOLATION_SERIALIZABLE")
                .setDataSource(shardingDataSource1)
                .setTransactionManager(platformTransactionManager));
    }

    // ~ 多数据源时，定义待读取数据的数据源
    @Bean(name = "ds1JdbcTemplate")
    public JdbcTemplate ds1JdbcTemplate(@Qualifier("ds_1") DataSource ds_1) {
        return new JdbcTemplate(ds_1);
    }

    @Bean(name = "ds0JdbcTemplate")
    public JdbcTemplate ds2JdbcTemplate(@Qualifier("ds_0") DataSource ds_0) {
        return new JdbcTemplate(ds_0);
    }


}
