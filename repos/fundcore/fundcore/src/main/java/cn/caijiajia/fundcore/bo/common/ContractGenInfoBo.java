package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.bankgateway.common.form.LendForm;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * 生成合同所需的请求参数
 *
 * @Author wangjingyuan
 * @Date 2019-04-26 13:56
 * @Version 1.0
 **/
@Getter
@Setter
@Builder
public class ContractGenInfoBo {

    /**
     * 放款信息
     */
    private LendForm lendForm;

    /**
     * 合同类型
     */
    private String contractType;
}
