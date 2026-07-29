package cn.caijiajia.hbloandeal.repay.bo;

import cn.caijiajia.hbloandeal.repay.resp.MyPagePendingRepayV3Resp;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 还款6.1 待还页页面配置对象
 *
 * @author 陈烨婷
 * @date 2024/1/29 10:54 上午
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PendingRepayPageBo {

    /**
     * 无待还时的按钮信息
     */
    private Map<String, NotHavePendingButtonBo> notHavePendingButtonBo;

    /**
     * 无待还时的提示信息
     */
    private Map<String, String> notHavePendingMsg;

    /**
     * 待还页头部展示信息 公告栏
     */
    private Map<String, String> headTips;

    /**
     * 头部卡片信息
     */
    private TopCardInfo topCardInfo;

    /**
     * 待还列表页相关文案配置
     */
    private PendingRepayBillInfo pendingRepayBillInfo;


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PendingRepayBillInfo {
        /**
         * 逾期天数文案
         */
        private String exceedDaysTag;

        /**
         * 还享花应还金额描述
         */
        private String currentEnjoyPayBillRepayInfo;

        /**
         * 订单制应还金额描述
         */
        private String currentPayBillRepayInfo;

        /**
         * 灵活还款标签
         */
        private String freeRepayTagDesc;

        /**
         * 借款标题配置 根据businesstype
         */
        private Map<String, String> billTitle;

        /**
         * 还享花账单log
         */
        public String enjoyPayBillLogo;

        /**
         * 还款金额
         */
        private String repayAmtStr;

        /**
         * 已还金额说明
         */
        private String hadRepayAmtExplain;


    }


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class NotHavePendingButtonBo {
        /**
         * 按钮描述
         */
        private String text;

        /**
         * 按钮跳转路径
         */
        private String url;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TopCardInfo {
        /**
         * 批扣提示
         */
        private String deductTips;
        /**
         * 总待还笔数展示字符串
         */
        private String pendingRepayCntStr;
        /**
         * 总待还金额展示字符串
         */
        private String pendingRepayTotalAmtStr;
        /**
         * 查询失败提示
         */
        private String queryFailTips;
        /**
         * 查询失败说明
         */
        private String queryFailExplain;
    }
}
