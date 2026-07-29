package cn.caijiajia.hbloandeal.bo.configs;

import lombok.*;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.bo.configs
 * @date:2020/7/20
 **/
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserOccupationBo {
    private String occupationCode;
    private String occupationDesc;
}
