package cn.caijiajia.fundcore.bo.workorder;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @ClassName HandleResultReq
 * @Author huangzhida
 * @Date 2025-11-26 10:46
 * @Version 1.0
 **/
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ApiModel(value = "推送资方工单请求")
public class HandleResultReq {

    @ApiModelProperty(value = "资方编码")
    private String channel;

    @ApiModelProperty(value = "客服系统工单号")
    private String workOrderNo;

    @ApiModelProperty(value = "资方工单号")
    private String channelWorkOrderNo;

    @ApiModelProperty(value = "处理状态")
    private String handleStatus;

    @ApiModelProperty(value = "处理内容")
    private String handleContent;

    @ApiModelProperty(value = "处理时间")
    private Date handleTime;

    @ApiModelProperty(value = "反馈文件信息")
    private List<FileInfo> files;

    @ApiModelProperty(value = "处理方式（中文值，如常规业务办理等），fundcore据此映射settlementResult")
    private String handleMethod;

    @ApiModelProperty(value = "资方特殊化数据")
    private JSONObject extendParams;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @ApiModel(value = "附件信息")
    public static class FileInfo {
        @ApiModelProperty(value = "桶名")
        private String bucketName;
        @ApiModelProperty(value = "路径")
        private String folderName;
        @ApiModelProperty(value = "文件名")
        private String fileName;
        @ApiModelProperty(value = "原文件名")
        private String originalFileName;
        @ApiModelProperty(value = "拓展字段，如果有资方上传文件后需要同步在返回接口里回传文件信息可以放这里")
        private Map<String, Object> extMap;
    }
}
