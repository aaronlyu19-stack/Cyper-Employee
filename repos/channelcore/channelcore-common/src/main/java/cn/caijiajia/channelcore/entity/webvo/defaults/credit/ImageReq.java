package cn.caijiajia.channelcore.entity.webvo.defaults.credit;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("影像采集")
public class ImageReq {

    @ApiModelProperty("面签合影")
    private List<ImageInfoReq> interviewPhotos;

    @ApiModelProperty("工作证明")
    private List<ImageInfoReq> workPhotos;

    @ApiModelProperty("银行流水")
    private List<ImageInfoReq> bankStatementPhotos;

    @ApiModelProperty("个人征信报告")
    private List<ImageInfoReq> personalCreditPhotos;

    @ApiModelProperty("房产证明")
    private List<ImageInfoReq> housePropertyPhotos;

    @ApiModelProperty("收入证明")
    private List<ImageInfoReq> incomePhotos;

    @ApiModelProperty("关系证明")
    private List<ImageInfoReq> relationPhotos;

    @ApiModelProperty("企业证照")
    private List<ImageInfoReq> cooperateLicensePhotos;

    @ApiModelProperty("经营场所证明")
    private List<ImageInfoReq> businessSitePhotos;
}
