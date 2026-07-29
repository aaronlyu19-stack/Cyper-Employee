package cn.caijiajia.payment.service.synctransresult.bo;

import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * @author GengZhuozhuo
 * @date 2020-02-26
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SyncTransResultReq {

    /**
     * 开始删除的最小id
     */
    private Long beginId;

    @NotNull(message = "transType 交易类型不能为空")
    private TransType transType;

    /**
     * 每次同步的记录数
     */
    @NotNull(message = "limit 每次迁移记录不能为空")
    private Integer limit = 2000;

    /**
     * 支付渠道
     */
    private ThirdPartyChannel thirdPartyChannel;

}
