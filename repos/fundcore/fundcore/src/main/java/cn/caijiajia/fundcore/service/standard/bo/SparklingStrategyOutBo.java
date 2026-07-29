package cn.caijiajia.fundcore.service.standard.bo;

import cn.caijiajia.fundcore.bo.obtaindata.ObtainDateExpressionBo;
import cn.caijiajia.fundcore.bo.obtaindata.TemplateAndParamKey;
import lombok.Data;

import java.util.List;

/**
 * sparkling策略输出bo对象
 *
 * @author zengxiaojie
 */
@Data
public class SparklingStrategyOutBo {

    /**
     * 授信检查项
     */
    private List<CreditCheckItem> creditCheckItems;

    /**
     * 还款检查项
     */
    private List<RepayCheckItem> repayCheckItems;

    /**
     * 文件生成配置
     */
    private List<FileGenerateConfig> fileGenerateConfigs;

    /**
     * 授信取数
     */
    private DataFetchConfig creditDataFetch;

    /**
     * 放款取数
     */
    private DataFetchConfig lendDataFetch;

    /**
     * 还款取数
     */
    private DataFetchConfig repayDataFetch;

    /**
     * 还款试算场景
     */
    private List<String> repayTrialScenes;

    /**
     * 配置的场景
     */
    private FundConfiguration fundConfiguration;


    /**
     * 配置类
     */
    @Data
    public static class FundConfiguration {

        /**
         *     协议签约渠道
         *     BAIDUFULLCARDPAY("chinaPayImpl", 0, "度小满"),
         *     CHINAPAY("chinaPayImpl", 0, "银联支付"),
         *     JDPAY("JDPayImpl", 0, "京东支付"),
         *     FUIOUPAY("fuiouPayImpl", 0, "富友支付"),
         *     WeChat("weChatImpl", 0, "微信支付"),
         *     BAIDUFULLCARDPAY("baiduFullCardPayImpl", 0, "百度全卡支付"),
         *     NowPay("nowPayImpl", 0, "支付宝"),
         *     CMBCPAY("CMBCPayImpl", 0, "银企直联"),
         *     KUAIQIANPAY("kuaiQianPayImpl", 0, "快钱支付"),
         *     BAOFOOPAY("baofooPayImpl", 0, "宝付支付"),
         *     ALLINPAY("allinPayImpl", 0, "通联支付"),
         *     LIANLIANPAY("lianLianPayImpl", 0, "连连支付"),
         *     CPCNPAY("cpcnPayImpl", 0, "中金支付"),
         *     YEEPAY("yeePayImpl", 0, "易宝支付"),
         *     BESTPAY("bestPayImpl", 0, "翼支付"),
         *     ALIPAY("", 0, "支付宝"),
         */
        private List<String> cardNoContractChannel;

        /**
         * 文件上传失败重试次数
         */
        private Integer uploadFileFailedRetryTimes;

        /**
         * 上传失败后策略
         */
        private String uploadFailedAfterStrategy;

        /**
         * 借款流水号使用授信流水号的资方配置
         */
        private boolean loanApplyNoEqualsCreditApplyNo;

        /**
         * 还款完成后，是否同步资方还款计划
         */
        private boolean repayDoneSyncStagePlanFlag;

        /**
         * 如果协议号为空，是否跳过
         */
        private boolean noCardNoContractNoIsSkip;
        /**
         * 放款失败是否仍需上传文件
         */
        private boolean lendFailedNeedUploadFile;
        /**
         *  todo 授信手机号，新的取数也需要使用
         */
        private String creditMobile;
    }

    /**
     * 授信检查项
     */
    @Data
    public static class CreditCheckItem {

        /**
         * 检查项
         */
        private String checkItem;

        /**
         * 是否启用
         */
        private boolean enableCheck;

        /**
         * 失败策略
         */
        private String failHandler;

        /**
         * 排序
         */
        private Integer order;
    }

    /**
     * 文件生成配置
     */
    @Data
    public static class FileGenerateConfig {

        /**
         * 上传动作阶段（CREDIT LEND）
         */
        private String actionPhase;

        /**
         * 上传时间阶段(BEFORE AFTER)
         */
        private String timePhase;

        /**
         * 文件类型
         */
        private String fileType;

        /**
         * 传输类型
         */
        private String transferType;

        private List<FileNameConfig> fileNameConfigs;

    }

    @Data
    public static class FileNameConfig {

        private String fileNameKey;

        private String fileNameValue;


    }

    @Data
    public static class DataFetchConfig {
        /**
         * 魔方输入项
         */
        private List<TemplateAndParamKey> templateAndParamKeys;

        /**
         * 自定义取值
         */
        private List<ObtainDateExpressionBo> obtainDateExpressionBos;
    }

    /**
     * 还款检查项
     */
    @Data
    public static class RepayCheckItem {

        /**
         * 检查项
         */
        private String checkItem;

        /**
         * 是否启用
         */
        private boolean enableCheck;

        /**
         * 失败策略
         */
        private String failHandler;

        /**
         * 排序
         */
        private Integer order;
    }
}



