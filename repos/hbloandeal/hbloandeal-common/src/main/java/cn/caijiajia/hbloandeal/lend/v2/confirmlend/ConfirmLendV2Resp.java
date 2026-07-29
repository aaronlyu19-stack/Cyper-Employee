package cn.caijiajia.hbloandeal.lend.v2.confirmlend;

import cn.caijiajia.event.common.BFFEventDto;
import cn.caijiajia.hbloandeal.common.bo.ItemBo;
import cn.caijiajia.hbloandeal.common.bo.ResignButtonInfo;
import cn.caijiajia.hbloandeal.common.enums.ConfirmLendNextStep;
import cn.caijiajia.hbloandeal.lend.layout.LendLayoutComponent;
import cn.caijiajia.hbloandeal.lend.v2.common.ConfirmInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.WaitingTimeInfo;
import cn.caijiajia.hbloandeal.lend.v3.LightConfirmInfo;
import cn.caijiajia.hbloandeal.lend.v4.EquityPopUpBo;
import cn.caijiajia.hbloandeal.lend.v4.ToastInfo;
import cn.caijiajia.userauth.common.constants.UsageSubScene;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * ConfirmLendV2Resp - confirmLendResp
 *
 * @author: huang_jiangling
 * @date: 2019/11/7
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ConfirmLendV2Resp {

    @ApiModelProperty("借款结果标题")
    private String statusTitle;

    @ApiModelProperty("借款结果描述")
    private String describe;

    @ApiModelProperty("借款信息条目")
    private List<ItemBo> itemBoList;

    @ApiModelProperty("订单编号")
    private String orderNo;

    @ApiModelProperty("借款确认下一步动作")
    private ConfirmLendNextStep nextStepInfo;

    @ApiModelProperty("toast提示信息")
    protected ToastInfo toastInfo;

    @ApiModelProperty("交易密码场景")
    private UsageSubScene tradeScene;

    @ApiModelProperty("弹窗")
    private ConfirmInfo confirmInfo;

    @ApiModelProperty("借款结果页等待时间信息")
    public WaitingTimeInfo waitingTimeInfo;

    @ApiModelProperty("是否进入借款结果页等待页")
    private Boolean entryResultWaiting;

    @ApiModelProperty("特殊资方人脸识别输入参数")
    private Map<String, Object> extraData;

    @ApiModelProperty("重新签约按钮信息")
    private ResignButtonInfo resignButtonInfo;

    @ApiModelProperty("借款提交页底部话术")
    private String bottomText;

    @ApiModelProperty("轻资产确认框信息")
    private LightConfirmInfo lightConfirmInfo;

    //------ 反欺诈新加字段 ------

    @ApiModelProperty("人脸验证当前流程连续错误上限次数")
    private Integer faceErrorCount;

    @ApiModelProperty("快捷交易当前流程连续错误上限次数")
    private Integer fastPayErrorCount;

    @ApiModelProperty("组件化列表信息")
    private List<LendLayoutComponent> layoutComponentList;

    @ApiModelProperty("是否走组件化标准流程")
    private boolean needComponentProcess;

    @ApiModelProperty("三代埋点下发规则 ")
    private List<BFFEventDto> events;

    @ApiModelProperty("页面布局编码")
    private String layoutCode;

    @ApiModelProperty("页面布局版本")
    private Integer layoutVersion;

    @ApiModelProperty("借款确认后权益弹窗配置信息")
    private EquityPopUpBo.SureLendEquityPopUpBo equityPopUp;

    @ApiModelProperty("拦截码")
    private String reasonCode;

    @ApiModelProperty("拦截原因")
    private String reasonDesc;

    @ApiModelProperty("资方H5跳转信息，为null表示不需要跳转")
    private FundH5RedirectInfo fundH5RedirectInfo;
}
