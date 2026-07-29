package cn.caijiajia.fundcore.bo.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description card系统返回的更新后的还款卡核心信息
 * @Author zhuangyusong
 * @Date 2020/2/22 1:10 上午
 **/

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayCardBo {
    /**
     * 证件号码，身份证
     */
    private String certNo;

    /**
     * 账号号码
     */
    private String accountNo;

    /**
     * 账号预留手机号
     */
    private  String accountPhone;

    /**
     * 账号所有人姓名
     */
    private  String accountName;

}
