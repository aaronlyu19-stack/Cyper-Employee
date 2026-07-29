package cn.caijiajia.fundcore.bo.contract;

import cn.caijiajia.fundcore.bo.common.LprQueryResult;
import lombok.*;

/**
 * @desc ：标准流程参数-协议流程
 * @auth ：majc
 * @date ：2024/11/13
 **/
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StandFlowContractElementBo {


    /**
     * 资方授信协议号
     */
    private String bankCreditContractNo;
    /**
     * lpr查询结果
     */
    private LprQueryResult lprQueryResult;


}
