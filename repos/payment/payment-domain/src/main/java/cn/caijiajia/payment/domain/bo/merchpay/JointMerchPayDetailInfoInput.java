package cn.caijiajia.payment.domain.bo.merchpay;

import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.req.JointMerchPayConfigInfo;
import cn.caijiajia.payment.common.req.JointMerchPayDetail;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 联合代付交易明细信息
 */
@Setter
@Getter
public class JointMerchPayDetailInfoInput {

    /**
     * trans_log 中 transSerial 信息
     */
    private String transSerial;

    /**
     * 主体
     */
    private EntityTypeEnum entityTypeEnum;

    /**
     * 多方联合代付，多方代付金额明细，联合代场景下必填
     */
    private List<JointMerchPayDetail> jointMerchPayDetailList;

    /**
     * 联合付款付款方商户号配置信息
     */
    private List<JointMerchPayConfigInfo> jointMerchPayConfigInfoList;

}
