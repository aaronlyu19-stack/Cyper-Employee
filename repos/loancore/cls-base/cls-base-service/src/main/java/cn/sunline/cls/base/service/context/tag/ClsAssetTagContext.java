package cn.sunline.cls.base.service.context.tag;

import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanTag;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.param.enums.TagType;
import cn.sunline.rpc.common.txn.process.ReqInfo;
import cn.sunline.rpc.common.txn.process.RespInfo;

import java.util.List;

/**
 * <pre>
 * 还款交易上下文
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/8/2
 */
public class ClsAssetTagContext<Q extends ReqInfo, P extends RespInfo> extends ClsTxnContext<ReqInfo, RespInfo> {

    /**
     * 打标类型
     */
    private TagType tagType;
    /**
     * 前一次打标结果
     */
    private ClsLoanTag preClsLoanTag;
    /**
     * 追回罚息分期列表
     */
    private List<ClsTerm> revokePenTerms;

    @SuppressWarnings("unchecked")
    @Override
    public Q getReqInfo() {
        return (Q) super.getReqInfo();
    }

    @SuppressWarnings("unchecked")
    @Override
    public P getRespInfo() {
        return (P) super.getRespInfo();
    }

    public TagType getTagType() {
        return tagType;
    }

    public void setTagType(TagType tagType) {
        this.tagType = tagType;
    }

    public ClsLoanTag getPreClsLoanTag() {
        return preClsLoanTag;
    }

    public void setPreClsLoanTag(ClsLoanTag preClsLoanTag) {
        this.preClsLoanTag = preClsLoanTag;
    }

    public List<ClsTerm> getRevokePenTerms() {
        return revokePenTerms;
    }

    public void setRevokePenTerms(List<ClsTerm> revokePenTerms) {
        this.revokePenTerms = revokePenTerms;
    }
}
