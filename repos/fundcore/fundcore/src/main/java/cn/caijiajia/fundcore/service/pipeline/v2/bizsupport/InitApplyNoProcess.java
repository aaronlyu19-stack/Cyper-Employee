package cn.caijiajia.fundcore.service.pipeline.v2.bizsupport;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * 初始化申请号process
 */

@Slf4j
@Service
public class InitApplyNoProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private SequenceUtil sequenceUtil;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {

        BizSupportEnum bizSupport = lendTransBo.getBizSupport();
        switch (bizSupport) {
            case UPLOAD_IMAGES_FILE:
            case CREDIT:
                String creditApplyNo = sequenceUtil.getSeqNo(lendTransBo.getLendForm().getBank(), BizSupportEnum.CREDIT);
                lendTransBo.getLendProcess().setCreditApplyNo(creditApplyNo);
                return check(creditApplyNo);
            case LEND_PRE:
            case LEND:
                String lendApplyNO = sequenceUtil.getSeqNo(lendTransBo.getLendForm().getBank(), BizSupportEnum.LEND);
                lendTransBo.getLendProcess().setApplyNo(lendApplyNO);
                return check(lendApplyNO);
            default:
                throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "未支持的业务类型");
        }
    }

    private ProcessResult check(String applyNo) {
        if (StringUtils.isBlank(applyNo)) {
            return pause();
        }
        return next();
    }
}
