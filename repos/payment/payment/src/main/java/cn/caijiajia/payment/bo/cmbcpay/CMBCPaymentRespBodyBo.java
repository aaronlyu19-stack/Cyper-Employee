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
@XStreamAlias("NTWAUEBPZ")
public class CMBCPaymentRespBodyBo {

    /**
     * 流水号
     */
    @XStreamAlias("SQRNBR")
    private String serialNo;

    /**
     * 流程实例号
     */
    @XStreamAlias("REQNBR")
    private String processNo;

    /**
     * 请求状态
     */
    @XStreamAlias("REQSTS")
    private String reqStatus;

    /**
     * 待处理操作序列
     */
    @XStreamAlias("OPRSQN")
    private String  waitForHandleSequence;

    /**
     * 操作别名
     */
    @XStreamAlias("OPRALS")
    private String operationAlias;

    /**
     * 业务处理结果
     */
    @XStreamAlias("RTNFLG")
    private String returnFlasg;

    /**
     * 错误代码
     */
    @XStreamAlias("ERRCOD")
    private String errorCode;

    /**
     * 错误代码
     */
    @XStreamAlias("ERRTXT")
    private String errorTxt;
}
