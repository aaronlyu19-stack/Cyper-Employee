package cn.caijiajia.hbloandeal.common.bo.repay;

import lombok.*;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.common.bo.repay
 * @date:2020/12/3
 **/
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayResultButton {

    private String text;

    private String tip;

    private String url;

    private Boolean light;
    /**
     * 按钮上方话术
     */
    private String description;
}
