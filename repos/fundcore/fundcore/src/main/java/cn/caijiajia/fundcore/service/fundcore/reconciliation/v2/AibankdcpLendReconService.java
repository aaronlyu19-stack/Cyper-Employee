package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2;

import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.fundcore.domain.StageOrderExample;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author GengZhuozhuo
 * @date 2019-07-22
 */
@Slf4j
@Service
public class AibankdcpLendReconService extends LendReconService {

    /**
     * 根据bizSerial来匹配
     *
     * @param object
     * @return
     */
    @Override
    protected StageOrderExample getStageOrderExample(JSONObject object) {

        StageOrderExample example = new StageOrderExample();
        // hb订单号，作为双方交易凭证
        String transSerial = object.getString(ReconConstants.TRANS_ID);
        example.createCriteria().andTransSerialEqualTo(transSerial)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());

        return example;
    }
}
