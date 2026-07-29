package cn.caijiajia.fundcore.service.pipeline.v2.esign;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.domain.BfFlowInfoExample;
import cn.caijiajia.bizflow.process.mapper.BfFlowInfoMapper;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.UuidUtils;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.List;

/**
 * esign异步生成合同流Process
 *
 * @Author wangjingyuan
 * @Date 2019-07-21 13:36
 * @Version 1.0
 **/
@Slf4j
public class EsignAsyncFlowProcess extends AutoNameProcess<LendTransBo> {

    public static final String ESIGN_BIZ_FLOW = "fundcore_esign_push";
    private static final String ESIGN_UPLOAD_FLOW = "fundcore_esign_upload";

    private static final List<String> BANKS = Arrays.asList("SRCBANK", "CCICBANK");

    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private BfFlowInfoMapper bfFlowInfoMapper;

    /**
     * 创建异步esign决策流
     *
     * @param context
     * @param transBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo transBo) {
        try {
//            BizStageEnum curStage = transBo.getCurStage();
//          //   如果非ESIGN阶段则初始化
//            if (BizStageEnum.ESIGN != curStage) {
//                transBo.setCurStage(BizStageEnum.ESIGN);
//                transBo.setFlowSerial(UuidUtils.getUuid());
//            } else {

            String bank = transBo.getLendForm().getBank();
            String flowKey = ESIGN_BIZ_FLOW;
            if (UseEsingUploadFlow(bank)) {
                flowKey = ESIGN_UPLOAD_FLOW;
            }
            transBo.setFlowSerial(UuidUtils.getUuid());
            BfFlowInfoExample example = new BfFlowInfoExample();
            example.createCriteria().andBizSerialEqualTo(transBo.getFlowSerial()).andBizKeyEqualTo(flowKey);
            int curNm = bfFlowInfoMapper.countByExample(example);
            if (curNm == 0) {
                log.info("创建异步esign决策流,curr_bizSerial:{},new_biSerial:{}",context.getBizSerial(),transBo.getFlowSerial());
                bizFlowFactory.createBizFlow(flowKey, transBo.getFlowSerial(), Maps.newHashMap(), transBo);
            }
//            }
            return next();
        } catch (Exception e) {
            log.warn("创建异步esign决策流失败", e);
            return pause("创建异步esign决策流失败");
        }
    }

    private boolean UseEsingUploadFlow(String bank) {
        return BANKS.contains(bank);
    }
}
