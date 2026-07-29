package cn.caijiajia.channelcoreapi.api.handler.bean.riskaccount;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseResp;
import cn.caijiajia.channelcoreapi.constants.riskaccount.AccountAdjustStatus;
import cn.caijiajia.channelcoreapi.domain.pricing.FeeRateInfo;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 渠道额度调价结果查询响应
 *
 * @author wangtaotao
 * @date 2025/10/01 16:37
 */
@Getter
@Setter
@Accessors(chain = true)
public class AccountAdjustQueryResp extends BaseResp {


    private static final long serialVersionUID = -7051856717173792486L;
    /**
     * 渠道额度调价申请流水号
     */
    private String adjustSerial;
    /**
     * 渠道额度调价明细列表
     */
    private List<AccountAdjustDetail> accountAdjustDetailList;

    /**
     * 渠道额度调价明细
     */
    @Getter
    @Setter
    public static class AccountAdjustDetail {
        /**
         * 响应码
         */
        private Integer code = 200;
        /**
         * 响应信息
         */
        private String msg;
        /**
         * 渠道授信流水号
         */
        private String channelCreditSerial;
        /**
         * 渠道账户号
         */
        private String channelAccountId;
        /**
         * 账户调整状态
         */
        private AccountAdjustStatus adjustStatus;
        /**
         * 授信总额度
         */
        private Integer creditLimit;
        /**
         * 支持费率列表
         */
        private List<FeeRateInfo> feeRateInfoList;
    }


}
