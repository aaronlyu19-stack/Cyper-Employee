package cn.caijiajia.hbloandeal.bo.preloan;

import lombok.*;

/**
 * 预借款业务类型信息
 *
 * @author gyk
 * @date 2022/8/29 4:09 PM
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendPlanBizTypeBo {

    //业务类型
    private String bizType;

    //进件卡类型
    private String cardType;
}
