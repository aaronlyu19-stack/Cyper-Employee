package cn.caijiajia.repayfront.configuration.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 线上还款检查访问即时标签的灰度配置
 *
 * @author baizhaojun
 * @version 1.0.0
 * @date 2021/8/19
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UseFeatureHubOnlineCheckGrayConfig {
    // 线上还款检查启用即时标签获取
    private boolean enabled;

    // uid前缀列表，为空表示适用于全部uid
    private List<String> uidPrefixList;

    // 资方列表，为空表示适用于全部资方
    private List<String> bankList;
}
