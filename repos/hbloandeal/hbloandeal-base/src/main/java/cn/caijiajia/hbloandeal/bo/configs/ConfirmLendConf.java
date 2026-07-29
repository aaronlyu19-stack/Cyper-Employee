package cn.caijiajia.hbloandeal.bo.configs;

import lombok.Getter;
import lombok.Setter;

/**
 * @Author: zhaoyakun
 * @CreateTime: 2019-07-31 15:54
 * @Description:
 */
@Setter
@Getter
public class ConfirmLendConf {

    /**
     * 借款结果标题
     */
    private String title;

    /**
     * 借款结果话术描述
     */
    private String describe;

    /**
     * 全部借出结果话术描述
     */
    private String allLoanDescribe;

    /**
     * 放款机构
     */
    private String bankMsg;
}
