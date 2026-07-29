package cn.caijiajia.hbloandeal.service.mainpage.memoization;

import cn.caijiajia.hbloandeal.bo.configs.SimpleUidGrayConfig;
import cn.caijiajia.hbloandeal.common.enums.SimpleBizGrayEnum;
import cn.caijiajia.hbloandeal.configuration.LendUpgradeConfigs;
import cn.caijiajia.hbloandeal.delegator.RaisecreditFeignClient;
import cn.caijiajia.hbloandeal.service.memoization.AbstractMemoizationService;
import cn.caijiajia.raisecredit.common.bo.creditapply.CreditApplyInfoBo;
import cn.caijiajia.raisecredit.common.constant.CreditTypeEnum;
import cn.caijiajia.raisecredit.common.req.credit.GetCreditApplyInfoReq;
import cn.caijiajia.riskbizcore.feignclient.AuditStatusFeignClient;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

/**
 * Created by Terry on 2019/12/11.
 */
@Service
public class CreditApplyInfoMemoizationService extends AbstractMemoizationService<String, CreditApplyInfoBo> {

    @Autowired
    private RaisecreditFeignClient raisecreditFeignClient;

    @Autowired
    private AuditStatusFeignClient auditStatusFeignClient;

    @Autowired
    private LendUpgradeConfigs configs;

    @Override
    protected CreditApplyInfoBo calculation(String uid) {
        // 获取灰度
        SimpleUidGrayConfig config = configs.getSimpleUidGrayConfig();
        List<CreditApplyInfoBo> creditApplyInfoBos;
        if (config.isGray(SimpleBizGrayEnum.APPLY_INFO_GRAY.getBizKey(), uid)) {
            // 通过riskbizcore获取申请信息
            creditApplyInfoBos = getCreditApplyInfoByRBC(uid);
        } else {
            // 通过raisecredit获取申请信息
            creditApplyInfoBos = getCreditApplyInfoByRC(uid);
        }
        if (CollectionUtils.isEmpty(creditApplyInfoBos)) {
            return null;
        }
        // 构建返回
        return creditApplyInfoBos.stream().max(Comparator.comparing(CreditApplyInfoBo::getCreatedAt)).get();
    }


    /**
     * 根据用户ID获取该用户的信用申请信息列表
     * by riskbizcore
     *
     * @param uid 用户ID，用于查询特定用户的信用申请信息
     * @return 返回一个CreditApplyInfoBo对象列表，包含用户的所有信用申请信息
     */
    private List<CreditApplyInfoBo> getCreditApplyInfoByRBC(String uid) {
        return auditStatusFeignClient.queryApplyInfoList(buildCreditApplyReq(uid));
    }

    /**
     * 根据用户ID获取该用户的信用申请信息列表
     * by raisecredit
     *
     * @param uid 用户ID，用于查询特定用户的信用申请信息
     * @return 返回一个CreditApplyInfoBo对象列表，包含用户的所有信用申请信息
     */
    private List<CreditApplyInfoBo> getCreditApplyInfoByRC(String uid) {
        return raisecreditFeignClient.queryApplyInfoList(buildCreditApplyReq(uid));
    }

    /**
     * 构建信用申请请求对象
     * 此方法用于根据用户的唯一标识符（uid）创建一个信用申请信息请求对象
     *
     * @param uid 用户唯一标识符，用于识别信用申请的用户
     * @return 返回一个构建好的GetCreditApplyInfoReq对象，包含用户uid和小微贷类型
     */
    private GetCreditApplyInfoReq buildCreditApplyReq(String uid){
        return GetCreditApplyInfoReq.builder()
                .uid(uid)
                .creditType(CreditTypeEnum.BUSINESS_LOAN)
                .build();
    }

}
