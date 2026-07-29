package cn.caijiajia.fundcore.bo.workorder;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;

/**
 * @ClassName CreateOrderReq
 * @Author huangzhida
 * @Date 2025-11-26 10:46
 * @Version 1.0
 **/
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ApiModel(value = "创建工单请求")
public class CreateOrderReq {

    @ApiModelProperty(value = "资方编码")
    private String channel;

    @ApiModelProperty(value = "内部工单号")
    private String workOrderNo;

    @ApiModelProperty(value = "资方工单号")
    private String channelWorkOrderNo;

    @ApiModelProperty(value = "资方来源分类:普通投诉、监管转接件、监管正式件、举报件、区信访、市信访、国家信访局、监管正式件（已剔件）")
    private String sourceCategory;

    @ApiModelProperty(value = "资金方邮件标题")
    private String capitalEmailTitle;

    @ApiModelProperty(value = "是否网电销投诉")
    private String isOnlineSalesComplaint;

    @ApiModelProperty(value = "渠道分类")
    private String channelCategory;

    @ApiModelProperty(value = "建单原因", example = "外部投诉")
    private String workOrderReason;

    @ApiModelProperty(value = "客户姓名")
    private String customerName;

    @ApiModelProperty(value = "投诉时间", example = "2025-11-19")
    private Date complaintTime;

    @ApiModelProperty(value = "联系号码")
    private String phoneNumber;

    @ApiModelProperty(value = "工单内容")
    private String workOrderContent;

    @ApiModelProperty(value = "备用号码")
    private String backupPhoneNumber;

    @ApiModelProperty(value = "是否资方系统创建，默认是")
    private Boolean isCapitalSystemCreated = true;

    @ApiModelProperty(value = "案件特别提醒")
    private String caseSpecialReminder;

    @ApiModelProperty(value = "投诉分类")
    private String complaintCategory;

    @ApiModelProperty(value = "资方原始文件信息")
    private String channelFileInfo;

    @ApiModelProperty(value = "资方特殊化数据")
    private JSONObject extendParams;

    @ApiModelProperty("身份证号")
    private String idCardNum;

}
