package cn.caijiajia.hbloandeal.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.hbloandeal.common.resp
 * @BelongsProject: hbloandeal
 * @Description：凭证开具记录
 * @date 6/28/23 11:16 AM
 * @Version 1.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CertIssueLogResp {

    /**
     * 顶部提示
     */
    private String topTips;

    /**
     * 开具记录信息
     */
    private List<IssueInfo> issueInfoList;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class IssueInfo {
        /**
         * 借款金额
         */
        private String lendAmt;

        /**
         * 开具状态
         */
        private String issueStatus;

        /**
         * 开具时间
         */
        private String issueDate;

        /**
         * 接收邮箱
         */
        private String email;

        /**
         * 开具机构
         */
        private String issueOrganization;

        /**
         * 开具类型
         */
        private String settleCertType;

        /**
         * 开具描述信息
         */
        private String issueDesc;

        /**
         * 申请开具时间
         */
        private Date applyTime;
    }
}
