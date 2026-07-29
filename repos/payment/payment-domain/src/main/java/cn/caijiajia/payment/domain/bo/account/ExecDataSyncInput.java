package cn.caijiajia.payment.domain.bo.account;

import cn.caijiajia.payment.common.configuration.entity.AccountDataSyncConfig;
import cn.caijiajia.payment.domain.dto.account.AccountInfoDo;
import cn.caijiajia.payment.domain.dto.account.TaskDo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ExecDataSyncInput {

    /**
     * 任务信息
     */
    private TaskDo taskDo;

    /**
     * 账户信息
     */
    private AccountInfoDo accountInfoDo;

    /**
     * 数据源配置
     */
    private AccountDataSyncConfig.DataSourceConfig dataSourceConfig;
    /**
     * 业务日期
     */
    private Date bizDate;
    /**
     * 当前页码
     */
    private int currentPage;
    /**
     * 每页大小
     */
    private int pageSize;

}
