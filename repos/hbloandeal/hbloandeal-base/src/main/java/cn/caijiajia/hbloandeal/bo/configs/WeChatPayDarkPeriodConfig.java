package cn.caijiajia.hbloandeal.bo.configs;

import lombok.*;

/**
 * Created by wangyang on 2018/6/21.
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WeChatPayDarkPeriodConfig {

    private String startTime;   //黑暗期开始时间  hh:mm:ss

    private String duration;    //黑暗期持续时间  hh:mm:ss

    private String msg;         //黑暗期提示话术
}
