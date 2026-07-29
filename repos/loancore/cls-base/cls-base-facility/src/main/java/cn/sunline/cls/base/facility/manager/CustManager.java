package cn.sunline.cls.base.facility.manager;

import cn.sunline.cls.base.facility.constants.ReadMe;
import cn.sunline.cls.base.facility.message.consumer.BpmLimitApproveConstant;
import cn.sunline.cls.base.facility.message.consumer.LimitWhiteListMsgBo;
import cn.sunline.cls.infrastructure.server.repos.RClsAccountLimitWhite;
import cn.sunline.cls.infrastructure.server.repos.RClsCustStmtUpdate;
import cn.sunline.cls.infrastructure.shared.model.ClsAccountLimitWhite;
import cn.sunline.cls.infrastructure.shared.model.ClsCustStmtUpdate;
import cn.sunline.cls.infrastructure.shared.model.QClsAccountLimitWhite;
import cn.sunline.cls.param.enums.AccountLimitStatus;
import com.google.common.collect.Lists;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 客户管理员
 *
 * @author liruilin
 * @see {@link ReadMe}
 */
@Service
public class CustManager {

    @PersistenceContext(unitName = "default")
    private EntityManager em;
    @Autowired
    private RClsCustStmtUpdate rClsCustStmtUpdate;
    @Autowired
    private RClsAccountLimitWhite rClsAccountLimitWhite;

    private QClsAccountLimitWhite qClsAccountLimitWhite = QClsAccountLimitWhite.clsAccountLimitWhite;

    /**
     * 更新账单日和还款日
     *
     * @param clsCustStmtUpdate
     * @return
     */
    public ClsCustStmtUpdate updateStmtUpdate(ClsCustStmtUpdate clsCustStmtUpdate) {
        return rClsCustStmtUpdate.save(clsCustStmtUpdate);
    }

    /**
     * 批量保存额度白名单
     *
     * @param limitWhiteListMsgBos
     */
    public void saveClsAccountLimitWhite(List<LimitWhiteListMsgBo> limitWhiteListMsgBos) {
        if (CollectionUtils.isEmpty(limitWhiteListMsgBos)) {
            return;
        }
        Map<String, LimitWhiteListMsgBo> whiteListMsgBoMap = limitWhiteListMsgBos.stream().collect(Collectors.toMap(msg -> msg.getUid() + msg.getBusinessType(), msg -> msg));
        List<List<LimitWhiteListMsgBo>> partition = Lists.partition(limitWhiteListMsgBos, 50);
        for (List<LimitWhiteListMsgBo> whiteListMsgBos : partition) {
            // 批量更新
            List<String> uids = whiteListMsgBos.stream().map(LimitWhiteListMsgBo::getUid).distinct().collect(Collectors.toList());
            List<ClsAccountLimitWhite> clsAccountLimitWhites = new JPAQueryFactory(em).selectFrom(qClsAccountLimitWhite)
                    .where(qClsAccountLimitWhite.uid.in(uids), qClsAccountLimitWhite.accountStatus.eq(AccountLimitStatus.N.name()))
                    .fetch();
            List<ClsAccountLimitWhite> updateAccountLimitWhites = Lists.newArrayList();
            if (CollectionUtils.isNotEmpty(clsAccountLimitWhites)) {
                for (ClsAccountLimitWhite clsAccountLimitWhite : clsAccountLimitWhites) {
                    LimitWhiteListMsgBo whiteListMsgBo = whiteListMsgBoMap.get(clsAccountLimitWhite.getUid() + clsAccountLimitWhite.getBusinessType());
                    if (whiteListMsgBo != null) {
                        clsAccountLimitWhite.setAccountLimit(whiteListMsgBo.getLimit());
                        clsAccountLimitWhite.setDesc(whiteListMsgBo.getReason());
                        if (BpmLimitApproveConstant.DELETE.name().equals(whiteListMsgBo.getOperation())) {
                            clsAccountLimitWhite.setAccountStatus(AccountLimitStatus.F.name());
                        }
                        updateAccountLimitWhites.add(clsAccountLimitWhite);
                    }
                }
                rClsAccountLimitWhite.saveAll(updateAccountLimitWhites);
            }

            // 批量新增
            List<ClsAccountLimitWhite> newAccountLimitWhites = Lists.newArrayList();
            List<String> udateAccount = updateAccountLimitWhites.stream().map(it -> it.getUid() + it.getBusinessType()).distinct().collect(Collectors.toList());
            whiteListMsgBos.stream()
                    .filter(msg -> !udateAccount.contains(msg.getUid() + msg.getBusinessType()))
                    .filter(msg -> !BpmLimitApproveConstant.DELETE.name().equals(msg.getOperation()))
                    .forEach(whiteListMsgBo -> {
                        ClsAccountLimitWhite clsAccountLimitWhite = new ClsAccountLimitWhite();
                        clsAccountLimitWhite.setUid(whiteListMsgBo.getUid());
                        clsAccountLimitWhite.setBusinessType(whiteListMsgBo.getBusinessType());
                        clsAccountLimitWhite.setAccountLimit(whiteListMsgBo.getLimit());
                        clsAccountLimitWhite.setAccountStatus(AccountLimitStatus.N.name());
                        if (BpmLimitApproveConstant.DELETE.name().equals(whiteListMsgBo.getOperation())) {
                            clsAccountLimitWhite.setAccountStatus(AccountLimitStatus.F.name());
                        }
                        clsAccountLimitWhite.setDesc(whiteListMsgBo.getReason());
                        newAccountLimitWhites.add(clsAccountLimitWhite);
                    });
            if (CollectionUtils.isNotEmpty(newAccountLimitWhites)) {
                rClsAccountLimitWhite.saveAll(newAccountLimitWhites);
            }
        }
    }

}
