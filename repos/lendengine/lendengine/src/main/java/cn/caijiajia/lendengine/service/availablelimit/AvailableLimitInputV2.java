package cn.caijiajia.lendengine.service.availablelimit;

import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.service.lend.bo.LendApplyInput;
import cn.caijiajia.lendengine.util.Args;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Auther: houjun
 * @Date: 2018/6/3 15:22
 * @Description:
 */
@Data
@NoArgsConstructor
public class AvailableLimitInputV2 {

    private String uid;
    private String bizSerial;
    private BizTypeCode bizType;
    private String productCd;
    private String assetBank;
    private String assetProductId;
    private String lendSource;
    //是否为借款提交步骤,非借款提交步骤请勿设置
    private boolean submitApply = false;


    public void inject(LendApplyInput lendApplyInput) {
        if (lendApplyInput == null)
            return;
        setUid(lendApplyInput.getUid());
        setBizSerial(lendApplyInput.getBizSerial());
        setBizType(lendApplyInput.getBizType());
        setAssetProductId(lendApplyInput.getAssetProductId());
        setAssetBank(lendApplyInput.getAssetBank());
        setLendSource(lendApplyInput.getLendSource());
        setProductCd(null);
    }

    public void validate() {
        Args.notNull(getUid(), "AvailableLimitInputV2.uid");
        Args.notNull(getBizType(), "AvailableLimitInputV2.bizType");
        Args.notNull(getLendSource(), "AvailableLimitInputV2.lendSource");
        if (getAssetBank() != null) {
            Args.notNull(getAssetProductId(), "AvailableLimitInputV2.assetProductId");
        }


    }
}
