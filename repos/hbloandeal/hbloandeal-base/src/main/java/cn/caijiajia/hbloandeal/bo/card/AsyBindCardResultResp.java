package cn.caijiajia.hbloandeal.bo.card;

import lombok.*;

/**
 * 异步绑卡结果查询返回
 *
 * @author gyk
 * @date 2022/5/20 7:20 PM
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AsyBindCardResultResp {

    //结果返回状态:SUCCESS,PROCESS
    private String resultStatus;

}
