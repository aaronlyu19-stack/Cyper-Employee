package cn.caijiajia.payment.domain.bo.common.event;

import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.req.MulShareInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * user pay 结果同步 event 参数
 *
 * @date 2021-09-22 10:55
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPaySDKResultEventInput {

    /**
     * payment_trans.orderNo
     */
    @NotBlank(message = "orderNo")
    private String orderNo;

    @NotBlank(message = "bizSerial")
    private String bizSerial;

    private ThirdPartyChannel thirdPartyChannel;

    private ThirdPartyChannel realChannel;

    /**
     * event 执行时间，延迟多长
     */
    private Integer nextHandleTimeDelayTime = 0;

    /**
     * 分账信息
     */
    private List<MulShareInfo> mulShareInfoList;

    /**
     * 实体类型
     */
    private EntityTypeEnum entityType;

}
