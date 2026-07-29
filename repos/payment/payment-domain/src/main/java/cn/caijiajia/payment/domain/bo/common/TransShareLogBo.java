package cn.caijiajia.payment.domain.bo.common;

import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ReconResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.req.MulShareInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;
import java.util.List;

/**
 * trans share log bo
 *
 * @date 2021-09-24 17:53
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransShareLogBo {

    /**
     * 主商户号
     */
    private String memberId;

    /**
     * trans_log.merchDate
     */
    private Date merchDate;

    /**
     * 代扣交易流水号
     * trans_log.merchSerial
     */
    private String merchSerial;

    /**
     * 分账金额及对应分账商户号
     */
    List<MulShareInfo> mulShareInfoList;

    /**
     * 分账状态
     */
    private TransResultStatus shareStatus;

    /**
     * 分账对账状态
     */
    private ReconResultStatus shareReconStatus;

    /**
     * trans_log.thirdPartyChannel
     */
    private ThirdPartyChannel thirdPartyChannel;

    /**
     * trans_log.realChannel
     */
    private ThirdPartyChannel realChannel;

    /**
     * trans_log.transSerial
     */
    private String transSerial;

    private String uid;

    private String bizCode;

    /**
     * 交易类型
     */
    private TransType transType;

    /**
     * 主体类型
     */
    private EntityTypeEnum entityTypeEnum;

    public void transLogInfo2TransShareLogBo(TransLogInfo transLogInfo) {
        setBizCode(transLogInfo.getBizCode());
        setMemberId(transLogInfo.getMerchId());
        setMerchDate(transLogInfo.getMerchDate());
        setMerchSerial(transLogInfo.getMerchSerial());
        setRealChannel(transLogInfo.getRealChannel());
        setShareStatus(transLogInfo.getResult());
        setTransSerial(transLogInfo.getTransSerial());
        setUid(transLogInfo.getUid());
    }

    public void transLogInfo2TransShareLogBo(TransLogInfo transLogInfo, String shareMerchSerial) {
        setBizCode(transLogInfo.getBizCode());
        setMemberId(transLogInfo.getMerchId());
        setMerchDate(transLogInfo.getMerchDate());
        setMerchSerial(shareMerchSerial);
        setRealChannel(transLogInfo.getRealChannel());
        setShareStatus(transLogInfo.getResult());
        setTransSerial(transLogInfo.getTransSerial());
        setUid(transLogInfo.getUid());
    }

}
