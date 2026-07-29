package cn.caijiajia.hbloandeal.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.hbloandeal.common.resp
 * @BelongsProject: hbloandeal
 * @Description：结清证明页信息查询返回
 * @date 6/27/23 10:40 AM
 * @Version 1.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SettleCertPageQueryResp {

    /**
     * 征信上班机构版信息
     */
    private CertInfo creditReportVersion;

    /**
     * 平台开具版信息
     */
    private CertInfo platformVersion;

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
