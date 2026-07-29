package cn.caijiajia.payment.client.wrapper.archive;

import lombok.*;

import java.util.List;

/**
 * 电子回单推送档案系统请求
 *
 * @author Chongming Zhou
 */
@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ElectronicBillPushRequest {

    /**
     * 系统参数
     */
    private String app = "HD";

    /**
     * 工作流名称
     */
    private String workFlowName = "银行回单归档流程";

    /**
     * 工作流ID
     */
    private String workFlowId = "HD";

    /**
     * 数据
     */
    private DataWrapper data;

    /**
     * 回单数据对象
     */
    @Getter
    @Setter
    @ToString
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DataWrapper {

        /**
         * 文档列表
         */
        private List<DocInfo> docList;

    }

    /**
     * 文档信息
     */
    @Getter
    @Setter
    @ToString
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DocInfo {

        /**
         * 唯一ID
         */
        private String docid;

        /**
         * 电子回单文件名称
         */
        private String title;

        /**
         * 单据号
         */
        private String dgh;

        /**
         * 公司编号
         */
        private String gsbh;

        /**
         * 公司名称
         */
        private String gsmc;

        /**
         * 银行账号
         */
        private String yhzh;

        /**
         * 币种
         */
        private String bz;

        /**
         * 付款单号（不必填）
         */
        private String fkdh;

        /**
         * 交易金额
         */
        private String jyje;

        /**
         * 交易日期
         */
        private String jyrq;

        /**
         * 对手方账户名称（不必填）
         */
        private String dsfmc;

        /**
         * 账户名称
         */
        private String zhmc;

        /**
         * 期间（交易日期的年月）
         */
        private String qj;

        /**
         * 用途（不必填）
         */
        private String yt;

        /**
         * 摘要（不必填）
         */
        private String zy;

        /**
         * 归档日期 yyyymmdd
         */
        private String fillingdate;

    }
}
