package cn.caijiajia.accountingoperation.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * date 2019/8/22
 * time 下午2:13
 *
 * @author lilongsheng
 */
@AllArgsConstructor
@Getter
public enum RemittanceExcelPendingStatusEnum {
    PREPARED("001", "退汇数据已准备好", "PREPARED"),
    ERROR("002", "退汇数据异常", "ERROR"),
    CANCELED("003", "退汇数据被取消", "CANCELED"),
    SUCCESS("004", "退汇数据处理成功", "SUCCESS"),
    FAILURE("005", "退汇数据处理失败", "FAILURE");
    private String code;
    private String name;
    private String bizName;
}
