package cn.caijiajia.fundcore.bo.creditlimit;

import cn.caijiajia.fundcore.domain.CreditInfo;
import lombok.*;
import org.apache.commons.lang3.tuple.Pair;

/**
 *  @desc  ：授信额度上线文 m 为必传参数 p 为初始准备数据 o 为过程中输出的数据
 *  @auth  ：mickey
 *  @date  ：2022/11/28
 **/
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreditLimitAccountantContext {

    private String mUid;

    private String mBank;

    private String assetId;

    private CreditInfo pCreditInfo;

    private Pair<Integer, Integer> oLimit2AvailableLimit;

    private Object extendParam;


}
