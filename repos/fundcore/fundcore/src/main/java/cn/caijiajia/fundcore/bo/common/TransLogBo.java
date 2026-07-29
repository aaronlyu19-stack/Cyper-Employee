package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.enums.TransType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 交易流水Bo 类
 * @author huanghonggui
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TransLogBo {
    /**
     * uid
     */
    private String uid;

    /**
     * bizSerial流水号
     */
    private String bizSerial;

    /**
     * result
     */
    private CreditAccessResult result;

    /**
     * transType 交易类型
     */
    private TransType transType;

    /**
     * subTransType 子类型
     */
    private TransType subTransType;



}
