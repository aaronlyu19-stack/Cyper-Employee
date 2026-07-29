package cn.caijiajia.hbloandeal.bo;

import lombok.*;

/**
 * 重转轻配置对象
 * @author gyk
 */

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HeavyToLightConfigBo {

    private String lendConvertToastMessage;

}
