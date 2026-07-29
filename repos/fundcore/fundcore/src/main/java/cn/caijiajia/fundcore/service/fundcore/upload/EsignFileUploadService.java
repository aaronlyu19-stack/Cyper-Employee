package cn.caijiajia.fundcore.service.fundcore.upload;

import cn.caijiajia.bizflow.process.domain.BfFlowInfoExample;
import cn.caijiajia.bizflow.process.mapper.BfFlowInfoMapper;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author 胡彪
 * @date 2020-03-19
 */
@Service
public class EsignFileUploadService {

    private static final String FILE_TRANS_KEY = "fundcore_esign_upload";

    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private BfFlowInfoMapper bfFlowInfoMapper;


    public void asyncGenAndUploadEsignFile(LendTransBo lendTransBo) {
        String serial = "esign" + lendTransBo.getLendProcess().getApplyNo();
        BfFlowInfoExample example = new BfFlowInfoExample();
        example.createCriteria().andBizSerialEqualTo(serial).andBizKeyEqualTo(FILE_TRANS_KEY);
        int curNm = bfFlowInfoMapper.countByExample(example);
        if (curNm == 0) {
            bizFlowFactory.createBizFlow(FILE_TRANS_KEY, serial, Maps.newHashMap(), lendTransBo);
        }
    }

}
