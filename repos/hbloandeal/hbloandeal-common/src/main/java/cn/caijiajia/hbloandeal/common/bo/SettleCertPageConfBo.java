package cn.caijiajia.hbloandeal.common.bo;

import cn.caijiajia.hbloandeal.common.resp.SettleCertPageQueryResp;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.hbloandeal.common.bo
 * @BelongsProject: hbloandeal
 * @Description：对该类的描述（该类的功能）
 * @date 6/27/23 10:48 AM
 * @Version 1.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SettleCertPageConfBo {

    /**
     * 可开具证明的最早时间
     */
    private String earliestTime;
    /**
     * 征信上班机构版信息
     */
    private CertInfo creditReportVersion;

    /**
     * 平台开具版信息
     */
    private CertInfo platformVersion;

    /**
     * 没有结清订单相关提示
     */
    private String notExistOderTips;

    /**
     * 顶部滚动提示
     */
    private String topTips;

    private String cueSpeech;

    private String paltformCertIssueDesc;

    /**
     * 邮箱小问号提示
     */
    private String emailTips;


    /**
     * 常用邮箱后缀
     */
    private List<String> emailSuffixes;

    /**
     * 平台开具版最大开具次数/d
     */
    private Integer platformMaxTimes;

    /**
     * 提交结果提示信息
     */
    private String resultTips;

    /**
     * 平台开具版本机构名称
     */
    private String issueOrganization;

    /**
     * 只是开具结清证明的businesstype
     */
    private List<String> supportCertBusType;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CertInfo {

        /**
         * 标题
         */
        private String title;

        /**
         * 开具说明
         */
        private List<String> issueDesc;

        /**
         * 开具示例图片url
         */
        private String certExample;

    }
}
