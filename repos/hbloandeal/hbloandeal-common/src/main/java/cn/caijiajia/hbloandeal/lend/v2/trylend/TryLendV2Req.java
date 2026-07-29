package cn.caijiajia.hbloandeal.lend.v2.trylend;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.hbloandeal.common.constant.LendTagEnum;
import cn.caijiajia.hbloandeal.common.enums.LendTypeEnum;
import cn.caijiajia.hbloandeal.lend.req.TryLendReq;
import cn.caijiajia.hbloandeal.lend.v3.ConvenientBizSceneEnum;
import cn.caijiajia.hbloandeal.lend.v3.LendSchemeSceneEnum;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;

/**
 * Created by Terry on 2019/9/27.
 */
@Slf4j
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TryLendV2Req {

    /**
     * 1，借款生命周期，负责整个借款四步中的各项缓存数据的唯一标识；
     * 2，/tryLend 接口在第一调用时，该值为空，该值由服务端生成，后续关于这次借款流程的所有接口，都将传递该值；
     * 3，/tryLend 接口的非第一次调用，都认为是客户端的 loading 操作，该值不会为空，因为第一次请求的响应中，已包含服务端生成的该值；
     */
    @FlowNodeBizData(type = ContextBizDataType.NO)
    @ApiModelProperty("借款生命周期")
    private String loanLifeToken;

    @FlowNodeBizData(type = ContextBizDataType.UID)
    private String uid;

    private String cjjId;

    @ApiModelProperty("账户类型（light、heavy）")
    private String accountType;

    @ApiModelProperty("渠道信息")
    private String channel;

    @ApiModelProperty("业务类型")
    private String bizType;

    @ApiModelProperty("放款类型")
    private String productCd;

    @ApiModelProperty("借款类型")
    private LendTypeEnum lendType;

    @ApiModelProperty("设备信息")
    private JSONObject deviceInfo;

    /**
     * 轻资产借款，在调用tryLend时，就可以知道资方；
     * 只在轻资产借款时使用该字段；
     * （还有一种场景，用户只能从轻资产借款，但是并不是从轻资产入口进入的借款，需要在试算的时候通过路由获取资方）
     */
    @ApiModelProperty("轻资产借款资方")
    private String assetBank;

    @ApiModelProperty("轻资产放款产品")
    private String assetProductId;

    //---------------------------------------------------------------------
    // 以下字段服务于借款流程转向1.0时，给1.0的 /tryLend 接口提供参数；
    //---------------------------------------------------------------------

    @ApiModelProperty("信用卡还款方式的标志（目前仅有还呗代偿和还呗无忧的标志）")
    private LendTagEnum lendTagEnum;

    @ApiModelProperty("代偿信用卡还款金额")
    private Integer preferredAmount;

    @ApiModelProperty("代偿信用卡卡号")
    private String preferredCardId;

    @ApiModelProperty("还呗代偿-借款流水号")
    private String preferredOrderId;

    @ApiModelProperty("放款产品")
    private String product;

    @ApiModelProperty("是否从贷中补件可选弹窗来")
    private Boolean isOptionalSupplement;

    @ApiModelProperty("借款3.0标记")
    private Boolean lendV3Switch;

    @ApiModelProperty("借款第一步发生的情况")
    private String lendSituation;

    @ApiModelProperty("借款触发场景")
    private LendSchemeSceneEnum scene;

    @ApiModelProperty("借款流程转换唯一标识")
    private String lendConvertToken;

    @ApiModelProperty("极速借款业务场景")
    private ConvenientBizSceneEnum convenientBizSceneEnum;

    @ApiModelProperty("借款5.0标识")
    private Boolean lendV5Flag;

    @ApiModelProperty("借款耗时流水:内部使用")
    private String costTrackBizId;

    @ApiModelProperty("借款流程版本")
    private String lendProcessVersion;

    @ApiModelProperty("是否首次进入-代码流程中赋值")
    private boolean firstEntry;

    @ApiModelProperty("是否缓存trylend返回结果")
    private Boolean cacheResp;

    //========以下为连续借款调用trylend流程传入参========
    /**
     * 是否是连续借款
     */
    private boolean continueLend;

    /**
     * 连续借款关联的主流程借款的loanlifetoken
     */
    private String relatedLoanLifeToken;

    /**
     * 连续借款资方卡片列表需要排除的资方
     */
    private List<String> excludeAssetBanks;
    //========以上为连续借款调用trylend流程传入参========

    /**
     * 当根据业务逻辑判断，需要走旧借款流程；
     * 此时，需要新借款流程的接口，在此次调用中，直接调用旧借款流程，并响应旧借款流程的响应结果；
     * goodsOrderId,productId,proferredOrderId都不需要了；
     */
    public TryLendReq obtainTryLendReq() {
        TryLendReq build = TryLendReq.builder()
                .uid(uid)
                .businessType(bizType)
                .lendType(Optional.ofNullable(lendType).map(Enum::name).orElse(null))
                .preferredAmount(preferredAmount)
                .preferredCardId(preferredCardId)
                .lendTagEnum(lendTagEnum)
                .preferredOrderId(preferredOrderId)
                .build();
        log.info("TryLendV2Req->TryLendReq:{}", build);
        return build;
    }
}
