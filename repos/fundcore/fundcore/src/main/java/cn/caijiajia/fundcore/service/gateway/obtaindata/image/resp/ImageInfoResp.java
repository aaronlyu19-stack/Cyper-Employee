package cn.caijiajia.fundcore.service.gateway.obtaindata.image.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 影像资料响应类
 *
 * @Author wangjingyuan
 * @Date 2019-06-22 13:07
 * @Version 1.0
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImageInfoResp {

    /**
     * 资方申请号
     */
    private String applyNo;

    /**
     * 业务日期
     */
    private Date bizDate;

    /**
     * 还呗订单号
     */
    private String stageOrderNo;

    /**
     * 桶名称
     */
    private String bucketName;

    /**
     * 身份证信息
     */
    private IdCardInfo idCardBo;

    /**
     * 活体照片信息
     */
    private List<String> livePhotos;

    /**
     * 活体照片信息2
     */
    private List<String> livePhotos2;

    /**
     * 活体照片信息3
     */
    private List<String> livePhotos3;

    /**
     * 活体照片信息4
     */
    private List<String> livePhotos4;

    /**
     * 活体照片扩展字段
     */
    private Map<String, String> livePhotosExt;

    /**
     * 身份证BO
     *
     * @Author wangjingyuan
     * @Date 2019-06-22 13:07
     * @Version 1.0
     **/
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class IdCardInfo {

        /**
         * 身份证背面
         */
        private String idCardBack;

        /**
         * 身份证反面扩展字段
         */
        private Map<String, String> idCardBackExt;

        /**
         * 身份证正面
         */
        private String idCardFont;

        /**
         * 身份证正面扩展字段
         */
        private Map<String, String> idCardFrontExt;
    }
}
