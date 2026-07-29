package cn.caijiajia.fundcore.service.reconv2.verifier;

import cn.caijiajia.fundcore.service.reconv2.IReconBizSorter;
import cn.caijiajia.fundrecon.bo.reconv2.BaseReconBo;
import cn.caijiajia.fundrecon.bo.reconv2.FileReconContext;
import cn.caijiajia.fundrecon.bo.reconv2.FundReconDifLog;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

public interface IReconVerifier<T, R extends BaseReconBo> extends IReconBizSorter {

    /**
     * 比对并输出差异
     *
     * @param context fundcore 上下文
     * @param reconBo 对账行
     * @return
     */
    FundReconDifLog contrast(T context, R reconBo);

    /**
     * 获取对应 核验类
     *
     * @param context
     * @return
     */
    boolean support(FileReconContext context);


}
