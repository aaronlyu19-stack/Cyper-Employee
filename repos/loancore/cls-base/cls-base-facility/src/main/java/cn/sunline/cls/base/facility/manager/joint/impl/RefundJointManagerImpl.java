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
import cn.sunline.cls.base.facility.query.SubLoanInquirer;
import cn.sunline.cls.base.facility.query.SubTermInquirer;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.param.enums.RefundType;
import cn.sunline.common.enums.Indicator;
import cn.sunline.yer.dictionary.enums.AdjustType;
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
public class RefundJointManagerImpl implements IJointManager {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Autowired
    private SubLoanInquirer subLoanInquirer;
    @Autowired
    private SubTermInquirer subTermInquirer;
    @Autowired
    private SubTermManger subTermManger;
    @Autowired
    private SubLoanManager subLoanManager;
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
        List<ClsTermLog> clsTermLogs = jointContext.getClsTermLogs();
        // ~ 加载子借据子分期
        ClsLoanLog loanLog = jointContext.getLoanLog();
        Map<String, ClsSubLoan> subLoanMap = subLoanInquirer.findSubLoanByMainBillNoGroupBySubBillNo(jointContext.getPostLoan().getBillNo());
        ExceptionUtils.checkArgument(MapUtils.isNotEmpty(subLoanMap), "subLoanMap is null! billNo:" + jointContext.getPostLoan().getBillNo());
        // 返现退款更新分期信息
        List<SubLogContext> subLogContexts;
        // ~ 返现不更新loan金额，推台账的时候手动推
        if(RefundType.REFUNDED_REBATE.name().equals(loanLog.getRefundType())){
            List<Integer> termNos = clsTermLogs.stream().map(ClsTermLog::getTermNo).collect(Collectors.toList());
            Map<Integer, List<ClsSubTerm>> subTermMap = subTermInquirer.findSubTermByMainBillNoGroupByTermNo(jointContext.getPostLoan().getBillNo(), termNos);
            Map<Integer, List<ClsSubTermExt>> subTermExtMap = subTermInquirer.findSubTermExtByMainBillNo(jointContext.getPostLoan().getBillNo(),termNos);
            ExceptionUtils.checkArgument(MapUtils.isNotEmpty(subTermMap), "subTermMap is null! billNo:" + jointContext.getPostLoan().getBillNo());
            // ~ 备份subTermExt
            Map<Integer, List<ClsSubTermExt>> preSubTermExtMap = subTermManger.copyClsSubTermExtMap(subTermExtMap);
            Map<Integer, List<ClsSubTerm>> preSubTermMap = subTermManger.copyClsSubTermMap(subTermMap);
            // ~ 拆分子期供金额
            Map<Integer, Map<TermComponentType, Map<AmountSplitType, Map<String, AmountBO>>>> splitResultList = subTermManger
                    .jointTermSplit(clsTermLogs, subTermMap, subTermExtMap,subLoanMap, null);
            // ~ 更新clsSubTermExt
            subTermExtMap = subTermManger.updateClsSubTermExtBySplitResults(splitResultList, subTermExtMap,clsTermLogs,subTermMap);
            // ~ 期供扩展统计
            subTermManger.startSubTermExt(subTermExtMap);
            // ~ 生成日志
            subLogContexts = ledgerCommonUtil.generateLogs(loanLog, clsTermLogs, subLoanMap, subLoanMap,
                    subTermManger.groupBySubBillNo(preSubTermMap), subTermManger.groupBySubBillNo(subTermMap),
                    subTermManger.extGroupBySubBillNo(preSubTermExtMap), subTermManger.extGroupBySubBillNo(subTermExtMap));
        }else{
            // ~ 备份subLoan subTerm
            Map<String, ClsSubLoan> preSubLoanMap = subLoanManager.copyClsSubLoanMap(subLoanMap);
            Map<AmountSplitType, Map<String, AmountBO>> splitResult = subLoanManager.jointLoanSplit(jointContext.getLoanLog(), jointContext.getPostLoan(), subLoanMap);
            // ~ 更新借据信息
            subLoanMap = subLoanManager.updateSubLoanBySplitResults(splitResult, subLoanMap);
            // ~ 生成日志
            subLogContexts = ledgerCommonUtil.generateLogs(loanLog, clsTermLogs, preSubLoanMap, subLoanMap);
        }
        // ~ 保存子期供子借据、子借据
        ledgerCommonUtil.saveSubLog(subLogContexts);
        em.flush();
    }

    @Override
    public List<AdjustType> supportAdjustTypes() {
        List<AdjustType> adjustTypes = Lists.newArrayList();
        adjustTypes.add(AdjustType.REFUND_AMOUNT);
        adjustTypes.add(AdjustType.REFUNDED_AMOUNT);
        return adjustTypes;
    }
}
