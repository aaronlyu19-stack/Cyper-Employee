package cn.caijiajia.payment.domain.bo.account;

import cn.caijiajia.payment.common.configuration.entity.AccountDataSyncConfig;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class GetDataSourceInfoOutput {
    /**
     * 数据源配置
     */
    private AccountDataSyncConfig.DataSourceConfig dataSourceConfig;

}
