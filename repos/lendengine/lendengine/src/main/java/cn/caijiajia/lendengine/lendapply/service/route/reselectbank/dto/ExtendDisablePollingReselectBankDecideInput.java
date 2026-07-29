package cn.caijiajia.lendengine.lendapply.service.route.reselectbank.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.Map;

/**
 * @author limingliang
 */
@Setter
@Getter
public class ExtendDisablePollingReselectBankDecideInput extends SimpleLendApplyReselectBankDecideInput {

    /**
     * 大字段内容
     */
    private Map<String, Object> extField;

}
