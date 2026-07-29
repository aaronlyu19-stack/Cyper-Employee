package cn.caijiajia.hbloandeal.common.resp.h5;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * h5Faceocr 基本信息
 *
 * @author hh～～
 * @date 2022/3/23 11:34 AM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class H5FaceOcrBaseInfo {

    @ApiModelProperty("弹窗标题")
    private String title;

    @ApiModelProperty("识别提示详情")
    private String description;

    @ApiModelProperty("提示标题")
    private String tipsTitle;

    @ApiModelProperty("提示猫叔")
    private String tipsDesc;

    @ApiModelProperty("按钮文案")
    private String btnTxt;

    @ApiModelProperty("icon")
    private String iconUrl;

    private SupplierConfig supplierConfig;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SupplierConfig {

        /**
         * MEGVII
         */
        @ApiModelProperty("供应商类型优先级")
        private List<String> supplierTypeOrder;

        @ApiModelProperty("次数")
        private Integer retryCount;
    }
}
