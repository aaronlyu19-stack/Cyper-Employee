package cn.caijiajia.fundcore.bo.lendcheck;

import cn.caijiajia.fundcore.domain.CreditInfo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 *  @desc  ：放款前置校验上下文
 *  @auth  ：mickey
 *  @date  ：2023/1/4
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LendBeforeCheckContext {


    private CreditInfo creditInfo;


}
