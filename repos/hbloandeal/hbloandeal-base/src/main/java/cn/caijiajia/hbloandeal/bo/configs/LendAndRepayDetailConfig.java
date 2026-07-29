package cn.caijiajia.hbloandeal.bo.configs;

import cn.caijiajia.hbloandeal.common.bo.repay.DeductRule;
import cn.caijiajia.hbloandeal.common.resp.LendRepayDetailResp;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.Map;

/**
 * 功能描述：借还详情配置
 *
 * @author liuhao
 * @email liuhao@lattebank.com
 * @date 2021/5/19 5:47 下午
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendAndRepayDetailConfig {

    /**
     * 概览配置
     */
    private IconText iconText;

    /**
     * 协议地址
     */
    private LendRepayDetailResp.OrderExtItem contactLink;

    /**
     * 减免信息
     */
    private Map<String, DeductRule> deductInfo;

    /**
     * 息费相关
     */
    private Map<String, Date> feeText;


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class IconText {

        /**
         * icon底部话术配置
         */
        private Map<String, String> iconBottomText;

        /**
         * icon头部话术配置
         */
        private Map<String, String> iconTopText;
    }


}
