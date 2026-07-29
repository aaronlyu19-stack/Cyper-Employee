package cn.caijiajia.fundcore.bo.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description 更新还款卡信息请求参数
 * @Author zhuangyusong
 * @Date 2020/2/19 6:33 下午
 **/

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpadateRepayCardBo {

    /**
     * 外部订单号 标识唯一一笔业务，数禾随机生成
     */
    private String outerOrderId;

    /**
     * 合作方借据号  （数禾这边的订单号）
     */
    private String outerLoanId;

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
