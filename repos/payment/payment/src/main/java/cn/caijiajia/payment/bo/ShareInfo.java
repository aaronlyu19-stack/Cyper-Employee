package cn.caijiajia.payment.bo;

import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.req.MulShareInfo;
import cn.caijiajia.payment.util.PayExceptionUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.http.util.Args;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2019/10/14
 */
@Data
public class ShareInfo {

    List<ShareInfoItem> shareInfoItemList;

    private ShareInfo() {
    }

    public static List<ShareInfoItem> getAll(ShareInfo shareInfo) {
        if (shareInfo == null || CollectionUtils.isEmpty(shareInfo.getShareInfoItemList())) {
            return Lists.newArrayList();
        }

        return shareInfo.getShareInfoItemList();
    }

    public static ShareInfo create(String shareMerchantId, int shareAmount) {
        Args.notBlank(shareMerchantId, "shareMerchantId");
        ShareInfo shareInfo = new ShareInfo();
        shareInfo.shareInfoItemList = Lists.newArrayList();
        shareInfo.shareInfoItemList.add(
            ShareInfoItem.builder()
                .shareMerchantId(shareMerchantId)
                .shareAmount(shareAmount)
                .build()
        );
        return shareInfo;
    }

    public static ShareInfo createMulShare(List<MulShareInfo> mulShareInfos) {
        if (CollectionUtils.isEmpty(mulShareInfos)) {
            PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.BAOFOOPAY_SHARE_INFO_NOT_FOUND, JSON.toJSONString(mulShareInfos));
        }

        ShareInfo shareInfo = new ShareInfo();
        shareInfo.shareInfoItemList = Lists.newArrayList();
        mulShareInfos.stream().forEach(mulShareInfo -> {
            shareInfo.shareInfoItemList.add(
                    ShareInfoItem.builder()
                            .shareMerchantId(mulShareInfo.getMerchantId())
                            .shareAmount(mulShareInfo.getShareAmount())
                            .build());
        });
        return shareInfo;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ShareInfoItem {
        private String shareMerchantId;
        private int shareAmount;
    }
}
