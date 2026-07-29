package cn.caijiajia.hbloandeal.common.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 协议信息
 *
 * @author hh～～
 * @date 2022/7/7 3:54 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class HugeLoanUrlNewConfig {

    // 魔方标签
    private String magicLabel;

    // 跳转链接
    private String jumpUrl;

    // 特征标签
    private String featureHubLabel;

    // 类型 magic/featureHub
    private String type;

    // 针对特征标签的结果 true/false
    private String resultBoolean;
}
