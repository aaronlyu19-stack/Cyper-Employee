package cn.caijiajia.fundcore.bo.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * esign请求报文
 *
 * @Author wangjingyuan
 * @Date 2019-06-19 19:29
 * @Version 1.0
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EsignMsg {

    /**
     * 借款人uid，必传
     */
    private String borrowerUid;
    /**
     * 出借人uid，没有可不传
     */
    private String lenderUid;

    /**
     * 业务编号，必传
     */
    private String bizSerial;

    /**
     * 协议模板
     */
    private String templateCode;

    /**
     * 会否补协议默认：false正常生成协议，true补协议
     */
    private String repair;

    /**
     * 协议所需参数
     */
    private Map<String, Object> param;

    /**
     * 传值APPLY_STEP，根据uid生成的协议就能在App上的个人信息授权协议页面看到
     */
    private String useStep;

    /**
     * 断直连模式，INDEPENDENT(独立担保) UNION(联合担保) UNSECURED（无担保）
     */
    private String guaranteeModel;

    /**
     * 根据指定的版本生成协议
     */
    private String newCreationFlag;

}
