package cn.caijiajia.hbloandeal.bo.repay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * api渠道相关信息配置
 *
 * @author weiguangshuai
 * @date 2023/7/10
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ApiInfoBo {
    //渠道名称
    private String channelName;

    //渠道icon
    private String channelIcon;

    //描述
    private String describe;
}
