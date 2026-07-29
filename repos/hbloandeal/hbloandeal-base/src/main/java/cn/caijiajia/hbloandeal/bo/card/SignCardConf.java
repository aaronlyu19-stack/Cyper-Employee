package cn.caijiajia.hbloandeal.bo.card;

import cn.caijiajia.productbase.common.constant.VCodeChannelEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author: Panyuanyuan
 * @Date: Created in 上午10:32 2018/4/16
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SignCardConf {

    /** 借款环节支持的VCode渠道 */
    private List<VCodeChannel> loanScene;

    /** 还款环节支持的VCode渠道 */
    private List<VCodeChannel> repayScene;

    /** 绑卡环节支持的VCode渠道 */
    private List<VCodeChannel> bindCardScene;

    /** 设置默认卡支持的VCode渠道 */
    private List<VCodeChannel> setDefaultCard;

    /** 只需要轻资产验证的银行列表 */
    private List<String> onlyAssetLiteValidBanks;

    @Data
    public static class VCodeChannel {

        /** 验证码渠道 */
        private VCodeChannelEnum channel;

        /** 渠道实现的Service */
        private String serviceChannel;

        /** 支持的银行列表 */
        private List<String> supportBanks;

        /** 支持的储蓄卡银行列表 */
        private List<String> supportDebitBanks;

        /** 是否开启银行或者assetId过滤:supportBanks是否生效*/
        private Boolean startFilter;
    }
}

