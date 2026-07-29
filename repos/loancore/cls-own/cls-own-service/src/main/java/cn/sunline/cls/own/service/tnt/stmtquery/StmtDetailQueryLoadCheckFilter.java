package cn.sunline.cls.own.service.tnt.stmtquery;

import cn.sunline.cls.base.facility.query.ContrInquirer;
import cn.sunline.cls.base.facility.query.StmtInquirer;
import cn.sunline.cls.base.facility.util.ClsCollectionUtil;
import cn.sunline.cls.base.service.context.stmt.ClsStmtDetailContext;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.facility.query.TnqStmtDetailQueryService;
import cn.sunline.cls.own.facility.query.bo.TnqStmtDetailInfo;
import cn.sunline.cls.own.service.api.tnt.proto.StmtDetailQueryReq;
import cn.sunline.cls.own.service.api.tnt.proto.StmtDetailQueryResp;
import cn.sunline.cls.param.enums.ProductGroupType;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.hbase.thirdparty.com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <pre>
 * 1.账单查询校验
 * 2.账单数据加载
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/12/14
 */
public class StmtDetailQueryLoadCheckFilter extends AbstractProcessFilter<ClsStmtDetailContext<StmtDetailQueryReq, StmtDetailQueryResp>> {

    @Autowired
    private ContrInquirer contrInquirer;
    @Autowired
    private StmtInquirer stmtInquirer;
    @Autowired
    private TnqStmtDetailQueryService tnqStmtDetailQueryService;

    @Override
    public ExecuteStatus process(ClsStmtDetailContext<StmtDetailQueryReq, StmtDetailQueryResp> context) {
        StmtDetailQueryResp resp = context.getRespInfo();
        StmtDetailQueryReq req = context.getReqInfo();

        // 根据条件查询合同
        final String uid = req.getUid();
        final String productGroupCd = req.getProductGroupCd();
        final List<ClsLoanAcct> contracts = contrInquirer.findContracts(uid, Lists.newArrayList(productGroupCd), ProductGroupType.Z);
        if (CollectionUtils.isEmpty(contracts)) {
            resp.setRespCode(RespCode.E_031.name());
            resp.setRespDesc(RespCode.E_031.getDesc());
            context.setRespInfo(resp);
            return ExecuteStatus.STOP;
        }
        // 同一个产品组下的账单日和还款日一样
        resp.setStmtDay(contracts.get(0).getStmtDay());
        resp.setPmtDay(contracts.get(0).getPmtDay());
        // 根据条件查询账单
        final List<String> loanAcctNos = contracts.stream().map(ClsLoanAcct::getLoanAcctNo).distinct().collect(Collectors.toList());
        final String stmtNo = req.getStmtNo();
        final List<ClsStmt> clsStmtPage = stmtInquirer.findClsStmtPage(loanAcctNos, Lists.newArrayList(stmtNo));
        if (CollectionUtils.isEmpty(clsStmtPage)) {
            context.setRespInfo(resp);
            return ExecuteStatus.STOP;
        }
        context.setClsStmtList(clsStmtPage);
        final Map<String, ClsStmt> stmtMap = ClsCollectionUtil.toMap(clsStmtPage, clsStmt -> clsStmt.getLoanAcctNo() + clsStmt.getStmtNo(), clsStmt -> clsStmt);
        context.setStmtMap(stmtMap);

        // 根据账单查询对应订单和分期
        final Map<String, List<ClsStmt>> clsStmtGroup = clsStmtPage.stream().collect(Collectors.groupingBy(ClsStmt::getLoanAcctNo));
        final List<TnqStmtDetailInfo> tnqStmtDetailInfoList = clsStmtGroup.entrySet().stream().map(entry -> {
            final String key = entry.getKey();
            final List<String> stmtNoList = entry.getValue().stream().map(ClsStmt::getStmtNo).collect(Collectors.toList());
            final List<String> repayStatusList = entry.getValue().stream().map(ClsStmt::getRepayStatus).distinct().collect(Collectors.toList());
            return tnqStmtDetailQueryService.queryTnqStmtDetailInfo(uid, key, repayStatusList, req.getQueryArch(), stmtNoList);
        }).filter(Objects::nonNull).collect(Collectors.toList());

        if (CollectionUtils.isEmpty(tnqStmtDetailInfoList)) {
            resp.setRespDesc("该用户["+ uid +"],账单"+ stmtNo +",下不存在分期");
            context.setRespInfo(resp);
            return ExecuteStatus.STOP;
        }

        // 加载分期
        final Map<String, List<ClsTerm>> clsTermGroup = tnqStmtDetailInfoList.stream()
                .map(TnqStmtDetailInfo::getClsTermList)
                .flatMap(List::stream)
                .sorted(Comparator.comparing(ClsTerm::getId))
                .collect(Collectors.groupingBy(clsTerm -> clsTerm.getLoanAcctNo() + clsTerm.getStmtNo()));
        context.setTermMap(clsTermGroup);
        // 加载订单
        List<ClsLoan> clsLoans = tnqStmtDetailInfoList.stream()
                .map(TnqStmtDetailInfo::getClsLoanList)
                .flatMap(List::stream)
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(clsLoans)) {
            final Map<String, ClsLoan> loanMap = ClsCollectionUtil.toMap(clsLoans, ClsLoan::getBillNo, clsLoan -> clsLoan);
            context.setLoanMap(loanMap);
        }
        // 加载分期标签
        List<ClsTermTag> clsTermTags = tnqStmtDetailInfoList.stream()
                .map(TnqStmtDetailInfo::getClsTermTagList)
                .flatMap(List::stream)
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(clsTermTags)) {
            Map<String, List<ClsTermTag>> termTagGroup = clsTermTags.stream().collect(Collectors.groupingBy(ClsTermTag::getTermId));
            context.setTermTagMap(termTagGroup);
        }
        // 加载分期扩展参数
        final List<ClsTermExt> termExts = tnqStmtDetailInfoList.stream()
                .map(TnqStmtDetailInfo::getClsTermExtList)
                .flatMap(List::stream)
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(termExts)) {
            Map<String, ClsTermExt> termExtMap = ClsCollectionUtil.toMap(termExts, ClsTermExt::getTermId, clsTermExt -> clsTermExt);
            context.setTermExtMap(termExtMap);
        }
        return ExecuteStatus.CONTINUE;
    }
}