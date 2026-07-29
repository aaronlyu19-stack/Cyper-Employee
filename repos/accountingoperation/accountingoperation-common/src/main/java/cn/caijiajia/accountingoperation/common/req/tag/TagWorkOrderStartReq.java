package cn.caijiajia.accountingoperation.common.req.tag;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * date 2019/12/17
 * time 上午11:53
 *
 * @author lilongsheng
 */
@ApiModel("资产标签发起工单入参")
@Data
@NoArgsConstructor
@Getter
@Setter
@AllArgsConstructor
public class TagWorkOrderStartReq {

    @ApiModelProperty("批次号")
    private String batchNo;

    @ApiModelProperty("标所属组")
    private String tagGroup;

    @ApiModelProperty("标类型")
    private String tagType;

    @ApiModelProperty("备注")
    private String absr;

    @ApiModelProperty("处理凭证地址")
    private List<Certificate> certificates;


    /**
     * 处理凭证的地址
     */
    @Data
    @NoArgsConstructor
    @Builder
    @AllArgsConstructor
    public static class Certificate {

        private String fileName;

        private String fileId;

        private String url;

    }

}
