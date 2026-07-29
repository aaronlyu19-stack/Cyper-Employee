package cn.caijiajia.loancore.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 文件入账通知响应
 *
 * @author wangzhicheng
 **/
@Getter
@Setter
@ApiModel("文件入账通知响应")
@Accessors(chain = true)
public class FileIncomeNoticeResp extends BaseResp{

    /**
     * 批次号
     */
    @ApiModelProperty("批次号")
    private String batchNo;

    /**
     * 处理状态
     */
    @ApiModelProperty("处理状态")
    private String handleStatus;
}
