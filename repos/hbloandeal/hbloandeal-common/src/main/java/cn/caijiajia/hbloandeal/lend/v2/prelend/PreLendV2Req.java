package cn.caijiajia.hbloandeal.lend.v2.prelend;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.hbloandeal.lend.v3.LendSchemeSceneEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotBlank;

import java.util.Map;

/**
 * Created by Terry on 2019/9/30.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PreLendV2Req {

    @FlowNodeBizData(type = ContextBizDataType.UID)
    private String uid;

    @ApiModelProperty("借款生命周期")
    @FlowNodeBizData(type = ContextBizDataType.NO)
    private String loanLifeToken;

    @ApiModelProperty("金额")
    private Integer lendAmount;

    @ApiModelProperty("分期")
    private Integer stage;

    @ApiModelProperty("优惠券")
    private String couponId;

    @NotBlank(message = "借款卡ID不能为空")
    @ApiModelProperty("借款卡ID")
    private String lendCardId;

    @ApiModelProperty("还款卡ID")
    private String repayCardId;

    @ApiModelProperty("同意人行协议")
    private boolean agreePbcAgreement;

    @ApiModelProperty("是否已经人脸识别")
    private boolean faceIdentified;

    private String sessionId;

    @ApiModelProperty("用户选中的借款用途-中文")
    private String lendPurposeLabel;

    @ApiModelProperty("用户选中的借款用途")
    private Map<String, String> lendPurposeMap;

    @ApiModelProperty("只有大地保险投保成功方为TRUE")
    private boolean isInsureSuccess;

    @ApiModelProperty("是否是排队借款")
    private boolean queueLoan = false;

    @ApiModelProperty("是否从贷中补件可选弹窗来")
    private Boolean isOptionalSupplement;

    @ApiModelProperty("借款触发场景")
    private LendSchemeSceneEnum scene;

    @ApiModelProperty("轻资产借款所在地")
    private String lightLendLocation;

    @ApiModelProperty("借款5.0标识")
    private Boolean lendV5Flag;

    @ApiModelProperty("用户是否勾选权益")
    private Boolean hasSelectedEquity = false;

    @ApiModelProperty("轻资产资金包")
    private String lightOfBankAndAssetId;

}
