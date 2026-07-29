package cn.caijiajia.hbloandeal.lend.layout;

import cn.caijiajia.event.common.BFFEventDto;
import lombok.*;

import java.util.List;

/**
 * 借款页面布局数据
 *
 * @author gyk
 * @date 2024/9/19 3:19 PM
 */
@Builder
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class PageLayoutLendInfo {

    // 页面组件列表
    private List<LendLayoutComponent> lendLayoutComponentList;

    // 三代埋点下发规则
    private List<BFFEventDto> events;

    // 页面布局编码
    private String layoutCode;

    // 页面布局版本
    private Integer layoutVersion;
}
