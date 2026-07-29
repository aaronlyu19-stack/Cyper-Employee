package cn.caijiajia.lendengine.common.preloan;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PreLendExpireConfigBo {

    // 预借款超时天数
    private Integer preLoanExpireDay = 3;

    // 查询过期预借款创建时间之间的间隔时间：单位小时
    private Integer preLoanCreatedAtIntervalHour = 1;
}
