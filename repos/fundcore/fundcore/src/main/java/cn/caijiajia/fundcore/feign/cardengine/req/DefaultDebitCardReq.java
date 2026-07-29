package cn.caijiajia.fundcore.feign.cardengine.req;

import cn.caijiajia.cardengine.common.constant.BizTypeCode;
import cn.caijiajia.cardengine.common.constant.SystemNoCode;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @author GengZhuozhuo
 * @date 2019-11-04
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DefaultDebitCardReq {

    // 系统号
    private SystemNoCode systemNo;

    // 业务类型
    private BizTypeCode bizType;

    // 资金方
    private BankEnum assetBank;

    // 放款产品ID
    private String assetProductId;

    private String uid;

    // 请求来源
    private String requestSource;
}
