package cn.caijiajia.hbloandeal.repay.msg;

import lombok.*;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.repay.msg
 * @date:2020/12/3
 **/
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayV2ResultMsg {

    private String uid;

    private String status;
}
