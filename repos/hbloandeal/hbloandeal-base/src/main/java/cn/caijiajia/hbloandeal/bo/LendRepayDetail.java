package cn.caijiajia.hbloandeal.bo;

import cn.caijiajia.hbloandeal.common.bo.repay.EarlySettleInfo;
import cn.caijiajia.loanproduct.common.Resp.StagePlanDetailResp;
import cn.caijiajia.tradecommon.tradebase.bo.ButtonInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 借还详情v3响应对象
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendRepayDetail {

    /** orderId */
    private String orderId;

//    /** 订单状态 */
//    private String orderStatus;

    /** 订单状态展示 */
    private String orderStatusDesc;

    /** 订单总期数 */
    private Integer stageTotal;

    /** 已还期数 */
    private Integer repaidStage;        //待确认原接口repaidList处理成null

    /** 订单编号 、放款机构、受让机构... 富文本数据 */
    private List<OrderExtItem> orderExtList;

    /** 最上块底部展示： 借款金额 ， 借款时间 ，逾期金额... key为标题 value为值 */
    private List<OrderBaseItem> orderInfoList;

    /** 提示性内容 如失败话术 ，降级话术展示块*/
    private String promptContent;

    /** 失败的情况， 是否可以重新借款*/
    private boolean reLend;

    /**  重新借款的跳转url */
    private String reLendUrl;

    /** 立即还款按钮展示  */
    private boolean canShowRepayButton;

    /** 借款扩展相关：比如保险，付费会员信息 */
    private List<LoanExtendInfo> loanExtendInfo;

    /** 分期列表*/
    private List<StagePlan> stagePlans;

    /** 可用的付款方式 */
    private List<String> availableThirdPay;

    /** 借款卡信息*/
    private LendCardContent lendCardContent;

    /** 还款方式*/
    private String selectWay;

    private boolean downgrading;

    /** 放款银行 **/
    private String bank;

    /** 放款机构assetId **/
    private String assetId;

    /** 底部跳转的内容块 **/
    private OtherContentBody otherContent;

    //提前结清减免提示
    private EarlySettleInfo earlySettleInfo;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LendCardContent {
        /** 借款卡类型 */
        private String cardTypeTitle;

        /** 借款卡银行Url */
        private String bankPicUrl;

        /** 借款卡银行名称+短号 */
        private String cardDesc;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class OrderBaseItem{
        private String title;
        private String content;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class OrderExtItem{
        private String context;
        private String url;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class StagePlan{

        /** 分期号 */
        private String stagePlanNo;

        /** 客户端用于计算金额*/
        private Double repayAmount;

        /** 客户端用于展示金额*/
        private String repayAmountStr;

        /** 客户端展示其他富文本内容  包括但不限于 违约金...*/
        private String statusExtContent;

        /** 期数 : 第x期  */
        private String stageStr;

        /** 当前分期  */
        private Integer stage;

        /** 还款日 */
        private String repaymentDate;

        /** 文字型标签*/
        private String tag;

        private String cantSelectType;   //不可选类型  有两种置灰 ，一种被锁 ，另一种已还

        /** 是否展示详情*/
        private boolean canShowDetail = true;

        /** 点击详情 */
        private StagePlanDetailResp planDetail;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class OtherContentBody{
        private String title;
        private String describe;
        private ButtonInfo buttonInfo;
    }
}
