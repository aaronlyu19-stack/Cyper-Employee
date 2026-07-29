package cn.sunline.cls.own.service.datafix;


import cn.caijiajia.loan.common.constants.TagTypeEnum;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.server.repos.RClsLoanTag;
import cn.sunline.cls.infrastructure.server.repos.RClsStmt;
import cn.sunline.cls.infrastructure.server.repos.RClsTermTag;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.service.api.tnm.proto.ClsStmtFixReq;
import cn.sunline.cls.own.service.api.tnm.proto.ClsStmtFixResp;
import cn.sunline.cls.own.service.api.tnm.proto.ClsTagContextFixReq;
import cn.sunline.cls.param.enums.RepayStatus;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.alibaba.fastjson.JSONObject;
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
public class ClsTagContextFixFilter extends AbstractProcessFilter<ClsTxnContext<ClsTagContextFixReq, ClsStmtFixResp>> {

    @PersistenceContext(unitName = "default")
    private EntityManager clsEm;
    @Autowired
    private RClsStmt rClsStmt;

    @Autowired
    private RClsLoanTag rClsLoanTag;

    @Autowired
    private RClsTermTag rClsTermTag;


    @Override
    public ExecuteStatus process(ClsTxnContext<ClsTagContextFixReq, ClsStmtFixResp> context) {
        ClsTagContextFixReq req = context.getReqInfo();
        ClsStmtFixResp resp = context.getRespInfo();

        String billNo = req.getBillNo();

        // ~ ClsTermTag
        QClsTermTag qClsTermTag = QClsTermTag.clsTermTag;
        List<ClsTermTag> clsTermTags = new JPAQueryFactory(clsEm).select(qClsTermTag).from(qClsTermTag)
                .where(qClsTermTag.billNo.eq(billNo)).fetch();

        // ~ 分期出让标签表修改
        if(CollectionUtils.isNotEmpty(clsTermTags)){
            List<ClsTermTag> termTags = clsTermTags.stream()
                    .filter(clsTermTag -> {
                        if (Objects.isNull(clsTermTag.getHandleTagContent())) {
                            return false;
                        }
                        JSONObject jsonObject = JSONObject.parseObject(clsTermTag.getHandleTagContent());
                        if (Objects.isNull(jsonObject.get(req.getFiledKey()))) {
                            return false;
                        }
                        return jsonObject.get(req.getFiledKey()).toString().equals(req.getSourceFiled());
                    }).peek(clsTermTag -> {
                        JSONObject jsonObject = JSONObject.parseObject(clsTermTag.getHandleTagContent());
                        jsonObject.put(req.getFiledKey(), req.getTargetFiled());
                        clsTermTag.setHandleTagContent(JSONObject.toJSONString(jsonObject));
                    }).collect(Collectors.toList());
            rClsTermTag.saveAll(termTags);
        }

        // ~ ClsTermTag
        QClsLoanTag qClsLoanTag = QClsLoanTag.clsLoanTag;
        List<ClsLoanTag> clsLoanTags = new JPAQueryFactory(clsEm).select(qClsLoanTag).from(qClsLoanTag)
                .where(qClsLoanTag.billNo.eq(billNo)).fetch();
        if(CollectionUtils.isNotEmpty(clsLoanTags)){
            List<ClsLoanTag> loanTags = clsLoanTags.stream()
                    .filter(loanTag -> {
                        if (Objects.isNull(loanTag.getHandleTagContent())) {
                            return false;
                        }
                        JSONObject jsonObject = JSONObject.parseObject(loanTag.getHandleTagContent());
                        if (Objects.isNull(jsonObject.get(req.getFiledKey()))) {
                            return false;
                        }
                        return jsonObject.get(req.getFiledKey()).toString().equals(req.getSourceFiled());
                    }).peek(clsLoanTag -> {
                        JSONObject jsonObject = JSONObject.parseObject(clsLoanTag.getHandleTagContent());
                        jsonObject.put(req.getFiledKey(), req.getTargetFiled());
                        clsLoanTag.setHandleTagContent(JSONObject.toJSONString(jsonObject));
                    }).collect(Collectors.toList());
            rClsLoanTag.saveAll(loanTags);
        }
        resp.setRespCode(RespCode.S_000.name());
        return ExecuteStatus.STOP;
    }


}
