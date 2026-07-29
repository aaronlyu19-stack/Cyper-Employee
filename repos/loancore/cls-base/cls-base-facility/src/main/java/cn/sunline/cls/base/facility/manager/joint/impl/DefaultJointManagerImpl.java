package cn.sunline.cls.base.facility.manager.joint.impl;

import cn.caijiajia.loancore.common.bean.AmountBO;
import cn.caijiajia.loancore.common.type.AmountSplitType;
import cn.caijiajia.loancore.common.type.TermComponentType;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.sunline.cls.base.facility.context.JointContext;
import cn.sunline.cls.base.facility.context.SubLogContext;
import cn.sunline.cls.base.facility.manager.SubTermManger;
import cn.sunline.cls.base.facility.manager.joint.IJointManager;
import cn.sunline.cls.base.facility.migrate.LedgerCommonUtil;
import cn.sunline.cls.base.facility.query.SubLoanInquirer;
import cn.sunline.cls.base.facility.query.SubTermInquirer;
import cn.sunline.cls.infrastructure.server.repos.RClsSubTermExt;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.common.enums.Indicator;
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
import java.util.List;
import java.util.Map;

@Component
public class DefaultJointManagerImpl implements IJointManager {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Autowired
    private SubLoanInquirer subLoanInquirer;
    @Autowired
    private SubTermInquirer subTermInquirer;
    @Autowired
    private SubTermManger subTermManger;
    @Autowired
    private LedgerCommonUtil ledgerCommonUtil;
    @PersistenceContext(unitName = "default")
    private EntityManager em;
    @Autowired
    private RClsSubTermExt rSubTermExt;

    @Override
    public void jointLoanSplit(JointContext jointContext) {
        ExceptionUtils.checkNotNull(jointContext.getPostLoan(), "jointContext.getPostLoan() is null!");
        if (Indicator.Y != jointContext.getPostLoan().getIsJointLoan()) {
            return;
        }
        List<ClsTermLog> clsTermLogs = jointContext.getClsTermLogs();
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(clsTermLogs), "clsTermLogs is null!");
        // ~ 加载子借据子分期
        Map<String, ClsSubLoan> subLoanMap = subLoanInquirer.findSubLoanByMainBillNoGroupBySubBillNo(jointContext.getPostLoan().getBillNo());
        ExceptionUtils.checkArgument(MapUtils.isNotEmpty(subLoanMap), "subLoanMap is null! billNo:" + jointContext.getPostLoan().getBillNo());
        Map<Integer, List<ClsSubTerm>> subTermMap = subTermInquirer.findSubTermByMainBillNoGroupByTermNo(jointContext.getPostLoan().getBillNo());
        ExceptionUtils.checkArgument(MapUtils.isNotEmpty(subTermMap), "subTermMap is null! billNo:" + jointContext.getPostLoan().getBillNo());
        Map<Integer, List<ClsSubTermExt>> subTermExtMap = subTermInquirer.findSubTermExtByMainBillNo(jointContext.getPostLoan().getBillNo());
        ClsLoanLog loanLog = jointContext.getLoanLog();
        // ~ 备份subLoan subTerm
        Map<Integer, List<ClsSubTerm>> preSubTermMap = subTermManger.copyClsSubTermMap(subTermMap);
        // ~ 备份subTermExt
        Map<Integer, List<ClsSubTermExt>> preSubTermExtMap = subTermManger.copyClsSubTermExtMap(subTermExtMap);
        // ~ 拆分子期供金额
        Map<Integer, Map<TermComponentType, Map<AmountSplitType, Map<String, AmountBO>>>> splitResultList = subTermManger
                .jointTermSplit(clsTermLogs, subTermMap, subTermExtMap,subLoanMap, null);
        // ~ 更新ClsSubTerm
        subTermMap = subTermManger.updateClsTermBySplitResults(splitResultList, subTermMap);
        // ~ 更新clsSubTermExt
        subTermExtMap = subTermManger.updateClsSubTermExtBySplitResults(splitResultList, subTermExtMap,clsTermLogs,subTermMap);
        // ~ 期供统计
        subTermManger.startSubTerm(subTermMap);
        // ~ 期供扩展统计
        subTermManger.startSubTermExt(subTermExtMap);
        Map<String, List<ClsSubTerm>> subTerms = subTermManger.groupBySubBillNo(subTermMap);
        // ~ 生成日志
        List<SubLogContext> subLogContexts = ledgerCommonUtil.generateLogs(loanLog, clsTermLogs, subLoanMap,
                subLoanMap, subTermManger.groupBySubBillNo(preSubTermMap), subTerms,
                subTermManger.extGroupBySubBillNo(preSubTermExtMap), subTermManger.extGroupBySubBillNo(subTermExtMap));
        // ~ 保存子期供子借据、子借据
        ledgerCommonUtil.saveSubLog(subLogContexts);
        em.flush();
    }

    @Override
    public List<AdjustType> supportAdjustTypes() {
        List<AdjustType> supportAdjustTypes = Lists.newArrayList();
        supportAdjustTypes.add(AdjustType.ADJUST);
        supportAdjustTypes.add(AdjustType.REPAY);
        supportAdjustTypes.add(AdjustType.REPAY_REVERSE);
        supportAdjustTypes.add(AdjustType.INTEREST_AND_LATE_FEE);
        supportAdjustTypes.add(AdjustType.ORDER_LEND_REVERSE);
        return supportAdjustTypes;
    }
}
