package cn.caijiajia.hbloandeal.bo.h5;

import cn.caijiajia.hbloandeal.common.resp.h5.H5TryLendResp;
import cn.caijiajia.hbloandeal.lend.h5.H5PbcAgreementResp;
import cn.caijiajia.lendfacade.common.resp.LendSubmitResponse;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * h5预提交页面信息暂存bo
 *
 * @author hh～～
 * @date 2022/3/1 上午11:21
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class H5PreLendPageInfoBo {

    /**
     * 当前补件项
     */
    private String currentItem;

    /**
     * lendmatch 获取到的 - 需要补件的补件项code
     */
    private List<String> itemCodes;

    /**
     * lendsubmit获取到的 - 需要补件的补件项code
     */
    private List<String> lendSubmitItemCodes;

    /**
     * 协议列表信息
     */
    private H5PbcAgreementResp pbcAgreementResp;

    /**
     * lendsubmit结果
     */
    private LendSubmitResponse lendSubmitResp;

    /**
     * 下一步，是补件弹窗还是列表
     */
    private String lendSubmitNextStep;

    @ApiModelProperty("校验未通过提示话术")
    private String message;

    @ApiModelProperty("准入校验是否通过")
    private Boolean checkPass;

    @ApiModelProperty("补件提示信息")
    private String supplementMessage;

    @ApiModelProperty("补件弹窗左按钮")
    private H5TryLendResp.Button supplementNegativeInfo;

    /**
     * 如果只有一个按钮按钮信息放在右按钮
     */
    @ApiModelProperty("补件弹窗右按钮")
    private H5TryLendResp.Button supplementPositiveInfo;

    /**
     * 当前步骤
     */
    private String currentStep;

    private String completionRatio;


}
