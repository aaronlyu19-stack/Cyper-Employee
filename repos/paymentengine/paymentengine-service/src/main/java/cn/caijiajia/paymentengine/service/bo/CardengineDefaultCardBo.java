package cn.caijiajia.paymentengine.service.bo;

import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import lombok.*;

import java.util.Date;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/08/17 10:34
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Deprecated
public class CardengineDefaultCardBo {

    /**
     * cardId
     */
    private String cardId;

    /**
     * 放款方
     */
    private String assetBank;

    /**
     * 系统
     */
    private Function cardChannel;

    /**
     * 业务类型
     */
    private BusinessTypeEnum businessType;

    /**
     * 资金方产品ID
     */
    private String assetProductId;

    private Date updDateTime;

}
