package cn.caijiajia.hbloandeal.bo.configs;

import lombok.*;

import java.util.List;


/**
 * 借款5.0配置
 *
 * @author 郭永康
 * @date 2024-10-09 19:43
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendV5GrayConfig {

    // 总开关
    private boolean graySwitch = false;

    // 页面链接
    private String mPassUrl = "huanbei://borrowV5MPaaS";

}
