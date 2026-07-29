package cn.caijiajia.payment.bo.cmbcpay;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@XStreamAlias("INFO")
public class CMBCRespInfoBo {

    /**
     * 报文格式 2 xml格式
     */
    @XStreamAlias("DATTYP")
    private int dataType;

    /**
     * errorMsg
     */
    @XStreamAlias("ERRMSG")
    private String errorMsg;

    /**
     * funName
     */
    @XStreamAlias("FUNNAM")
    private String funName;

    /**
     * 前置机登录名
     */
    @XStreamAlias("LGNNAM")
    private String loginName;

    /**
     * 返回code
     */
    @XStreamAlias("RETCOD")
    private int returnCode;
}
