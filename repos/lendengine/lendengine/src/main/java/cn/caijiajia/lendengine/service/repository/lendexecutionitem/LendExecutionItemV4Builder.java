package cn.caijiajia.lendengine.service.repository.lendexecutionitem;

import cn.caijiajia.lendengine.common.bo.ExecutionItemV2;
import cn.caijiajia.lendengine.common.constant.LendBlockSupplierEnum;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.service.lend.bo.LendApplyInput;
import cn.caijiajia.lendengine.service.lend.v4.constants.LendPhaseConstants;
import cn.caijiajia.lendengine.service.lend.v4.dto.bo.LendRiskBlockCommonOutput;
import cn.caijiajia.lendengine.service.lend.v4.dto.bo.LendRiskBlockOutputForLendSubmit;
import cn.caijiajia.lendengine.service.lend.v4.dto.input.LendMatchV2Input;
import cn.caijiajia.lendengine.util.LEUtils;
import cn.caijiajia.lendfacade.domain.LendExecutionItem;
import cn.caijiajia.lendfacade.domain.LendMatchSerial;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author limingliang
 */
public class LendExecutionItemV4Builder {

    private static final String SUPPLEMENT_SOURCE_NAME = "supplier";

    private LendExecutionItemV4Builder() {
    }

    public static LendMatchSerial buildLendRouteSerialV4(LendRiskBlockCommonOutput lendRiskBlockOutput, LendMatchV2Input lendMatchV2Input) {
        LendMatchSerial lendMatchSerial = new LendMatchSerial();
        lendMatchSerial.setUid(lendMatchV2Input.getUid());
        lendMatchSerial.setBizSerial(lendMatchV2Input.getBizSerial());
        lendMatchSerial.setBizType(lendMatchV2Input.getBizType().name());
        lendMatchSerial.setLendSource(LendSourceService.transferToAlias(lendMatchV2Input.getLendSource()));
        lendMatchSerial.setProductCd(lendMatchV2Input.getProductCd());
        lendMatchSerial.setAssetType(lendMatchV2Input.getAssetType().name());
        lendMatchSerial.setBlockStatus(lendRiskBlockOutput.getRiskBlockType().name());
        lendMatchSerial.setBlockReason(lendRiskBlockOutput.getRiskRespCode());
        lendMatchSerial.setExtInfo(LendExecutionItemV4Utils.buildExtInfoForV4LendMatchV2());
        return lendMatchSerial;
    }

    public static LendMatchSerial buildLendRouteSerialForLendSubmit(LendRiskBlockOutputForLendSubmit lendBlockOutput, LendApplyInput lendApplyInput) {
        LendMatchSerial lendMatchSerial = new LendMatchSerial();
        lendMatchSerial.setUid(lendApplyInput.getUid());
        lendMatchSerial.setBizSerial(lendApplyInput.getBizSerial());
        lendMatchSerial.setBizType(lendApplyInput.getBizType().name());
        lendMatchSerial.setLendSource(LendSourceService.transferToAlias(lendApplyInput.getLendSource()));
        lendMatchSerial.setProductCd(lendApplyInput.getProductCd());
        lendMatchSerial.setAssetType(Optional.ofNullable(LEUtils.convertUserAccTypeToAssetType(lendApplyInput.getUserAccTypeCode()))
                .map(Enum::name).orElse(null));
        lendMatchSerial.setBlockStatus(lendBlockOutput.getRiskBlockType().name());
        lendMatchSerial.setBlockReason(lendBlockOutput.getRiskRespCode());
        lendMatchSerial.setExtInfo(LendExecutionItemV4Utils.buildExtInfoForV4LendSubmit(null));
        return lendMatchSerial;
    }

    public static void assembleLendRouteSerialForLendSubmit(LendMatchSerial lendMatchSerial, LendRiskBlockOutputForLendSubmit lendBlockOutput, LendApplyInput lendApplyInput) {
        lendMatchSerial.setUid(lendApplyInput.getUid());
        lendMatchSerial.setBizSerial(lendApplyInput.getBizSerial());
        lendMatchSerial.setBizType(lendApplyInput.getBizType().name());
        lendMatchSerial.setLendSource(LendSourceService.transferToAlias(lendApplyInput.getLendSource()));
        lendMatchSerial.setProductCd(lendApplyInput.getProductCd());
        lendMatchSerial.setAssetType(Optional.ofNullable(LEUtils.convertUserAccTypeToAssetType(lendApplyInput.getUserAccTypeCode()))
                .map(Enum::name).orElse(null));
        lendMatchSerial.setBlockStatus(lendBlockOutput.getRiskBlockType().name());
        lendMatchSerial.setBlockReason(lendBlockOutput.getRiskRespCode());
        lendMatchSerial.setExtInfo(LendExecutionItemV4Utils.buildExtInfoForV4LendSubmit(lendMatchSerial.getExtInfo()));
    }

