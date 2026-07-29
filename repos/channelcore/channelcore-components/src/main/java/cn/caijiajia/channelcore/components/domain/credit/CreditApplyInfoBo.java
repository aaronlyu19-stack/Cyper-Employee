package cn.caijiajia.channelcore.components.domain.credit;


import cn.caijiajia.channelcore.components.domain.BaseInfoBo;
import cn.caijiajia.channelcore.components.domain.file.FileInfoBo;
import cn.caijiajia.channelcore.components.domain.user.UserApplyInfoBO;
import cn.caijiajia.channelcore.constants.enums.SubmitStatusEnum;
import cn.caijiajia.customeroperation.common.validator.Enum;
import cn.caijiajia.tradengine.apply.common.constant.ApplyBizSceneEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * <strong>审核申请</strong>
 *
 * @author shaowei.duan
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("授信申请请求对象")
public class CreditApplyInfoBo extends BaseInfoBo {

    private String lawId;

    @ApiModelProperty("授信申请号")
    @NotBlank(message = "授信申请号不能为空")
    private String applyNo;

    @NotBlank(message = "入口场景不能为空")
    private String entryScene;

    @ApiModelProperty("申请渠道方场景")
    private String applyScene;

    @Valid
    @NotNull(message = "进件信息不能为空")
    private UserApplyInfoBO applyInfo;

    @ApiModelProperty("授信状态：INIT(提交成功),PROCESSING(提交处理中),SUBMIT_SUCCESS(提交审核成功),AUDITING(审核中),ACCEPT(审核通过),FAIL(处理失败),FINISH(处理完成)")
    private SubmitStatusEnum creditStatus;

    private List<FileInfoBo> fileInfoBoList;

    private SyncAuditResultBO syncAuditResultBO;

    private QueryCreditResponseBo queryCreditResponseBo;

}


