package cn.caijiajia.payment.domain.bo.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * trans_log 在service层内部流转
 *
 * @date 2021-09-15 16:53
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TransLogBo {

    private String bizSerial;

    private String transSerial;

    private String transType;

    private String uid;

    private String name;

    private String certificateType;

    private String certificateNo;

    private String cardType;

    private String cardNo;

    private String bankInfo;

    private Integer amount;

    private String bizCode;

    private String thirdPartyChannel;

    private String merchId;

    private Date merchDate;

    private String merchSerial;

    private Date thirdPartyDate;

    private String thirdPartySerial;

    private String thirdPartyResult;

    private String result;

    private Integer hbCode;

    private Integer code;

    private String message;

    private String mappingMessage;

    private String extend;

    private BigDecimal fee;

    private Date thirdPartyPayTime;

    private String transactionChannelSource;

    private Date finishAt;

    private String orderNo;

    private String realChannel;

    private BigDecimal realChannelCost;

}