    public static List<LendExecutionItem> buildLendExecutionItemList(LendRiskBlockCommonOutput lendRiskBlockOutput, LendMatchV2Input lendMatchV2Input) {
        List<ExecutionItemV2> executionItemV2List = lendRiskBlockOutput.fetchExecutionItemV2List();
        return executionItemV2List.stream()
                .map(item -> {

                    LendExecutionItem lendExecutionItem = new LendExecutionItem();
                    lendExecutionItem.setBizSerial(lendMatchV2Input.getBizSerial());
                    lendExecutionItem.setUid(lendMatchV2Input.getUid());
                    lendExecutionItem.setExecutionCode(item.getCode());
                    lendExecutionItem.setExecutionReason(item.getReason());
                    lendExecutionItem.setExecutionType(item.getType());
                    lendExecutionItem.setExecutionPhase(LendPhaseConstants.KEY_LEND_MATCH_V2);
                    // 保存补件来源
                    String supplier = StringUtils.isBlank(item.getSupplier()) ? LendBlockSupplierEnum.RISK.name() : item.getSupplier();
                    String asset = Optional.ofNullable(LEUtils.convertUserAccTypeToAssetType(lendMatchV2Input.getUserAccType()))
                            .map(Enum::name).orElse(null);
                    String lendType = Optional.ofNullable(lendMatchV2Input.getLendType()).map(Enum::name).orElse(null);
                    StringBuilder sb = new StringBuilder();
                    sb.append(SUPPLEMENT_SOURCE_NAME).append(":").append(supplier);
                    if (StringUtils.isNotBlank(asset)) {
                        sb.append(";").append("assetType").append(":").append(asset);
                    }
                    if (StringUtils.isNotBlank(lendType)) {
                        sb.append(";").append("lendType").append(":").append(lendType);
                    }
                    lendExecutionItem.setRemark(sb.toString());
                    return lendExecutionItem;

                }).collect(Collectors.toList());
    }

    public static List<LendExecutionItem> buildLendExecutionItemList(LendRiskBlockOutputForLendSubmit lendBlockOutput, LendApplyInput lendApplyInput) {
        List<ExecutionItemV2> executionItemV2List = lendBlockOutput.fetchExecutionItemV2List();
        return executionItemV2List.stream()
                .map(item -> {

                    LendExecutionItem lendExecutionItem = new LendExecutionItem();
                    lendExecutionItem.setBizSerial(lendApplyInput.getBizSerial());
                    lendExecutionItem.setUid(lendApplyInput.getUid());
                    lendExecutionItem.setExecutionCode(item.getCode());
                    lendExecutionItem.setExecutionReason(item.getReason());
                    lendExecutionItem.setExecutionType(item.getType());
                    lendExecutionItem.setExecutionPhase(LendPhaseConstants.KEY_LEND_SUBMIT);
                    // 保存补件来源
                    String supplier = StringUtils.isBlank(item.getSupplier()) ? LendBlockSupplierEnum.RISK.name() : item.getSupplier();
                    String asset = Optional.ofNullable(LEUtils.convertUserAccTypeToAssetType(lendApplyInput.getUserAccTypeCode()))
                            .map(Enum::name).orElse(null);
                    String lendType = Optional.ofNullable(lendApplyInput.getLendType()).map(Enum::name).orElse(null);
                    StringBuilder sb = new StringBuilder();
                    sb.append(SUPPLEMENT_SOURCE_NAME).append(":").append(supplier);
                    if (StringUtils.isNotBlank(asset)) {
                        sb.append(";").append("assetType").append(":").append(asset);
                    }
                    if (StringUtils.isNotBlank(lendType)) {
                        sb.append(";").append("lendType").append(":").append(lendType);
                    }
                    lendExecutionItem.setRemark(sb.toString());
                    return lendExecutionItem;

                }).collect(Collectors.toList());
    }
}
