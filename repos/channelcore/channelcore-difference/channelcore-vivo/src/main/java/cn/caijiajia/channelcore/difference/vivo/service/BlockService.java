package cn.caijiajia.channelcore.difference.vivo.service;

import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.riskaccountengine.common.resp.BlockCodeQueryResp;
import cn.caijiajia.riskaccountengine.feignclient.BlockCodeFeignClient;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author wuxiaoxing
 * @date 2023/4/19 16:17
 */
@Service
public class BlockService {
    @Autowired
    private BlockCodeFeignClient blockCodeFeignClient;

    public Integer blockDays(String uid) {
        List<BlockCodeQueryResp> blockCodeQueryResps = blockCodeFeignClient.listBlockCodes(uid, null, null);
        if (CollectionUtils.isNotEmpty(blockCodeQueryResps)) {

            BlockCodeQueryResp blockCodeQueryResp = blockCodeQueryResps.stream()
                    .filter(e -> BooleanUtils.isTrue(e.getStatus()) && Objects.isNull(e.getExpireDate()))
                    .findFirst().orElse(null);
            if (Objects.nonNull(blockCodeQueryResp)) {
                return 720;
            } else {
                blockCodeQueryResp = blockCodeQueryResps.stream()
                        .filter(e -> BooleanUtils.isTrue(e.getStatus()) && Objects.nonNull(e.getExpireDate()))
                        .max(Comparator.comparing(BlockCodeQueryResp::getExpireDate))
                        .orElse(null);
                if (Objects.nonNull(blockCodeQueryResp)) {
                    return DateUtil.getDiffDays(new Date(), blockCodeQueryResp.getExpireDate());
                }
            }
        }
        return 0;
    }
}
