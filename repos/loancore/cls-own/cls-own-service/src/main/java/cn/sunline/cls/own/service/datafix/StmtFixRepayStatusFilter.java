package cn.sunline.cls.own.service.datafix;


import cn.caijiajia.loan.common.constants.TagTypeEnum;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.server.repos.RClsStmt;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.service.api.tnm.proto.ClsStmtFixReq;
import cn.sunline.cls.own.service.api.tnm.proto.ClsStmtFixResp;
import cn.sunline.cls.param.enums.RepayStatus;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.google.common.collect.Lists;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 保存分期修复数据表
 *
 * @author wangtaotao
 * @date 2021/9/16
 */
@Slf4j
public class StmtFixRepayStatusFilter extends AbstractProcessFilter<ClsTxnContext<ClsStmtFixReq, ClsStmtFixResp>> {

    @PersistenceContext(unitName = "default")
    private EntityManager clsEm;
    @Autowired
    private RClsStmt rClsStmt;



    @Override
    public ExecuteStatus process(ClsTxnContext<ClsStmtFixReq, ClsStmtFixResp> context) {
        ClsStmtFixReq req = context.getReqInfo();
        ClsStmtFixResp resp = context.getRespInfo();

        String loanAcctNo = req.getLoanAcctNo();
        String stmtNo = req.getStmtNo();

        // ~ 查询cls_term
        QClsTerm qClsTerm = QClsTerm.clsTerm;

        List<ClsTerm> clsTerms = new JPAQueryFactory(clsEm).select(qClsTerm).from(qClsTerm)
                .where(qClsTerm.loanAcctNo.eq(loanAcctNo).and(qClsTerm.stmtNo.eq(stmtNo))).fetch();
        // ~ 校验所有分期都已结清
        if(CollectionUtils.isEmpty(clsTerms)){
            String error = String.format("找不到分期或存在已结清的分期,借款账户编号: %s", loanAcctNo);
            resp.setRespCode(RespCode.E_001.name());
            resp.setRespDesc(error);
            return ExecuteStatus.STOP;
        }
//        ||
        List<String> termIds = clsTerms.stream().map(ClsTerm::getTermId).collect(Collectors.toList());
        // ~ 校验所有分期已出让
        QClsTermTag qClsTermTag = QClsTermTag.clsTermTag;
        List<ClsTermTag> clsTermTags = new JPAQueryFactory(clsEm).select(qClsTermTag).from(qClsTermTag)
                .where(qClsTermTag.termId.in(termIds)).fetch();
        if(CollectionUtils.isEmpty(clsTermTags)){
            if(clsTerms.stream().anyMatch(clsTerm -> Lists.newArrayList(TermStatus.U,TermStatus.X,TermStatus.O).contains(clsTerm.getTermStatus()))){
                String error = String.format("存在未终态的分期,借款账户编号: %s", loanAcctNo);
                resp.setRespCode(RespCode.E_001.name());
                resp.setRespDesc(error);
                return ExecuteStatus.STOP;
            }
        }
        Map<String, ClsTermTag> clsTermTagMap = clsTermTags.stream().collect(Collectors.toMap(ClsTermTag::getTermId, Function.identity()));
        boolean existUnFinalStatus = clsTerms.stream()
                .anyMatch(clsTerm -> Lists.newArrayList(TermStatus.U, TermStatus.X, TermStatus.O).contains(clsTerm.getTermStatus())
                        && (Objects.isNull(clsTermTagMap.get(clsTerm.getTermId()))
                        || !TagTypeEnum.PRE_SOLD.name().equals(clsTermTagMap.get(clsTerm.getTermId()).getProcessTagType()))

                );
        if(existUnFinalStatus){
            String error = String.format("存在未终态的分期,借款账户编号: %s", loanAcctNo);
            resp.setRespCode(RespCode.E_001.name());
            resp.setRespDesc(error);
            return ExecuteStatus.STOP;
        }
        // ~ 更新账期表
        QClsStmt qClsStmt = QClsStmt.clsStmt;
        ClsStmt clsStmt = new JPAQueryFactory(clsEm).select(qClsStmt).from(qClsStmt)
                .where(qClsStmt.loanAcctNo.eq(loanAcctNo).and(qClsStmt.stmtNo.eq(stmtNo))).fetchOne();
        if(Objects.isNull(clsStmt)){
            String error = String.format("未找到对应账期,loanAcctNo:%s,stmtNo:%s",loanAcctNo,stmtNo);
            resp.setRespCode(RespCode.E_001.name());
            resp.setRespDesc(error);
            return ExecuteStatus.STOP;
        }
        if(RepayStatus.S.name().equals(clsStmt.getRepayStatus())){
            String error = String.format("账期还款状态为S,loanAcctNo:%s,stmtNo:%s",loanAcctNo,stmtNo);
            resp.setRespCode(RespCode.E_001.name());
            resp.setRespDesc(error);
            return ExecuteStatus.STOP;
        }
        clsStmt.setRepayStatus(RepayStatus.S.name());
        rClsStmt.save(clsStmt);
        resp.setRespCode(RespCode.S_000.name());
        return ExecuteStatus.STOP;
    }

}
