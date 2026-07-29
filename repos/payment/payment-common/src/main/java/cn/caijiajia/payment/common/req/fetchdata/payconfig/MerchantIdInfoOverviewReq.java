package cn.caijiajia.payment.common.req.fetchdata.payconfig;

import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.ThirdPartyChannel;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author liMingLiang
 * @date 2019/12/17
 */
@Data
public class MerchantIdInfoOverviewReq {

    @NotNull(message = "支付渠道不能为空")
    ThirdPartyChannel thirdPartyChannel;

    List<BizTypeEnum> bizTypeList;
}
