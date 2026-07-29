package cn.sunline.cls.base.facility.manager.joint.impl;

import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.sunline.cls.base.facility.context.JointContext;
import cn.sunline.cls.base.facility.context.SubLogContext;
import cn.sunline.cls.base.facility.manager.SubTermManger;
import cn.sunline.cls.base.facility.manager.joint.IJointManager;
import cn.sunline.cls.base.facility.migrate.LedgerCommonUtil;
import cn.sunline.cls.base.facility.query.SubLoanInquirer;
import cn.sunline.cls.base.facility.query.SubTermInquirer;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanLog;
import cn.sunline.cls.infrastructure.shared.model.ClsSubLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsSubTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermLog;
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
import java.util.stream.Collectors;

@Component
public class NoAmountChangeJointManagerImpl implements IJointManager {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Autowired
    private SubTermManger subTermManger;
    @Autowired
    private SubLoanInquirer subLoanInquirer;
    @Autowired
    private SubTermInquirer subTermInquirer;
    @Autowired
    private LedgerCommonUtil ledgerCommonUtil;
    @PersistenceContext(unitName = "default")
    private EntityManager em;

    @Override
    public void jointLoanSplit(JointContext jointContext) {
        ExceptionUtils.checkNotNull(jointContext.getPostLoan(), "jointContext.getPostLoan() is null!");
        if (Indicator.Y != jointContext.getPostLoan().getIsJointLoan()) {
            return;
        }
        ClsLoanLog loanLog = jointContext.getLoanLog();
        List<ClsTermLog> clsTermLogs = jointContext.getClsTermLogs();
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(clsTermLogs), "clsTermLogs is null!");
        // ~ 加载子借据子分期
        Map<String, ClsSubLoan> subLoanMap = subLoanInquirer.findSubLoanByMainBillNoGroupBySubBillNo(jointContext.getPostLoan().getBillNo());
        List<Integer> termNos = clsTermLogs.stream().map(ClsTermLog::getTermNo).collect(Collectors.toList());
        Map<Integer, List<ClsSubTerm>> subTermMap = subTermInquirer.findSubTermByMainBillNoGroupByTermNo(jointContext.getPostLoan().getBillNo(), termNos);
        ExceptionUtils.checkArgument(MapUtils.isNotEmpty(subLoanMap), "subLoanMap is null! billNo:" + jointContext.getPostLoan().getBillNo());
        ExceptionUtils.checkArgument(MapUtils.isNotEmpty(subTermMap), "subTermMap is null! billNo:" + jointContext.getPostLoan().getBillNo());
        Map<String, List<ClsSubTerm>> subTerms = subTermManger.groupBySubBillNo(subTermMap);
        // ~ 生成日志
        List<SubLogContext> subLogContexts = ledgerCommonUtil.generateLogs(loanLog, clsTermLogs,
                subLoanMap, subLoanMap, subTerms, subTerms);
        // ~ 保存子期供子借据、子借据
        ledgerCommonUtil.saveSubLog(subLogContexts);
        em.flush();
    }

    @Override
    public List<AdjustType> supportAdjustTypes() {
        List<AdjustType> supportAdjustTypes = Lists.newArrayList();
        supportAdjustTypes.add(AdjustType.SHIFT_EXCEED_STATUS);
        supportAdjustTypes.add(AdjustType.TAG);
        return supportAdjustTypes;
    }
}
