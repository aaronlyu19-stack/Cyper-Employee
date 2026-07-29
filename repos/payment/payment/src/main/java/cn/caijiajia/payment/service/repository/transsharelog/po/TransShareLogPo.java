package cn.caijiajia.payment.service.repository.transsharelog.po;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.enums.ReconResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author liMingLiang
 * @date 2019/10/14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransShareLogPo {

    private String uid;

    private String memberId;

    private String transSerial;

    private PayChannelEnum thirdPartyChannel;

    private ThirdPartyChannel realChannel;

    private String bizCode;

    private Date merchDate;

    private String merchSerial;

    private String shareMemberId;

    private Integer shareAmount;

    private TransResultStatus shareStatus;

    private ReconResultStatus shareReconStatus;
}
