package cn.caijiajia.hbloandeal.service.mainpage.memoization;

import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.hbloandeal.delegator.AdvertiseViewFeignClient;
import cn.caijiajia.hbloandeal.service.function.LPFunctions;
import cn.caijiajia.hbloandeal.service.memoization.AbstractMemoizationService;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Created by Terry on 2019/12/11.
 */
@Service
@Slf4j
public class RepayAnyConerMarkMemoizationService extends AbstractMemoizationService<RepayAnyConerMarkMemoizationService.Params, String> {

    @Autowired
    private LPFunctions lpFunctions;

    @Autowired
    private AdvertiseViewFeignClient advertiseViewDelegator;

    @Override
    protected String calculation(Params param) {
        String uid = param.getUid();
        String bizType = param.getBizTypeCode().name();

        boolean canRepaymentAny = lpFunctions.isCanRepaymentAny(uid, bizType);
        if (canRepaymentAny) {
            Map<String, String> marksMap = null;
            try {
                marksMap = advertiseViewDelegator.getCornerMark(uid, bizType);
            } catch (Exception ex) {
                log.error("获取角标信息错误:" + uid + "," + uid, ex);
            }
            if (MapUtils.isNotEmpty(marksMap)) {
                for (Map.Entry<String, String> entry : marksMap.entrySet()) {
                    if (entry != null && StringUtils.isNotBlank(entry.getValue())) {
                        return entry.getValue();
                    }
                }
            }
        }

        return param.placeholderTag;
    }

    @Getter
    @Setter
    @Builder
    @EqualsAndHashCode
    public static class Params {
        private String uid;
        private BizTypeCode bizTypeCode;
        private String placeholderTag;
    }
}