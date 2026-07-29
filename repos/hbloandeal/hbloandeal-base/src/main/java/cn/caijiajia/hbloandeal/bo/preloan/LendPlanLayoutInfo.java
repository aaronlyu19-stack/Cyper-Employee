package cn.caijiajia.hbloandeal.bo.preloan;

import cn.caijiajia.hbloandeal.bo.layout.LendLayoutComponent;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 预借款流程信息
 *
 * @author gyk
 * @date 2022/8/25 5:24 PM
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LendPlanLayoutInfo {

    //数据源
    private LendPlanDataSource lendPlanDataSource;

    //本次流程需要处理的组件(仅供每个loop子流程使用)
    private LendLayoutComponent executeComponent;

    // 当前组件处理起始时间
    private Long executeStartTime;

    //组件列表(初始化)
    private List<LendLayoutComponent> initComponentList;

    //组件列表(拍平后轮询使用)
    private List<LendLayoutComponent> lendLayoutComponentList;

    //组件列表（组装后对客页面）
    private List<LendLayoutComponent> resultComponentList;
}
