package cn.sunline.cls.base.facility.manager.joint.impl;

import cn.caijiajia.loancore.common.bean.AmountBO;
import cn.caijiajia.loancore.common.type.AmountSplitType;
import cn.caijiajia.loancore.common.type.TermComponentType;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.sunline.cls.base.facility.context.JointContext;
import cn.sunline.cls.base.facility.context.SubLogContext;
import cn.sunline.cls.base.facility.manager.SubLoanManager;
import cn.sunline.cls.base.facility.manager.SubTermManger;
import cn.sunline.cls.base.facility.manager.joint.IJointManager;
import cn.sunline.cls.base.facility.migrate.LedgerCommonUtil;
import cn.sunline.cls.infrastructure.server.repos.RClsSubLoan;
import cn.sunline.cls.infrastructure.server.repos.RClsSubTerm;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.common.enums.Indicator;
import cn.sunline.yer.dictionary.api.pp.protocol.SubLoanReq;
import cn.sunline.yer.dictionary.api.pp.protocol.SubTermReq;
import cn.sunline.yer.dictionary.enums.AdjustType;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.compress.utils.Lists;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class CreationJointManagerImpl implements IJointManager {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Autowired
    private SubLoanManager subLoanManager;
    @Autowired
    private SubTermManger subTermManger;
    @Autowired
    private LedgerCommonUtil ledgerCommonUtil;
    @Autowired
    private RClsSubLoan rClsSubLoan;
    @Autowired
    private RClsSubTerm rClsSubTerm;
    @PersistenceContext(unitName = "default")
    private EntityManager em;

    @Override
    public void jointLoanSplit(JointContext jointContext) {
        ExceptionUtils.checkNotNull(jointContext.getPostLoan(), "jointContext.getPostLoan() is null!");
        if (Indicator.Y != jointContext.getPostLoan().getIsJointLoan()) {
            return;
        }
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(jointContext.getSubLoanRechargeList()), "jointContext.getSubLoanRechargeList() is null!");
        ClsLoanLog loanLog = jointContext.getLoanLog();
        List<ClsTermLog> clsTermLogs = jointContext.getClsTermLogs();
        Map<Integer, List<ClsSubTermExt>> subTermExtMap = null;
        // ~ 初始化subLoan
        Map<String, ClsSubLoan> subLoanMap = subLoanManager.initSubLoanList(jointContext.getSubLoanRechargeList(), jointContext.getPostLoan());
        // ~ 初始化subTerm
        Map<Integer, List<ClsSubTerm>> subTermMap = subTermManger.initSubTermList(new ArrayList<>(subLoanMap.values()), jointContext.getSubLoanRechargeList());

        // ~ 备份subLoan subTerm
        Map<String, ClsSubLoan> preSubLoanMap = subLoanManager.copyClsSubLoanMap(subLoanMap);
        Map<Integer, List<ClsSubTerm>> preSubTermMap = subTermManger.copyClsSubTermMap(subTermMap);
        // ~ 备份subTermExt
        Map<Integer, List<ClsSubTermExt>> preSubTermExtMap = subTermManger.copyClsSubTermExtMap(subTermExtMap);
        // ~ 拆分子期供金额
        Map<Integer, Map<TermComponentType, Map<AmountSplitType, Map<String, AmountBO>>>> splitResultList = subTermManger
                .jointTermSplit(clsTermLogs, subTermMap, subTermExtMap, subLoanMap, convertLoanRechargeMap(jointContext.getSubLoanRechargeList(), subLoanMap));
        // ~ 更新ClsSubTerm
        subTermMap = subTermManger.updateClsTermBySplitResults(splitResultList, subTermMap);
        // ~ 更新clsSubTermExt
        subTermExtMap = subTermManger.updateClsSubTermExtBySplitResults(splitResultList, subTermExtMap, clsTermLogs, subTermMap);
        // ~ 期供统计
        subTermManger.startSubTerm(subTermMap);
        // ~ 期供扩展统计
        subTermManger.startSubTermExt(subTermExtMap);
        Map<String, List<ClsSubTerm>> subTerms = subTermManger.groupBySubBillNo(subTermMap);
        // ~ 拆分子借据
        updateSubLoan(subLoanMap, subTerms);
        // ~ 保存子期供和分期
        rClsSubLoan.saveAll(subLoanMap.values());
        rClsSubTerm.saveAll(subTerms.values().stream().flatMap(List::stream).collect(Collectors.toList()));
        // ~ 生成日志
        List<SubLogContext> subLogContexts = ledgerCommonUtil.generateLogs(loanLog, jointContext.getClsTermLogs(), preSubLoanMap, subLoanMap,
                subTermManger.groupBySubBillNo(preSubTermMap), subTerms,
                subTermManger.extGroupBySubBillNo(preSubTermExtMap), subTermManger.extGroupBySubBillNo(subTermExtMap));
        // ~ 保存子期供子借据、子借据
        ledgerCommonUtil.saveSubLog(subLogContexts);
        em.flush();
    }

    /**
     * 更新借据款本金
     *
     * @param subLoanMap 子借据
     * @param subTerms   子分期
     */
    private static void updateSubLoan(Map<String, ClsSubLoan> subLoanMap, Map<String, List<ClsSubTerm>> subTerms) {
        subLoanMap.values().forEach(subLoan -> {
            int sum = subTerms.get(subLoan.getSubBillNo()).stream()
                    .mapToInt(ClsSubTerm::getOrigSchdPrin)
                    .sum();
            subLoan.setLoanPrin(sum);
        });
    }

    /**
     * 获取子借据充值信息
     *
     * @param subLoanRechargeList 子借据充值信息
     * @return 子借据充值信息
     */
    private Map<Integer, Map<String, SubTermReq>> convertLoanRechargeMap(List<SubLoanReq> subLoanRechargeList, Map<String, ClsSubLoan> subLoanMap) {
        Map<String, String> map = subLoanMap.values().stream().collect(Collectors.toMap(ClsSubLoan::getAssetId, ClsSubLoan::getSubBillNo));
        Map<Integer, Map<String, SubTermReq>> subTermRechargeMap = new HashMap<>();
        subLoanRechargeList.forEach(subLoanReq -> {
            ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(subLoanReq.getSubTermList()), "subLoanReq.getSubTermList() is null");
            subLoanReq.getSubTermList().forEach(
                    subTermReq -> {
                        Map<String, SubTermReq> subTermRecharge = subTermRechargeMap.get(subTermReq.getTermNo());
                        if (MapUtils.isEmpty(subTermRecharge)) {
                            subTermRecharge = new HashMap<>();
                            subTermRechargeMap.put(subTermReq.getTermNo(), subTermRecharge);
                        }
                        subTermRecharge.put(map.get(subLoanReq.getSubAssetId()), subTermReq);
                    }
            );
        });
        return subTermRechargeMap;
    }

    @Override
    public List<AdjustType> supportAdjustTypes() {
        List<AdjustType> adjustTypes = Lists.newArrayList();
        adjustTypes.add(AdjustType.CREATION);
        return adjustTypes;
    }
}
