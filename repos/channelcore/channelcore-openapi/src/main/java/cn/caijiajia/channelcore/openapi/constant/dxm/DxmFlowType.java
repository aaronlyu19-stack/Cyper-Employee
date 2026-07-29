package cn.caijiajia.channelcore.openapi.constant.dxm;

import cn.caijiajia.channelcore.enums.SceneCodeEnum;
import cn.caijiajia.channelcore.openapi.constant.xykd.ContractSceneType;
import cn.caijiajia.channelcore.service.consts.ContractTypeEnum;
import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/8/2 16:59
 */
@Getter
@AllArgsConstructor
public enum DxmFlowType {
    /**
     * 授信页面合同
     */
    CREDIT(1, 5, Lists.newArrayList(ContractTypeEnum.CREDIT_APPLY.name())),
    /**
     * 绑卡页面合同
     */
    BIND_CARD(3, 3, Lists.newArrayList(ContractTypeEnum.BIND_CARD.name())),
    /**
     * 借款页面合同
     */
    LEND(2, 2, Lists.newArrayList(ContractTypeEnum.LEND.name())),

    ;
    private final Integer code;
    private final Integer hbCode;
    private final List<String> sceneCodes;

    public static DxmFlowType valueFrom(Integer code) {
        return Arrays.stream(DxmFlowType.values())
                .filter(flowType -> flowType.getCode().equals(code))
                .findFirst()
                .orElse(null);
    }

}
