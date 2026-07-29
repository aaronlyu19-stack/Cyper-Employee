package cn.caijiajia.lendengine.producer.bo;

import cn.caijiajia.lendengine.common.base.BaseLendengineMsg;
import cn.caijiajia.lendengine.constant.RepayChannelEnum;
import cn.caijiajia.lendengine.constant.TransStatusType;
import cn.caijiajia.lendengine.constant.TransType;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.loanutil.enums.DeductTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Created by qmac on 17/10/12.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TransLogMsg extends BaseLendengineMsg {

    private String transLogId;

    private String uid;

    private String orderNo;

    private TransType transType;

    private RepayChannelEnum repayChannel;

    private BusinessTypeEnum businessType;

    private DeductTypeEnum deductType;

    private String cardBankName;

    private String cardNo;

    private TransStatusType transStatusType;

    private Integer amount;

    private Integer successAmount;

    private String incomeSerial;

    private String lendType;
    /**
     * eg:BT201710110000131200
     */
    private String planNo;

    /**
     * 白条借款才有
     */
    private String orderDes;

    //是否拆分（人工扣款子transLog消息为true）
    private boolean isSplit;

    private String parentTransLogId;

    private String detailUrl;

    private String bank;

    private Map<String, Object> extField;

}
