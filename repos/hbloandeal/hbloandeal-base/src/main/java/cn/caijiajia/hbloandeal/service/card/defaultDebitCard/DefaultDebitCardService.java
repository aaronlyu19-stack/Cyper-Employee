package cn.caijiajia.hbloandeal.service.card.defaultDebitCard;

import cn.caijiajia.hbloandeal.bo.card.DefaultDebitCardInfo;
import cn.caijiajia.hbloandeal.bo.card.DefaultDebitCardInfoQueryBo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.card.SupportSetDefaultCardService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 获取默认还款卡
 * 【优化点】这里应该改为一个函数：优先去资金配置中心获取配置查是否应该去轻资产资方拿默认还款卡，若资金配置中心不存在去本地confplus拿
 *
 * @author chencheng
 * @date 2018/3/19
 */
@Slf4j
@Service
public class DefaultDebitCardService {

    @Autowired
    private Configs configs;

    @Autowired
    private HbDefaultDebitCardImpl hbDefaultDebitCard;

    @Autowired
    private OutDefaultDebitCardImpl outDefaultDebitCard;

    @Autowired
    private SupportSetDefaultCardService supportSetDefaultCardService;


    /**
     * 查询默认扣款卡
     *
     * @param defaultDebitCardInfoQueryBo uid+资方
     * @return 默认还款卡信息
     */
    public DefaultDebitCardInfo queryDefaultDebitCard(DefaultDebitCardInfoQueryBo defaultDebitCardInfoQueryBo) {
        AbstractDefaultDebitCard defaultDebitCardService = queryService(defaultDebitCardInfoQueryBo);
        return defaultDebitCardService.queryDefaultDebitCard(defaultDebitCardInfoQueryBo);
    }

    private AbstractDefaultDebitCard queryService(DefaultDebitCardInfoQueryBo defaultDebitCardInfoQueryBo) {
        // 读confplus配置判断
        if (supportSetDefaultCardService.isOutDefaultCard(defaultDebitCardInfoQueryBo.getBank(), defaultDebitCardInfoQueryBo.getAssetId())) {
            return outDefaultDebitCard;
        }
        return hbDefaultDebitCard;
    }


}
