package cn.caijiajia.fundcore.service.pipeline.v2.file;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 文件传输入口
 *
 * @Author wangjingyuan
 * @Date 2020/5/19 2:10 下午
 * @Version 1.0
 **/
@Slf4j
@Service
public class FileTransferEntranceProcess extends AutoNameProcess<LendTransBo> {

    private static final String FILE = "FILE";

    @Autowired
    private Configs configs;

    /**
     * @param processContext
     * @param lendTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        try {
            BizSupportEnum bizSupport = lendTransBo.getBizSupport();
            String bank = lendTransBo.getBank();
            List<String> decisions;
            switch (bizSupport) {
                case CREDIT:
                case CREDIT_QUERY:
                case CREDIT_NOTIFY:
                case CREDIT_NOTIFY_BY_LEND:
                    decisions = configs.getBankBizDecision().get(bank + "." + FILE + ".CREDIT");
                    break;
                case LEND_PRE:
                case LEND:
                case LEND_QUERY:
                case LEND_NOTIFY:
                    decisions = configs.getBankBizDecision().get(bank + "." + FILE + ".LEND");
                    break;
                default:
                    throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "未支持的业务类型");
            }

            //移除其他阶段放入的decision
            filterDecision(processContext,bank);

            for (String decision : decisions) {
                processContext.addFact(decision, YesNoEnum.YES);
            }
            return next();
        } catch (CjjServerException e) {
            log.warn("文件传输入口处理异常", e);
            return pause("文件传输入口处理异常");
        }
    }


    /**
     * 移除其他阶段放入的decision ，避免同步时decision数据不对
     *
     * @param processContext context
     * @param bank bank
     */
    private void filterDecision(ProcessContext<LendTransBo> processContext, String bank) {
        List<String> needRemoveDecision = new ArrayList<>();
        Map<String, List<String>> bankBizDecision = configs.getBankBizDecision();
        bankBizDecision.forEach((s, strings) -> {
            if (s.contains(bank + "." + FILE)) {
                needRemoveDecision.addAll(strings);
            }
        });
        needRemoveDecision.forEach(decision -> processContext.getFacts().remove(decision));
    }
}
