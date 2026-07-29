package cn.caijiajia.lendengine.bo;

import cn.caijiajia.lendengine.service.stage.StageOutput;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Auther: houjun
 * @Date: 2018/5/21 15:01
 * @Description:
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AssetBankBo implements Cloneable {
    private String assetBank;
    private String assetProductId;
    private boolean blocked;

    private Integer maxAmount;

    private Integer minAmount;

    private Integer currentLendAmount;

    private StageOutput stageOutput;

    private boolean isFocusFlow;

    private String loanLifeToken;                   //开户token ， 借款第四步的bizSerial

    //缓存计算
    private String calcType;
    private String calcToken;

    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }
}
