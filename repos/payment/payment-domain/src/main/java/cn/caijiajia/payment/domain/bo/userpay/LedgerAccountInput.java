package cn.caijiajia.payment.domain.bo.userpay;

import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.req.MulShareInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LedgerAccountInput {

    /**
     * 代收交易流水号
     */
    private String userPayBizSerial;

    /**
     * 渠道编码
     */
    private ThirdPartyChannel userPayChannel;

    /**
     * 含有业务场景的渠道编码
     */
    private ThirdPartyChannel userPayRealChannel;

    /**
     * 渠道分账信息
     */
    private List<MulShareInfo> shareInfoList;

    /**
     * 主体类型
     */
    private EntityTypeEnum entityTypeEnum;

}
