package cn.caijiajia.lendengine.service.stage;

import cn.caijiajia.lendengine.bo.SplitResultBo;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Auther: houjun
 * @Date: 2018/6/1 12:37
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StageInput {

    private String uid;
    private String assetBank;
    private String assetProductId;
    private Integer lendAmount;
    private BizTypeCode bizType;
    private LendTypeCode lendType;
    private SplitResultBo splitResultBo;
    private boolean isFocusFlow;

}
